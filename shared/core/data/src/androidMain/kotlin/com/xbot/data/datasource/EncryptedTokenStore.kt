package com.xbot.data.datasource

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.core.DataStoreFactory
import androidx.datastore.core.Serializer
import androidx.datastore.core.handlers.ReplaceFileCorruptionHandler
import androidx.datastore.tink.AeadSerializer
import arrow.core.Either
import arrow.core.getOrElse
import co.touchlab.kermit.Logger
import com.google.crypto.tink.Aead
import com.google.crypto.tink.KeyTemplates
import com.google.crypto.tink.RegistryConfiguration
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import java.io.File
import java.io.InputStream
import java.io.OutputStream
import kotlinx.coroutines.flow.first

internal class EncryptedTokenStore(private val context: Context) : SecureTokenStore {

    private val log = Logger.withTag("Session")
    private val dataStore: DataStore<String> by lazy { createDataStore() }

    override suspend fun read(): String? = dataStore.data.first().ifEmpty { null }

    override suspend fun write(token: String?) {
        val _ = dataStore.updateData { token.orEmpty() }
    }

    private fun createDataStore(): DataStore<String> = DataStoreFactory.create(
        serializer = AeadSerializer(
            aead = sessionAead(),
            wrappedSerializer = TokenSerializer,
            associatedData = SESSION_FILE_NAME.encodeToByteArray()
        ),
        corruptionHandler = ReplaceFileCorruptionHandler { "" },
        produceFile = { sessionFile() }
    )

    // Keystore keys are lost on restore to another device and on some OEM updates.
    private fun sessionAead(): Aead = Either.catch { buildAead() }.getOrElse { error ->
        log.w(error) { "Session key is unusable, starting signed out" }
        val _ = context.deleteSharedPreferences(KEYSET_PREFS_NAME)
        val _ = sessionFile().delete()
        buildAead()
    }

    private fun buildAead(): Aead {
        AeadConfig.register()
        return AndroidKeysetManager.Builder()
            .withSharedPref(context, KEYSET_NAME, KEYSET_PREFS_NAME)
            .withKeyTemplate(KeyTemplates.get("AES256_GCM"))
            .withMasterKeyUri(MASTER_KEY_URI)
            .build()
            .keysetHandle
            .getPrimitive(RegistryConfiguration.get(), Aead::class.java)
    }

    private fun sessionFile() = File(context.filesDir, SESSION_FILE_NAME)
}

private object TokenSerializer : Serializer<String> {
    override val defaultValue: String = ""

    override suspend fun readFrom(input: InputStream): String = input.readBytes().decodeToString()

    override suspend fun writeTo(t: String, output: OutputStream) {
        output.write(t.encodeToByteArray())
    }
}

// Excluded from backups in android-app/src/main/res/xml/{backup_rules,data_extraction_rules}.xml.
private const val SESSION_FILE_NAME = "session.pb"
private const val KEYSET_PREFS_NAME = "session_keyset"
private const val KEYSET_NAME = "session_keyset"
private const val MASTER_KEY_URI = "android-keystore://session_master_key"
