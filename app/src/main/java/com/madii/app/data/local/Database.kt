package com.madii.app.data.local

import androidx.room.Dao
import androidx.room.Database
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.RoomDatabase
import androidx.room.Transaction
import com.madii.app.domain.MediaType
import com.madii.app.domain.Post
import com.madii.app.domain.User
import kotlinx.coroutines.flow.Flow

@Entity(tableName = "users")
data class UserEntity(
    @PrimaryKey val uid: String,
    val username: String,
    val displayName: String,
    val bio: String,
    val photoUrl: String?,
    val followersCount: Int,
    val followingCount: Int,
    val postsCount: Int,
    val privateAccount: Boolean,
    val discoverable: Boolean,
    val openMessages: Boolean,
)

@Entity(tableName = "feed_posts")
data class PostEntity(
    @PrimaryKey val id: String,
    val position: Int,
    val ownerId: String,
    val authorId: String,
    val authorName: String,
    val authorUsername: String,
    val authorPhoto: String?,
    val text: String,
    val mediaUrl: String?,
    val mediaType: String,
    val createdAt: Long,
    val likeCount: Int,
    val commentCount: Int,
    val repostCount: Int,
    val repostOfId: String?,
    val reposterName: String?,
    val isPrivate: Boolean,
)

@Dao
interface UserDao {
    @Query("SELECT * FROM users WHERE uid = :uid")
    fun observe(uid: String): Flow<UserEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsert(user: UserEntity)

    @Query("DELETE FROM users")
    suspend fun clear()
}

@Dao
abstract class PostDao {
    @Query("SELECT * FROM feed_posts ORDER BY position ASC")
    abstract suspend fun all(): List<PostEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    abstract suspend fun insertAll(items: List<PostEntity>)

    @Query("DELETE FROM feed_posts")
    abstract suspend fun clear()

    @Transaction
    open suspend fun replaceAll(items: List<PostEntity>) {
        clear()
        insertAll(items)
    }
}

/** Offline cache. Firestore is the source of truth; Room keeps first paint instant and works without a network. */
@Database(entities = [UserEntity::class, PostEntity::class], version = 2, exportSchema = false)
abstract class MadiiDatabase : RoomDatabase() {
    abstract fun userDao(): UserDao
    abstract fun postDao(): PostDao
}

fun UserEntity.toDomain() = User(uid, username, displayName, bio, photoUrl, followersCount, followingCount, postsCount, privateAccount, discoverable, openMessages)
fun User.toEntity() = UserEntity(uid, username, displayName, bio, photoUrl, followersCount, followingCount, postsCount, privateAccount, discoverable, openMessages)

fun PostEntity.toDomain() = Post(
    id, ownerId, authorId, authorName, authorUsername, authorPhoto, text, mediaUrl,
    MediaType.valueOf(mediaType), createdAt, likeCount, commentCount, repostCount, repostOfId, reposterName, isPrivate,
)

fun Post.toEntity(position: Int) = PostEntity(
    id, position, ownerId, authorId, authorName, authorUsername, authorPhoto, text, mediaUrl,
    mediaType.name, createdAt, likeCount, commentCount, repostCount, repostOfId, reposterName, isPrivate,
)
