package dev.materii.gloom.domain.manager

expect class DownloadManager {

    fun download(
        url: String,
        fileName: String? = null,
        block: (String) -> Unit = {}
    )

}