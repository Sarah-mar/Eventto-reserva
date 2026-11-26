package com.fourbasis.eventto.screens

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.unit.dp
import com.fourbasis.eventto.components.EmailField
import com.fourbasis.eventto.components.PasswordField
import com.fourbasis.eventto.components.PrimaryButton
import com.fourbasis.eventto.components.isValidEmail
import com.fourbasis.eventto.data.repositories.AuthRepository

@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateToLogin: () -> Unit
) {
    var name by rememberSaveable { mutableStateOf("") }
    var email by rememberSaveable { mutableStateOf("") }
    var password by rememberSaveable { mutableStateOf("") }
    var confirm by rememberSaveable { mutableStateOf("") }

    var nameError by rememberSaveable { mutableStateOf<String?>(null) }
    var emailError by rememberSaveable { mutableStateOf<String?>(null) }
    var passwordError by rememberSaveable { mutableStateOf<String?>(null) }
    var confirmError by rememberSaveable { mutableStateOf<String?>(null) }

    fun submit() {
        nameError = if (name.isBlank()) "Informe seu nome." else null
        emailError = if (!isValidEmail(email)) "Informe um e-mail válido." else null
        passwordError = if (password.length < 6) "A senha precisa ter ao menos 6 caracteres." else null
        confirmError = if (confirm != password) "As senhas não coincidem." else null
        if (listOf(nameError, emailError, passwordError, confirmError).any { it != null }) return

        AuthRepository.register(name, email, password)
            .onSuccess { onRegisterSuccess() }
            .onFailure { emailError = it.message }
    }

    AuthScaffold(tagline = "Cada grande momento começa com um bom plano.") {
        Text(
            "Crie sua conta",
            style = MaterialTheme.typography.headlineMedium,
            color = MaterialTheme.colorScheme.onBackground
        )
        Text(
            "Comece a planejar o seu evento em poucos minutos.",
            style = MaterialTheme.typography.bodyLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(24.dp))

        OutlinedTextField(
            value = name,
            onValueChange = { name = it; nameError = null },
            modifier = Modifier.fillMaxWidth(),
            label = { Text("Nome") },
            leadingIcon = { Icon(Icons.Filled.Person, contentDescription = null) },
            singleLine = true,
            isError = nameError != null,
            supportingText = nameError?.let { { Text(it) } },
            keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words, imeAction = ImeAction.Next),
            shape = MaterialTheme.shapes.medium
        )
        Spacer(Modifier.height(8.dp))
        EmailField(value = email, onValueChange = { email = it; emailError = null }, errorMessage = emailError)
        Spacer(Modifier.height(8.dp))
        PasswordField(
            value = password,
            onValueChange = { password = it; passwordError = null },
            errorMessage = passwordError,
            imeAction = ImeAction.Next
        )
        Spacer(Modifier.height(8.dp))
        PasswordField(
            value = confirm,
            onValueChange = { confirm = it; confirmError = null },
            label = "Confirmar senha",
            errorMessage = confirmError,
            onImeAction = ::submit
        )

        Spacer(Modifier.height(16.dp))
        PrimaryButton(text = "Criar conta", onClick = ::submit)

        Spacer(Modifier.height(8.dp))
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Text("Já tem conta?", color = MaterialTheme.colorScheme.onSurfaceVariant)
            TextButton(onClick = onNavigateToLogin) { Text("Entrar") }
        }
    }
}
