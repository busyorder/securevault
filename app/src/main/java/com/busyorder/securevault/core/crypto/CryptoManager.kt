package com.busyorder.securevault.core.crypto

import android.security.keystore.KeyGenParameterSpec
import android.security.keystore.KeyProperties
import java.io.File
import java.io.FileInputStream
import java.io.FileOutputStream
import java.security.KeyStore
import javax.crypto.Cipher
import javax.crypto.KeyGenerator
import javax.crypto.SecretKey
import javax.crypto.spec.GCMParameterSpec

class CryptoManager {

    private val KEYSTORE = "AndroidKeyStore"
    private val KEY_ALIAS = "SecureVaultKey"
    private val IV_SIZE = 12  // GCM standard IV size

    private val keyStore: KeyStore = KeyStore.getInstance(KEYSTORE).apply {
        load(null)
    }

    init {
        if (!keyStore.containsAlias(KEY_ALIAS)) {
            generateKey()
        }
    }

    private fun generateKey() {
        val keyGenerator = KeyGenerator.getInstance(
            KeyProperties.KEY_ALGORITHM_AES,
            KEYSTORE
        )

        val spec = KeyGenParameterSpec.Builder(
            KEY_ALIAS,
            KeyProperties.PURPOSE_ENCRYPT or KeyProperties.PURPOSE_DECRYPT
        )
            .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
            .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
            .setKeySize(256)
            .build()

        keyGenerator.init(spec)
        keyGenerator.generateKey()
    }

    private fun getSecretKey(): SecretKey {
        return keyStore.getKey(KEY_ALIAS, null) as SecretKey
    }

    fun encryptFile(inputFile: File, outputFile: File) {

        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(Cipher.ENCRYPT_MODE, getSecretKey())

        val iv = cipher.iv
        val inputBytes = FileInputStream(inputFile).use { it.readBytes() }
        val encryptedBytes = cipher.doFinal(inputBytes)

        FileOutputStream(outputFile).use { fos ->
            fos.write(iv)                // write IV (12 bytes)
            fos.write(encryptedBytes)    // write encrypted data
        }
    }

    fun decryptFile(file: File): ByteArray {

        FileInputStream(file).use { fis ->

            val iv = ByteArray(IV_SIZE)
            val read = fis.read(iv)

            if (read != IV_SIZE) {
                throw IllegalStateException("Invalid IV size")
            }

            val encryptedBytes = fis.readBytes()

            val cipher = Cipher.getInstance("AES/GCM/NoPadding")
            cipher.init(
                Cipher.DECRYPT_MODE,
                getSecretKey(),
                GCMParameterSpec(128, iv)
            )

            return cipher.doFinal(encryptedBytes)
        }
    }
    fun getDecryptCipher(iv: ByteArray): Cipher {
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        cipher.init(
            Cipher.DECRYPT_MODE,
            getSecretKey(),
            GCMParameterSpec(128, iv)
        )
        return cipher
    }
}