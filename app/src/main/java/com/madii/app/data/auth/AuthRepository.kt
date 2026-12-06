package com.madii.app.data.auth

import com.google.firebase.FirebaseNetworkException
import com.google.firebase.FirebaseTooManyRequestsException
import com.google.firebase.auth.EmailAuthProvider
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthRecentLoginRequiredException
import com.google.firebase.auth.FirebaseAuthInvalidCredentialsException
import com.google.firebase.auth.FirebaseAuthInvalidUserException
import com.google.firebase.auth.FirebaseAuthUserCollisionException
import com.google.firebase.auth.FirebaseAuthWeakPasswordException
import com.google.firebase.auth.userProfileChangeRequest
import com.google.firebase.firestore.FieldValue
import com.google.firebase.firestore.FirebaseFirestore
import com.madii.app.data.local.PostDao
import com.madii.app.data.local.UserDao
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.distinctUntilChanged
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import javax.inject.Singleton

/** Carries a message that is safe to show to the person using the app. */
class AuthException(message: String) : Exception(message)

interface AuthRepository {
    /** Current user's uid, or null when signed out. */
    val session: Flow<String?>
    val currentUid: String?
    suspend fun signIn(email: String, password: String): Result<Unit>
    suspend fun register(email: String, password: String, displayName: String, username: String): Result<Unit>
    suspend fun sendPasswordReset(email: String): Result<Unit>
    suspend fun signOut()
    /** Re-authenticates with [password], then removes the profile, the username reservation and the account. */
    suspend fun deleteAccount(password: String): Result<Unit>
}

/** Re-runs [block] for each signed-in user; emits [default] while signed out. */
@OptIn(ExperimentalCoroutinesApi::class)
fun <T> AuthRepository.perUser(default: T, block: (String) -> Flow<T>): Flow<T> =
    session.flatMapLatest { uid -> if (uid == null) flowOf(default) else block(uid) }

@Singleton
class FirebaseAuthRepository @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseFirestore,
    private val userDao: UserDao,
    private val postDao: PostDao,
) : AuthRepository {

    override val currentUid: String? get() = auth.currentUser?.uid


    override val session: Flow<String?> = callbackFlow {
        val listener = FirebaseAuth.AuthStateListener { trySend(it.currentUser?.uid) }
        auth.addAuthStateListener(listener)
        awaitClose { auth.removeAuthStateListener(listener) }
    }.distinctUntilChanged()

    override suspend fun signIn(email: String, password: String) = authCall {
        auth.signInWithEmailAndPassword(email.trim(), password).await()
        Unit
    }

    override suspend fun register(email: String, password: String, displayName: String, username: String) = authCall {
        val handle = username.trim().lowercase()

        // Friendly pre-check so a taken name never creates (then deletes) an account.
        if (db.collection("usernames").document(handle).get().await().exists()) {
            throw AuthException("That username is taken.")
        }

        val user = auth.createUserWithEmailAndPassword(email.trim(), password).await().user
            ?: throw AuthException("Something went wrong. Please try again.")

        try {
            // The transaction is the real guard against two people claiming a name at once.
            db.runTransaction { tx ->
                val nameRef = db.collection("usernames").document(handle)
                if (tx.get(nameRef).exists()) throw AuthException("That username is taken.")
                tx.set(nameRef, mapOf("uid" to user.uid))
                tx.set(
                    db.collection("users").document(user.uid),
                    mapOf(
                        "username" to handle,
                        "displayName" to displayName.trim(),
                        "displayNameLower" to displayName.trim().lowercase(),
                        "bio" to "",
                        "photoUrl" to "",
                        "followersCount" to 0L,
                        "followingCount" to 0L,
                        "postsCount" to 0L,
                        "privateAccount" to false,
                        "discoverable" to true,
                        "openMessages" to true,
                        "createdAt" to FieldValue.serverTimestamp(),
                    ),
                )
            }.await()
            user.updateProfile(userProfileChangeRequest { this.displayName = displayName.trim() }).await()
        } catch (e: Exception) {
            runCatching { user.delete().await() } // roll back the half-created account
            throw e
        }
    }

    override suspend fun sendPasswordReset(email: String) = authCall {
        auth.sendPasswordResetEmail(email.trim()).await()
        Unit
    }

    override suspend fun signOut() {
        auth.signOut()
        userDao.clear() // don't leave the previous account's cache on disk
        postDao.clear()
    }

    override suspend fun deleteAccount(password: String) = authCall {
        val user = auth.currentUser ?: throw AuthException("You're not signed in.")
        val email = user.email ?: throw AuthException("Something went wrong. Please try again.")
        user.reauthenticate(EmailAuthProvider.getCredential(email, password)).await()
        val profile = db.collection("users").document(user.uid)
        val handle = profile.get().await().getString("username")
        profile.delete().await()
        if (handle != null) db.collection("usernames").document(handle).delete().await()
        user.delete().await()
        userDao.clear()
        postDao.clear()
    }

    private suspend fun <T> authCall(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (e: CancellationException) {
        throw e
    } catch (e: Exception) {
        Result.failure(e.toAuthException())
    }
}

private fun Throwable.toAuthException(): AuthException = when (this) {
    is AuthException -> this
    is FirebaseAuthWeakPasswordException -> AuthException("Choose a stronger password.")
    is FirebaseAuthInvalidUserException,
    is FirebaseAuthInvalidCredentialsException -> AuthException("That email or password doesn't look right.")
    is FirebaseAuthUserCollisionException -> AuthException("An account with this email already exists.")
    is FirebaseAuthRecentLoginRequiredException -> AuthException("Please sign in again, then retry.")
    is FirebaseNetworkException -> AuthException("No connection. Check your network and try again.")
    is FirebaseTooManyRequestsException -> AuthException("Too many attempts. Try again in a moment.")
    else -> AuthException("Something went wrong. Please try again.")
}
