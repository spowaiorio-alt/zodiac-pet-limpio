package com.zodiacpet

import android.content.Context
import java.util.UUID

/** Estado local de cuenta. No guarda contraseñas, tokens ni credenciales de Google. */
object PetAccount {
    private const val PREFS = "zodiac_pet_account"
    private const val KEY_INSTALL_ID = "install_id"
    private const val KEY_PROVIDER = "provider"
    private const val KEY_UID = "cloud_uid"
    private const val KEY_EMAIL = "account_email"
    private const val KEY_LAST_SYNC = "last_sync_at"
    private const val KEY_SYNC_STATE = "sync_state"

    enum class Provider { GUEST, GOOGLE }
    enum class SyncState { LOCAL_ONLY, READY, SYNCED, NEEDS_ATTENTION }

    data class AccountState(
        val installationId: String,
        val provider: Provider,
        val userId: String?,
        val email: String?,
        val lastSyncAt: Long,
        val syncState: SyncState
    ) {
        val isGuest: Boolean get() = provider == Provider.GUEST
        val isCloudLinked: Boolean get() = provider == Provider.GOOGLE && !userId.isNullOrBlank()
    }

    private fun prefs(context: Context) =
        context.applicationContext.getSharedPreferences(PREFS, Context.MODE_PRIVATE)

    /** Crea una identidad de instalación para el modo invitado; no es una cuenta en la nube. */
    fun state(context: Context): AccountState {
        val p = prefs(context)
        var installId = p.getString(KEY_INSTALL_ID, null)
        if (installId.isNullOrBlank()) {
            installId = UUID.randomUUID().toString()
            p.edit().putString(KEY_INSTALL_ID, installId).apply()
        }
        val provider = runCatching {
            Provider.valueOf(p.getString(KEY_PROVIDER, Provider.GUEST.name) ?: Provider.GUEST.name)
        }.getOrDefault(Provider.GUEST)
        val syncState = runCatching {
            SyncState.valueOf(p.getString(KEY_SYNC_STATE, SyncState.LOCAL_ONLY.name) ?: SyncState.LOCAL_ONLY.name)
        }.getOrDefault(SyncState.LOCAL_ONLY)
        val uid = p.getString(KEY_UID, null)
        return AccountState(
            installationId = installId,
            provider = if (uid.isNullOrBlank()) Provider.GUEST else provider,
            userId = uid,
            email = p.getString(KEY_EMAIL, null),
            lastSyncAt = p.getLong(KEY_LAST_SYNC, 0L),
            syncState = if (uid.isNullOrBlank()) SyncState.LOCAL_ONLY else syncState
        )
    }

    /** Solo debe llamarse después de autenticar realmente con Google/Firebase. */
    fun attachGoogleAccount(context: Context, firebaseUserId: String, email: String? = null) {
        require(firebaseUserId.isNotBlank()) { "La cuenta autenticada no tiene un identificador válido." }
        prefs(context).edit()
            .putString(KEY_PROVIDER, Provider.GOOGLE.name)
            .putString(KEY_UID, firebaseUserId)
            .putString(KEY_EMAIL, email?.takeIf { it.isNotBlank() })
            .putString(KEY_SYNC_STATE, SyncState.READY.name)
            .apply()
    }

    /** Desvincula la nube sin borrar el progreso local ni la identidad de instalación. */
    fun detachToGuest(context: Context) {
        prefs(context).edit()
            .putString(KEY_PROVIDER, Provider.GUEST.name)
            .remove(KEY_UID)
            .remove(KEY_EMAIL)
            .putString(KEY_SYNC_STATE, SyncState.LOCAL_ONLY.name)
            .apply()
    }

    fun markSynced(context: Context, timestamp: Long = System.currentTimeMillis()) {
        check(state(context).isCloudLinked) { "Primero debes vincular una cuenta." }
        prefs(context).edit()
            .putLong(KEY_LAST_SYNC, timestamp)
            .putString(KEY_SYNC_STATE, SyncState.SYNCED.name)
            .apply()
    }

    fun markNeedsAttention(context: Context) {
        if (state(context).isCloudLinked) {
            prefs(context).edit().putString(KEY_SYNC_STATE, SyncState.NEEDS_ATTENTION.name).apply()
        }
    }
}
