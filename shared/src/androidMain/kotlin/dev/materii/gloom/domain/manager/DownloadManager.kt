package dev.materii.gloom.domain.manager

import android.annotation.SuppressLint
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.IntentFilter
import android.os.Build
import android.os.Environment
import android.os.Handler
import android.os.Looper
import androidx.core.content.getSystemService
import androidx.core.net.toUri
import com.benasher44.uuid.uuid4
import kotlinx.coroutines.*
import java.io.File
import java.io.IOException
import java.net.HttpURLConnection
import java.net.URL
import kotlin.coroutines.resume
import kotlin.coroutines.resumeWithException
import android.app.DownloadManager as AndroidDownloadManager

actual class DownloadManager(
    private val context: Context,
    private val authManager: AuthManager
) {

    private val downloadManager = context.getSystemService<AndroidDownloadManager>()!!
    private val downloadScope = CoroutineScope(Dispatchers.IO)
    private val gloomDownloadFolder = File(
        Environment.getExternalStorageDirectory(),
        Environment.DIRECTORY_DOWNLOADS
    ).resolve("Gloom")

    actual fun download(url: String, fileName: String?, block: (String) -> Unit) {
        val name = fileName ?: url.toUri().lastPathSegment ?: "${uuid4()}.blob"
        downloadScope.launch {
            download(url, File(gloomDownloadFolder, name)).also {
                Handler(Looper.getMainLooper()).post {
                    if (it.exists()) {
                        block(it.absolutePath)
                    }
                }
            }
        }
    }

    @SuppressLint("UnspecifiedRegisterReceiverFlag")
    suspend fun download(url: String, out: File): File {
        out.parentFile?.mkdirs()

        val resolvedUrl = try {
            withContext(Dispatchers.IO) {
                (URL(url).openConnection() as HttpURLConnection).run {
                    instanceFollowRedirects = false
                    requestMethod = "GET"
                    setRequestProperty("Authorization", "Bearer ${authManager.authToken}")
                    connect()
                    val location = if (responseCode == HttpURLConnection.HTTP_MOVED_TEMP ||
                        responseCode == HttpURLConnection.HTTP_MOVED_PERM
                    ) {
                        getHeaderField("Location")
                    } else null
                    disconnect()
                    location ?: url
                }
            }
        } catch (_: Exception) {
            url
        }

        return suspendCancellableCoroutine { continuation ->
            val receiver = object : BroadcastReceiver() {
                var dlId = 0L

                @SuppressLint("Range")
                override fun onReceive(context: Context, intent: Intent) {
                    val id = intent.getLongExtra(AndroidDownloadManager.EXTRA_DOWNLOAD_ID, -1)

                    if (dlId != id) return

                    val (status, reason) = AndroidDownloadManager.Query().run {
                        setFilterById(dlId)

                        val cursor = downloadManager.query(this)
                            .apply { moveToFirst() }

                        if (cursor == null || cursor.count == 0) {
                            -1 to -1
                        } else {
                            val status =
                                cursor.run { getInt(getColumnIndex(AndroidDownloadManager.COLUMN_STATUS)) }
                            val reason =
                                cursor.run { getInt(getColumnIndex(AndroidDownloadManager.COLUMN_REASON)) }

                            cursor.close()
                            status to reason
                        }
                    }

                    when (status) {
                        -1 -> {
                            context.unregisterReceiver(this)
                            continuation.resumeWithException(IOException("Download canceled"))
                        }

                        AndroidDownloadManager.STATUS_SUCCESSFUL -> {
                            context.unregisterReceiver(this)
                            continuation.resume(out)
                        }

                        AndroidDownloadManager.STATUS_FAILED -> {
                            context.unregisterReceiver(this)
                            continuation.resumeWithException(
                                IOException("Failed to download $url (Reason: $reason)")
                            )
                        }

                        else -> {}
                    }
                }
            }

            @SuppressLint("UnspecifiedRegisterReceiverFlag")
            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                context.registerReceiver(
                    receiver,
                    IntentFilter(AndroidDownloadManager.ACTION_DOWNLOAD_COMPLETE),
                    Context.RECEIVER_EXPORTED
                )
            } else {
                context.registerReceiver(
                    receiver,
                    IntentFilter(AndroidDownloadManager.ACTION_DOWNLOAD_COMPLETE)
                )
            }

            continuation.invokeOnCancellation {
                runCatching { context.unregisterReceiver(receiver) }
                downloadManager.remove(receiver.dlId)
            }

            receiver.dlId = AndroidDownloadManager.Request(resolvedUrl.toUri()).run {
                setTitle("Gloom: Downloading ${out.name}")
                setNotificationVisibility(AndroidDownloadManager.Request.VISIBILITY_VISIBLE)
                setDestinationUri(out.toUri())

                if (resolvedUrl == url) {
                    addRequestHeader("Authorization", "Bearer ${authManager.authToken}")
                }



                downloadManager.enqueue(this)
            }
        }
    }
}
