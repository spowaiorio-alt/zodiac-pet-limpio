package com.zodiacpet

import android.content.Context

/** Respaldo remoto versionado. La implementación real se conectará a Firebase en una etapa configurada. */
data class CloudPetBackup(
    val ownerId: String,
    val json: String,
    val revision: Long,
    val updatedAt: Long
)

/** Contrato para Firestore u otro proveedor; nunca debe almacenar contraseñas ni tokens aquí. */
interface PetCloudGateway {
    fun download(ownerId: String): CloudPetBackup?
    fun upload(ownerId: String, json: String, expectedRevision: Long?): CloudPetBackup
}

/**
 * Coordinador conservador: no sobrescribe automáticamente datos locales ni remotos.
 * La descarga requiere confirmación explícita porque restaurar reemplaza el guardado local.
 */
object PetCloudSync {
    sealed class Result {
        data class Uploaded(val revision: Long, val updatedAt: Long) : Result()
        data class DownloadAvailable(val backup: CloudPetBackup) : Result()
        data class Restored(val itemCount: Int, val revision: Long) : Result()
        data class Conflict(val message: String) : Result()
        data class NotReady(val message: String) : Result()
    }

    fun checkRemote(context: Context, gateway: PetCloudGateway): Result {
        val account = PetAccount.state(context)
        if (!account.isCloudLinked) return Result.NotReady("Vincula primero una cuenta de Google.")
        return try {
            val remote = gateway.download(account.userId!!)
                ?: return Result.NotReady("Todavía no existe un respaldo en la nube.")
            if (remote.ownerId != account.userId) return Result.Conflict("El respaldo pertenece a otra cuenta.")
            Result.DownloadAvailable(remote)
        } catch (error: Exception) {
            PetAccount.markNeedsAttention(context)
            Result.NotReady(error.message ?: "No se pudo consultar el respaldo remoto.")
        }
    }

    /** Sube el estado local solo con la revisión remota que el usuario acaba de comprobar. */
    fun uploadLocal(context: Context, gateway: PetCloudGateway, expectedRemoteRevision: Long?): Result {
        val account = PetAccount.state(context)
        if (!account.isCloudLinked) return Result.NotReady("Vincula primero una cuenta de Google.")
        return try {
            val json = PetBackup.create(context)
            val uploaded = gateway.upload(account.userId!!, json, expectedRemoteRevision)
            if (uploaded.ownerId != account.userId) return Result.Conflict("El servidor devolvió una cuenta distinta.")
            PetAccount.markSynced(context, uploaded.updatedAt)
            Result.Uploaded(uploaded.revision, uploaded.updatedAt)
        } catch (error: Exception) {
            PetAccount.markNeedsAttention(context)
            Result.Conflict(error.message ?: "No se pudo subir el respaldo.")
        }
    }

    /** La restauración remota es siempre manual y exige confirmación explícita. */
    fun restoreRemote(context: Context, backup: CloudPetBackup, confirmed: Boolean): Result {
        val account = PetAccount.state(context)
        if (!account.isCloudLinked) return Result.NotReady("Vincula primero una cuenta de Google.")
        if (backup.ownerId != account.userId) return Result.Conflict("El respaldo pertenece a otra cuenta.")
        if (!confirmed) return Result.NotReady("La restauración necesita confirmación explícita.")
        return try {
            val count = PetBackup.restore(context, backup.json)
            PetAccount.markSynced(context, backup.updatedAt)
            Result.Restored(count, backup.revision)
        } catch (error: Exception) {
            PetAccount.markNeedsAttention(context)
            Result.Conflict(error.message ?: "No se pudo restaurar el respaldo.")
        }
    }
}
