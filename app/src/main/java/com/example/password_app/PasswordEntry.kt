package com.example.password_app

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "passwords")
data class PasswordEntry(
    @PrimaryKey(autoGenerate = true)
    val id: Long = 0,
    val accountName: String,
    val username: String,
    val encryptedPassword: String, // AES-encrypted Base64 string
    val createdAt: Long = System.currentTimeMillis()
)