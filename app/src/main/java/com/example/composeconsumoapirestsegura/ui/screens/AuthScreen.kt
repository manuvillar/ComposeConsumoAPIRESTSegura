package com.example.composeconsumoapirestsegura.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.composeconsumoapirestsegura.data.model.UiState
import kotlinx.coroutines.flow.StateFlow

/**
 * Pantalla de autenticación que permite al usuario registrarse o iniciar sesión
 *
 * Esta pantalla tiene dos modos:
 * - Modo Login: Para usuarios que ya tienen cuenta
 * - Modo Registro: Para usuarios nuevos
 *
 * El usuario puede cambiar entre ambos modos con un botón
 *
 * @param authState Estado actual de la autenticación (Loading, Success, Error, Idle)
 * @param onLoginClick Callback que se ejecuta cuando el usuario pulsa "Entrar"
 * @param onRegisterClick Callback que se ejecuta cuando el usuario pulsa "Crear cuenta"
 * @param onAuthSuccess Callback que se ejecuta cuando la autenticación es exitosa (para navegar)
 */
@Composable
fun AuthScreen(
    authState: StateFlow<UiState<String>>,
    onLoginClick: (String, String) -> Unit,
    onRegisterClick: (String, String) -> Unit,
    onAuthSuccess: () -> Unit
) {
    /**
     * Estados locales para los campos del formulario
     * remember mantiene estos valores entre recomposiciones
     * mutableStateOf hace que Compose se redibuje cuando cambian
     */
    var username by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var isLoginMode by remember { mutableStateOf(true) }

    /**
     * Observamos el estado de autenticación como un State de Compose
     * collectAsState convierte el Flow en un State que Compose puede observar
     */
    val currentAuthState by authState.collectAsState()

    /**
     * LaunchedEffect se ejecuta cuando cambia currentAuthState
     * Lo usamos para navegar automáticamente cuando el login sea exitoso
     */
    LaunchedEffect(currentAuthState) {
        if (currentAuthState is UiState.Success) {
            onAuthSuccess()
        }
    }

    /**
     * Column organiza los elementos verticalmente
     * Modifier permite configurar el tamaño, padding, etc.
     */
    Column(
        modifier = Modifier
            .fillMaxSize() // Ocupa todo el espacio disponible
            .padding(16.dp), // Margen interno de 16dp
        horizontalAlignment = Alignment.CenterHorizontally, // Centra horizontalmente
        verticalArrangement = Arrangement.Center // Centra verticalmente
    ) {
        /**
         * Título que cambia según el modo (Login o Registro)
         */
        Text(
            text = if (isLoginMode) "Iniciar Sesión" else "Registrarse",
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.padding(bottom = 32.dp)
        )

        /**
         * Campo de texto para el usuario
         * OutlinedTextField es un campo con borde (estilo Material Design)
         */
        OutlinedTextField(
            value = username,
            onValueChange = { username = it }, // Se ejecuta cada vez que el usuario escribe
            label = { Text("Usuario") },
            singleLine = true, // No permite saltos de línea
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 16.dp)
        )

        /**
         * Campo de texto para la contraseña
         * PasswordVisualTransformation oculta el texto con asteriscos
         */
        OutlinedTextField(
            value = password,
            onValueChange = { password = it },
            label = { Text("Contraseña") },
            singleLine = true,
            visualTransformation = PasswordVisualTransformation(), // Oculta la contraseña
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
            modifier = Modifier
                .fillMaxWidth()
                .padding(bottom = 24.dp)
        )

        /**
         * Botón principal que cambia de texto según el modo
         */
        Button(
            onClick = {
                // Llamamos al callback correspondiente según el modo
                if (isLoginMode) {
                    onLoginClick(username, password)
                } else {
                    onRegisterClick(username, password)
                }
            },
            modifier = Modifier
                .fillMaxWidth()
                .height(50.dp),
            // Deshabilitamos el botón mientras está cargando
            enabled = currentAuthState !is UiState.Loading
        ) {
            /**
             * Contenido del botón: texto o indicador de carga
             */
            if (currentAuthState is UiState.Loading) {
                // Mostramos un spinner mientras se procesa la petición
                CircularProgressIndicator(
                    modifier = Modifier.size(24.dp),
                    color = MaterialTheme.colorScheme.onPrimary
                )
            } else {
                Text(if (isLoginMode) "Entrar" else "Crear cuenta")
            }
        }

        /**
         * Botón secundario para cambiar entre modo Login y Registro
         * TextButton es un botón sin fondo (solo texto)
         */
        TextButton(
            onClick = { isLoginMode = !isLoginMode }, // Invierte el modo
            modifier = Modifier.padding(top = 8.dp)
        ) {
            Text(
                if (isLoginMode) "¿No tenéis cuenta? Registraos"
                else "¿Ya tenéis cuenta? Iniciad sesión"
            )
        }

        /**
         * Mensaje de error si la autenticación falla
         * Solo se muestra si el estado es Error
         */
        if (currentAuthState is UiState.Error) {
            Text(
                text = (currentAuthState as UiState.Error).message,
                color = MaterialTheme.colorScheme.error,
                style = MaterialTheme.typography.bodyMedium,
                modifier = Modifier.padding(top = 16.dp)
            )
        }
    }
}