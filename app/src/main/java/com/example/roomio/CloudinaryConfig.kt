package com.example.roomio

import android.content.Context
import com.cloudinary.android.MediaManager

object CloudinaryConfig {

    // Cloud name is public — safe to hardcode.
    // API key and API secret are NEVER needed on the client.
    // Uploads use an unsigned preset configured in the Cloudinary dashboard.
    private const val CLOUD_NAME    = "dr9pkrqrg"
    private const val API_KEY       = "348354126282625"
    private const val UPLOAD_PRESET = "roomio_unsigned"

    private var initialized = false

    fun init(context: Context) {
        if (initialized) return
        // Only cloud_name is passed — no api_key or api_secret on the client
        MediaManager.init(context, mapOf(
            "cloud_name" to CLOUD_NAME,
            "api_key"    to API_KEY
        ))
        initialized = true
    }

    /**
     * Returns the upload preset name for unsigned uploads.
     * In Cloudinary dashboard: Settings → Upload → Upload presets → Add preset → Signing mode: Unsigned
     */
    fun uploadPreset(): String = UPLOAD_PRESET

    /**
     * Builds an optimised Cloudinary delivery URL.
     * Accepts either a full https:// URL or a bare public ID.
     */
    fun buildUrl(imageUrl: String, width: Int = 400, height: Int = 300): String {
        if (imageUrl.isBlank()) return ""
        if (imageUrl.startsWith("http")) return imageUrl
        return "https://res.cloudinary.com/$CLOUD_NAME/image/upload" +
               "/c_fill,w_$width,h_$height,q_auto,f_auto/$imageUrl"
    }
}
