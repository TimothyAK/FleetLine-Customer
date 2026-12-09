package com.sgu.fleetline.data.session

import android.content.Context
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map

private val Context.sessionDataStore by preferencesDataStore(name = "fleetline_session")

class SessionStore(private val context: Context) {
    private val tokenKey = stringPreferencesKey("access_token")
    private val userNameKey = stringPreferencesKey("user_name")
    private val userEmailKey = stringPreferencesKey("user_email")
    private val userPhoneKey = stringPreferencesKey("user_phone")
    private val userIdKey = stringPreferencesKey("user_id")

    @Volatile private var cachedToken: String? = null

    val tokenFlow: Flow<String?> = context.sessionDataStore.data.map { it[tokenKey] }
    val userNameFlow: Flow<String?> = context.sessionDataStore.data.map { it[userNameKey] }
    val userEmailFlow: Flow<String?> = context.sessionDataStore.data.map { it[userEmailKey] }
    val userPhoneFlow: Flow<String?> = context.sessionDataStore.data.map { it[userPhoneKey] }
    val userIdFlow: Flow<Int?> = context.sessionDataStore.data.map { it[userIdKey]?.toIntOrNull() }

    suspend fun readToken(): String? {
        cachedToken?.let { return it }
        val token = tokenFlow.first()
        cachedToken = token
        return token
    }

    fun peekToken(): String? = cachedToken

    suspend fun saveSession(token: String, userId: Int, name: String, email: String, phone: String?) {
        cachedToken = token
        context.sessionDataStore.edit {
            it[tokenKey] = token
            it[userIdKey] = userId.toString()
            it[userNameKey] = name
            it[userEmailKey] = email
            if (phone == null) it.remove(userPhoneKey) else it[userPhoneKey] = phone
        }
    }

    suspend fun saveProfile(name: String, email: String, phone: String?) {
        context.sessionDataStore.edit {
            it[userNameKey] = name
            it[userEmailKey] = email
            if (phone == null) it.remove(userPhoneKey) else it[userPhoneKey] = phone
        }
    }

    suspend fun clear() {
        cachedToken = null
        context.sessionDataStore.edit { it.clear() }
    }
}
