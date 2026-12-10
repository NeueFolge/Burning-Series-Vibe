package dev.neuefolge.burningseriesvibe.settings

/** Platform encryption for secrets stored in the settings file. */
interface SecretCipher {
    fun encrypt(plain: String): String?

    /** Returns null if the value cannot be decrypted (e.g. key lost after restore). */
    fun decrypt(encrypted: String): String?
}
