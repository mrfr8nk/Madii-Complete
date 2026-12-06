package com.madii.app.data.media

import android.content.Context
import android.graphics.Bitmap
import android.graphics.BitmapFactory
import android.graphics.Matrix
import android.net.Uri
import android.provider.OpenableColumns
import androidx.exifinterface.media.ExifInterface
import com.google.firebase.storage.FirebaseStorage
import com.google.firebase.storage.StorageMetadata
import com.madii.app.data.auth.AuthException
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.channelFlow
import kotlinx.coroutines.tasks.await
import kotlinx.coroutines.withContext
import java.io.File
import java.io.FileOutputStream
import javax.inject.Inject
import javax.inject.Singleton
import kotlin.math.max
import kotlin.math.min

sealed interface UploadEvent {
    data class Progress(val fraction: Float) : UploadEvent
    data class Done(val url: String) : UploadEvent
}

interface MediaRepository {
    /** Uploads to [path]. Images are downscaled and re-encoded first; videos are capped at 100 MB. */
    fun upload(uri: Uri, path: String, isVideo: Boolean): Flow<UploadEvent>
}

@Singleton
class FirebaseMediaRepository @Inject constructor(
    @ApplicationContext private val context: Context,
    private val storage: FirebaseStorage,
) : MediaRepository {

    override fun upload(uri: Uri, path: String, isVideo: Boolean): Flow<UploadEvent> = channelFlow {
        val source: Uri
        val contentType: String
        if (isVideo) {
            if (sizeOf(uri) > 100L * 1024 * 1024) throw AuthException("Videos can be up to 100 MB.")
            source = uri
            contentType = context.contentResolver.getType(uri) ?: "video/mp4"
        } else {
            source = Uri.fromFile(compressImage(uri))
            contentType = "image/jpeg"
        }
        val ref = storage.reference.child(path)
        val task = ref.putFile(source, StorageMetadata.Builder().setContentType(contentType).build())
        task.addOnProgressListener { trySend(UploadEvent.Progress(it.bytesTransferred.toFloat() / it.totalByteCount.coerceAtLeast(1))) }
        task.await()
        send(UploadEvent.Done(ref.downloadUrl.await().toString()))
    }

    private fun sizeOf(uri: Uri): Long =
        context.contentResolver.query(uri, arrayOf(OpenableColumns.SIZE), null, null, null)?.use {
            if (it.moveToFirst()) it.getLong(0) else 0L
        } ?: 0L

    private suspend fun compressImage(uri: Uri): File = withContext(Dispatchers.IO) {
        val resolver = context.contentResolver
        val bounds = BitmapFactory.Options().apply { inJustDecodeBounds = true }
        resolver.openInputStream(uri)?.use { BitmapFactory.decodeStream(it, null, bounds) }
        var sample = 1
        while (max(bounds.outWidth, bounds.outHeight) / sample > 3200) sample *= 2

        val decoded = resolver.openInputStream(uri)?.use {
            BitmapFactory.decodeStream(it, null, BitmapFactory.Options().apply { inSampleSize = sample })
        } ?: throw AuthException("Couldn't read that image.")

        val rotation = resolver.openInputStream(uri)?.use {
            when (ExifInterface(it).getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL)) {
                ExifInterface.ORIENTATION_ROTATE_90 -> 90f
                ExifInterface.ORIENTATION_ROTATE_180 -> 180f
                ExifInterface.ORIENTATION_ROTATE_270 -> 270f
                else -> 0f
            }
        } ?: 0f

        val scale = min(1f, 1600f / max(decoded.width, decoded.height))
        val matrix = Matrix().apply { postScale(scale, scale); postRotate(rotation) }
        val out = Bitmap.createBitmap(decoded, 0, 0, decoded.width, decoded.height, matrix, true)

        File.createTempFile("upload", ".jpg", context.cacheDir).also { file ->
            FileOutputStream(file).use { out.compress(Bitmap.CompressFormat.JPEG, 85, it) }
        }
    }
}
