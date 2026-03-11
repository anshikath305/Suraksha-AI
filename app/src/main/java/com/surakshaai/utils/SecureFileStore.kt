package com.surakshaai.utils

import android.content.Context
import androidx.security.crypto.EncryptedFile
import androidx.security.crypto.MasterKey
import java.io.File

class SecureFileStore(private val context: Context) {
    private val masterKey by lazy {
        MasterKey.Builder(context)
            .setKeyScheme(MasterKey.KeyScheme.AES256_GCM)
            .build()
    }

    fun encrypt(rawFile: File): File {
        val encryptedDir = File(context.filesDir, "sos_media").apply { mkdirs() }
        val encryptedFile = File(encryptedDir, "${rawFile.nameWithoutExtension}.enc")

        val encrypted = EncryptedFile.Builder(
            context,
            encryptedFile,
            masterKey,
            EncryptedFile.FileEncryptionScheme.AES256_GCM_HKDF_4KB
        ).build()

        rawFile.inputStream().use { input ->
            encrypted.openFileOutput().use { output ->
                input.copyTo(output)
            }
        }
        rawFile.delete()
        return encryptedFile
    }
}

