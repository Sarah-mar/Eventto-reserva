package com.fourbasis.eventto.data.repositories

import com.fourbasis.eventto.data.models.User
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import java.util.UUID

/**
 * Autenticação em memória (sem backend). Para produção, troque a implementação
 * por Firebase Auth, Supabase ou uma API própria mantendo a mesma interface.
 */
object AuthRepository {

    private data class Account(val user: User, val password: String)

    private val accounts = mutableMapOf<String, Account>()

    private val _currentUser = MutableStateFlow<User?>(null)
    val currentUser: StateFlow<User?> = _currentUser.asStateFlow()

    init {
        // Conta de demonstração
        register("Convidada Demo", "demo@eventto.com", "123456")
        _currentUser.value = null
    }

    fun login(email: String, password: String): Result<User> {
        val account = accounts[email.trim().lowercase()]
            ?: return Result.failure(IllegalArgumentException("E-mail não encontrado."))
        if (account.password != password) {
            return Result.failure(IllegalArgumentException("Senha incorreta."))
        }
        _currentUser.value = account.user
        return Result.success(account.user)
    }

    fun register(name: String, email: String, password: String): Result<User> {
        val key = email.trim().lowercase()
        if (accounts.containsKey(key)) {
            return Result.failure(IllegalArgumentException("Este e-mail já está cadastrado."))
        }
        val user = User(UUID.randomUUID().toString(), name.trim(), key)
        accounts[key] = Account(user, password)
        _currentUser.value = user
        return Result.success(user)
    }

    fun logout() {
        _currentUser.value = null
    }
}
