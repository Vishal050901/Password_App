package com.example.password_app

import kotlinx.coroutines.flow.Flow


class PasswordRepository(private val dao: PasswordDao) {

    fun getAll() : Flow<List<PasswordEntry>> = dao.getAll()

    suspend fun insert(accountName: String, username: String, passwordPlain: String) {
        val enc = CryptoUtils.encrypt(passwordPlain)
        val entry = PasswordEntry(accountName = accountName, username = username, encryptedPassword = enc)
        dao.insert(entry)
    }

    suspend fun update(entry: PasswordEntry, newPlainPassword: String? = null) {
        val updated = if (newPlainPassword != null) {
            entry.copy(encryptedPassword = CryptoUtils.encrypt(newPlainPassword))
        } else entry
        dao.update(updated)
    }

    suspend fun delete(entry: PasswordEntry) = dao.delete(entry)

    fun decryptPassword(entry: PasswordEntry): String {
        return try {
            CryptoUtils.decrypt(entry.encryptedPassword)
        } catch (e: Exception) {
            "Decryption error"
        }
    }
}
