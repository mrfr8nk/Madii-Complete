package com.madii.app.di

import android.content.Context
import androidx.room.Room
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.madii.app.BuildConfig
import com.madii.app.data.auth.AuthRepository
import com.google.firebase.storage.FirebaseStorage
import com.madii.app.data.auth.FirebaseAuthRepository
import com.madii.app.data.chat.ChatRepository
import com.madii.app.data.chat.FirestoreChatRepository
import com.madii.app.data.media.FirebaseMediaRepository
import com.madii.app.data.media.MediaRepository
import com.madii.app.data.notifications.FirestoreNotificationRepository
import com.madii.app.data.notifications.NotificationRepository
import com.madii.app.data.posts.FirestorePostRepository
import com.madii.app.data.posts.PostRepository
import com.madii.app.data.social.FirestoreSocialGraphRepository
import com.madii.app.data.social.SocialGraphRepository
import com.madii.app.data.local.PostDao
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.SupervisorJob
import javax.inject.Qualifier
import com.madii.app.data.local.MadiiDatabase
import com.madii.app.data.local.UserDao
import com.madii.app.data.remote.MadiiApi
import com.madii.app.data.user.FirestoreUserRepository
import com.madii.app.data.user.UserRepository
import dagger.Binds
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.kotlinx.serialization.asConverterFactory
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {
    @Provides @Singleton @ApplicationScope
    fun appScope(): CoroutineScope = CoroutineScope(SupervisorJob() + Dispatchers.Default)

    @Provides @Singleton fun storage(): FirebaseStorage = FirebaseStorage.getInstance()
    @Provides fun postDao(db: MadiiDatabase): PostDao = db.postDao()

    @Provides @Singleton fun firebaseAuth(): FirebaseAuth = FirebaseAuth.getInstance()
    @Provides @Singleton fun firestore(): FirebaseFirestore = FirebaseFirestore.getInstance()

    @Provides @Singleton
    fun database(@ApplicationContext context: Context): MadiiDatabase =
        Room.databaseBuilder(context, MadiiDatabase::class.java, "madii.db")
            .fallbackToDestructiveMigration() // cache only; Firestore is the source of truth
            .build()

    @Provides fun userDao(db: MadiiDatabase): UserDao = db.userDao()

    @Provides @Singleton
    fun okHttp(): OkHttpClient = OkHttpClient.Builder()
        .connectTimeout(15, TimeUnit.SECONDS)
        .readTimeout(20, TimeUnit.SECONDS)
        .apply {
            if (BuildConfig.DEBUG) addInterceptor(HttpLoggingInterceptor().apply { level = HttpLoggingInterceptor.Level.BASIC })
        }
        .build()

    @Provides @Singleton
    fun retrofit(client: OkHttpClient): Retrofit = Retrofit.Builder()
        .baseUrl(BuildConfig.API_BASE_URL)
        .client(client)
        .addConverterFactory(Json { ignoreUnknownKeys = true }.asConverterFactory("application/json".toMediaType()))
        .build()

    @Provides @Singleton fun api(retrofit: Retrofit): MadiiApi = retrofit.create(MadiiApi::class.java)
}

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {
    @Binds abstract fun auth(impl: FirebaseAuthRepository): AuthRepository
    @Binds abstract fun users(impl: FirestoreUserRepository): UserRepository
    @Binds abstract fun posts(impl: FirestorePostRepository): PostRepository
    @Binds abstract fun graph(impl: FirestoreSocialGraphRepository): SocialGraphRepository
    @Binds abstract fun notifications(impl: FirestoreNotificationRepository): NotificationRepository
    @Binds abstract fun chats(impl: FirestoreChatRepository): ChatRepository
    @Binds abstract fun media(impl: FirebaseMediaRepository): MediaRepository
}

@Qualifier
@Retention(AnnotationRetention.BINARY)
annotation class ApplicationScope
