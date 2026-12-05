package com.leandrorosa.espelho

import java.security.SecureRandom
import java.util.Base64
import javax.crypto.Cipher
import javax.crypto.spec.GCMParameterSpec
import javax.crypto.spec.SecretKeySpec

/** AES-256-GCM. Saída: base64url(iv de 12 bytes + texto cifrado + tag). */
object Crypto {
    private val random = SecureRandom()
    private val encoder = Base64.getUrlEncoder().withoutPadding()

    fun randomToken(bytes: Int): String =
        encoder.encodeToString(ByteArray(bytes).also { random.nextBytes(it) })

    fun encrypt(plain: String, key: String): String {
        val iv = ByteArray(12).also { random.nextBytes(it) }
        val cipher = Cipher.getInstance("AES/GCM/NoPadding")
        val secret = SecretKeySpec(Base64.getUrlDecoder().decode(key), "AES")
        cipher.init(Cipher.ENCRYPT_MODE, secret, GCMParameterSpec(128, iv))
        return encoder.encodeToString(iv + cipher.doFinal(plain.toByteArray(Charsets.UTF_8)))
    }
}
