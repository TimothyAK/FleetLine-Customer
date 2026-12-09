package com.sgu.fleetline.data.api

import android.content.Context
import com.google.gson.Gson
import com.google.gson.JsonObject
import com.sgu.fleetline.data.model.ApiErrorBody
import com.sgu.fleetline.data.session.SessionStore

import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.HttpException
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.io.IOException
import java.util.concurrent.TimeUnit

object ApiClient {
    const val BASE_URL = "https://api.fleetline-sgu.duckdns.org/"

    @Volatile private var api: FleetlineApi? = null
    @Volatile private var sessionStore: SessionStore? = null

    fun sessionStore(context: Context): SessionStore {
        return sessionStore ?: synchronized(this) {
            sessionStore ?: SessionStore(context.applicationContext).also { sessionStore = it }
        }
    }

    fun api(context: Context): FleetlineApi {
        return api ?: synchronized(this) {
            api ?: buildApi(context.applicationContext).also { api = it }
        }
    }

    private fun buildApi(context: Context): FleetlineApi {
        val store = sessionStore(context)
        val authInterceptor = Interceptor { chain ->
            val original = chain.request()
            val token = store.peekToken() ?: runBlocking { store.readToken() }
            val req = if (!token.isNullOrBlank()) {
                original.newBuilder().header("Authorization", "Bearer $token").build()
            } else original
            chain.proceed(req)
        }
        val logging = HttpLoggingInterceptor().apply {
            level = HttpLoggingInterceptor.Level.BASIC
        }
        val client = OkHttpClient.Builder()
            .addInterceptor(authInterceptor)
            .addInterceptor(logging)
            .connectTimeout(20, TimeUnit.SECONDS)
            .readTimeout(30, TimeUnit.SECONDS)
            .writeTimeout(30, TimeUnit.SECONDS)
            .build()

        return Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(client)
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(FleetlineApi::class.java)
    }
}

class ApiException(val code: Int, override val message: String) : Exception(message)

fun Throwable.userMessage(fallback: String = "Something went wrong. Please try again."): String {
    return when (this) {
        is ApiException -> message
        is HttpException -> parseHttpMessage(this) ?: fallback
        is IOException -> "Couldn't connect to the server. Check your internet connection."
        else -> message?.takeIf { it.isNotBlank() } ?: fallback
    }
}

private fun parseHttpMessage(e: HttpException): String? {
    val body = try { e.response()?.errorBody()?.string() } catch (_: Throwable) { null } ?: return null
    return try {
        val parsed = Gson().fromJson(body, ApiErrorBody::class.java)
        when (val m = parsed.message) {
            is String -> m
            is List<*> -> m.filterIsInstance<String>().joinToString("\n").ifBlank { null }
            else -> {
                // sometimes message is an object/array in json; fallback to raw "message" field
                val obj = Gson().fromJson(body, JsonObject::class.java)
                val msg = obj.get("message")
                when {
                    msg == null || msg.isJsonNull -> null
                    msg.isJsonPrimitive -> msg.asString
                    msg.isJsonArray -> msg.asJsonArray.mapNotNull { el -> if (el.isJsonPrimitive) el.asString else null }.joinToString("\n").ifBlank { null }
                    else -> null
                }
            }
        } ?: parsed.error
    } catch (_: Throwable) {
        null
    }
}

suspend fun <T> apiCall(block: suspend () -> T): Result<T> {
    return try {
        Result.success(block())
    } catch (t: Throwable) {
        Result.failure(t)
    }
}
