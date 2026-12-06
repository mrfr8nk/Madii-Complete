package com.madii.app.data.notifications

import android.Manifest
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.ProcessLifecycleOwner
import com.madii.app.MainActivity
import com.madii.app.R
import com.madii.app.data.auth.AuthRepository
import com.madii.app.data.prefs.PrefsRepository
import com.madii.app.di.ApplicationScope
import com.madii.app.domain.AppNotification
import com.madii.app.domain.NotificationType
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.CoroutineScope
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.launch
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Surfaces new Firestore notifications as system notifications while the app process is alive in the background.
 * For delivery when the process is dead, add FCM + a Cloud Function that writes to the same collection.
 */
@Singleton
class SystemNotifier @Inject constructor(
    @ApplicationContext private val context: Context,
    private val auth: AuthRepository,
    private val repo: NotificationRepository,
    private val prefs: PrefsRepository,
    @ApplicationScope private val scope: CoroutineScope,
) {
    private var started = false

    fun start() {
        if (started) return
        started = true
        createChannel()
        scope.launch {
            auth.session.collectLatest { uid ->
                if (uid == null) return@collectLatest
                val seen = mutableSetOf<String>()
                var first = true
                repo.notifications.collect { list ->
                    val fresh = list.filter { it.id !in seen && !it.read }
                    seen += list.map { it.id }
                    if (first) { first = false; return@collect } // don't replay history on launch
                    if (ProcessLifecycleOwner.get().lifecycle.currentState.isAtLeast(Lifecycle.State.STARTED)) return@collect
                    val p = prefs.prefs.first()
                    fresh.filter {
                        when (it.type) {
                            NotificationType.Like, NotificationType.Repost -> p.notifyLikes
                            NotificationType.Comment -> p.notifyComments
                            NotificationType.Follow -> p.notifyFollows
                            NotificationType.Message -> p.notifyMessages
                        }
                    }.forEach(::show)
                }
            }
        }
    }

    private fun createChannel() {
        val channel = NotificationChannel(CHANNEL, context.getString(R.string.channel_social), NotificationManager.IMPORTANCE_DEFAULT)
            .apply { description = context.getString(R.string.channel_social_desc) }
        context.getSystemService(NotificationManager::class.java).createNotificationChannel(channel)
    }

    private fun show(n: AppNotification) {
        if (Build.VERSION.SDK_INT >= 33 &&
            ContextCompat.checkSelfPermission(context, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED
        ) return
        val (title, body) = when (n.type) {
            NotificationType.Like -> n.actorName to "liked your post"
            NotificationType.Repost -> n.actorName to "reposted your post"
            NotificationType.Comment -> n.actorName to "commented: ${n.preview.orEmpty()}"
            NotificationType.Follow -> n.actorName to "started following you"
            NotificationType.Message -> n.actorName to n.preview.orEmpty()
        }
        val open = PendingIntent.getActivity(
            context, 0, Intent(context, MainActivity::class.java).addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP),
            PendingIntent.FLAG_IMMUTABLE or PendingIntent.FLAG_UPDATE_CURRENT,
        )
        val notification = NotificationCompat.Builder(context, CHANNEL)
            .setSmallIcon(R.drawable.ic_stat_madii)
            .setColor(0xFFFFB38A.toInt())
            .setContentTitle(title)
            .setContentText(body)
            .setAutoCancel(true)
            .setContentIntent(open)
            .build()
        NotificationManagerCompat.from(context).notify(n.id.hashCode(), notification)
    }

    private companion object { const val CHANNEL = "social" }
}
