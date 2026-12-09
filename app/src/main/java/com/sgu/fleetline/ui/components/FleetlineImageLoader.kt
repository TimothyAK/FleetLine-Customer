package com.sgu.fleetline.ui.components

import android.content.Context
import coil.ImageLoader
import com.sgu.fleetline.data.api.ApiClient
import kotlinx.coroutines.runBlocking
import okhttp3.OkHttpClient
import java.util.concurrent.TimeUnit

/**
 * Coil loader that sends the same bearer token as the API client, so protected
 * photos (for example the driving licence) can be rendered.
 */
object FleetlineImageLoader {

    fun create(context: Context): ImageLoader {
        val appContext = context.applicationContext
        val session = ApiClient.sessionStore(appContext)
        val client = OkHttpClient.Builder()
            .addInterceptor { chain ->
                val token = session.peekToken() ?: runBlocking { session.readToken() }
                val request = if (!token.isNullOrBlank()) {
                    chain.request()
                        .newBuilder()
                        .header("Authorization", "Bearer $token")
                        .build()
                } else {
                    chain.request()
                }
                chain.proceed(request)
            }
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .build()

        return ImageLoader.Builder(appContext)
            .okHttpClient(client)
            .crossfade(true)
            .build()
    }
}
