package com.example.password_app

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

class PasswordViewModel(application: Application) : AndroidViewModel(application) {
    private val dao = AppDatabase.getDatabase(application).passwordDao()
    private val repo = PasswordRepository(dao)

    val passwords: StateFlow<List<PasswordEntry>> = repo.getAll()
        .stateIn(
            scope = viewModelScope,
            started = SharingStarted.WhileSubscribed(5000),
            initialValue = emptyList()
        )

    fun add(accountName: String, username: String, password: String) = viewModelScope.launch {
        repo.insert(accountName.trim(), username.trim(), password)
    }

    fun update(entry: PasswordEntry, newPlainPassword: String? = null) = viewModelScope.launch {
        repo.update(entry, newPlainPassword)
    }

    fun delete(entry: PasswordEntry) = viewModelScope.launch {
        repo.delete(entry)
    }

    fun decrypt(entry: PasswordEntry): String = repo.decryptPassword(entry)
}