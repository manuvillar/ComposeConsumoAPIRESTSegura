package com.example.composeconsumoapirestsegura.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composeconsumoapirestsegura.data.local.TokenManager
import com.example.composeconsumoapirestsegura.data.model.UiState
import com.example.composeconsumoapirestsegura.data.remote.RetrofitClient
import com.example.composeconsumoapirestsegura.data.repository.ApiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel que gestiona toda la lógica relacionada con la autenticación
 *
 * Un ViewModel es una clase que sobrevive a los cambios de configuración
 * (como rotar la pantalla). Mantiene el estado de la UI y ejecuta la lógica de negocio.
 *
 * En arquitectura MVVM:
 * - View (Composable) → Muestra la UI y reacciona a cambios de estado
 * - ViewModel (esta clase) → Gestiona el estado y ejecuta operaciones
 * - Model (Repository) → Accede a los datos
 *
 * @property repository Repositorio para acceder a la API
 * @property tokenManager Gestor para guardar/recuperar el token localmente
 */
class AuthViewModel(
    private val repository: ApiRepository,
    private val tokenManager: TokenManager
) : ViewModel() {

    /**
     * Estado de la operación de autenticación (login o registro)
     *
     * MutableStateFlow es como una "caja" que contiene un valor y notifica
     * automáticamente a todos los observadores cuando ese valor cambia.
     *
     * Es private para que solo el ViewModel pueda modificarlo.
     */
    private val _authState = MutableStateFlow<UiState<String>>(UiState.Idle)

    /**
     * Versión de solo lectura del estado de autenticación
     *
     * La UI observa este StateFlow y se redibuja automáticamente cuando cambia.
     * Es public para que las pantallas puedan leerlo.
     */
    val authState: StateFlow<UiState<String>> = _authState.asStateFlow()

    /**
     * Indica si el usuario está actualmente autenticado
     *
     * Se actualiza automáticamente observando si existe un token guardado.
     */
    private val _isAuthenticated = MutableStateFlow(false)
    val isAuthenticated: StateFlow<Boolean> = _isAuthenticated.asStateFlow()

    /**
     * Bloque init: se ejecuta cuando se crea el ViewModel
     *
     * Verificamos si ya existe un token guardado (de una sesión anterior)
     */
    init {
        checkAuthStatus()
    }

    /**
     * Verifica si existe un token guardado localmente y actualiza el estado
     *
     * Esta función observa el Flow del TokenManager. Cada vez que el token cambie
     * (login, registro o logout), esta función se enterará automáticamente.
     */
    private fun checkAuthStatus() {
        viewModelScope.launch {
            // collect es como un bucle infinito que espera nuevos valores del Flow
            tokenManager.token.collect { token ->
                // Actualizamos el estado de autenticación
                _isAuthenticated.value = !token.isNullOrEmpty()

                // Si hay token, lo configuramos en Retrofit para que se use en las peticiones
                if (token != null) {
                    RetrofitClient.updateToken(token)
                }
            }
        }
    }

    /**
     * Registra un nuevo usuario en el sistema
     *
     * @param username Nombre de usuario elegido
     * @param password Contraseña
     */
    fun register(username: String, password: String) {
        // Validación básica antes de llamar a la API
        if (username.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("El usuario y la contraseña no pueden estar vacíos")
            return
        }

        // Lanzamos una corrutina en el scope del ViewModel
        // viewModelScope se cancela automáticamente cuando el ViewModel se destruye
        viewModelScope.launch {
            // Cambiamos el estado a Loading para mostrar un indicador de carga
            _authState.value = UiState.Loading

            // Llamamos al repositorio (operación asíncrona)
            val result = repository.register(username, password)

            // Manejamos el resultado
            result.onSuccess { token ->
                // Guardamos el token localmente para futuras sesiones
                tokenManager.saveToken(token)

                // Actualizamos el token en Retrofit
                RetrofitClient.updateToken(token)

                // Actualizamos el estado a Success
                _authState.value = UiState.Success(token)
                _isAuthenticated.value = true

            }.onFailure { error ->
                // Si hubo un error, actualizamos el estado con el mensaje
                _authState.value = UiState.Error(
                    error.message ?: "Error al registrar usuario"
                )
            }
        }
    }

    /**
     * Autentica un usuario existente (login)
     *
     * @param username Nombre de usuario
     * @param password Contraseña
     */
    fun login(username: String, password: String) {
        if (username.isBlank() || password.isBlank()) {
            _authState.value = UiState.Error("El usuario y la contraseña no pueden estar vacíos")
            return
        }

        viewModelScope.launch {
            _authState.value = UiState.Loading

            val result = repository.login(username, password)

            result.onSuccess { token ->
                tokenManager.saveToken(token)
                RetrofitClient.updateToken(token)
                _authState.value = UiState.Success(token)
                _isAuthenticated.value = true

            }.onFailure { error ->
                _authState.value = UiState.Error(
                    error.message ?: "Error al iniciar sesión"
                )
            }
        }
    }

    /**
     * Cierra la sesión del usuario
     *
     * Elimina el token guardado y resetea todos los estados
     */
    fun logout() {
        viewModelScope.launch {
            // Eliminamos el token guardado
            tokenManager.clearToken()

            // Eliminamos el token de Retrofit
            RetrofitClient.updateToken(null)

            // Actualizamos los estados
            _isAuthenticated.value = false
            _authState.value = UiState.Idle
        }
    }

    /**
     * Resetea el estado de autenticación a Idle
     *
     * Útil después de navegar a otra pantalla para que no se muestren
     * mensajes de error o éxito de operaciones anteriores
     */
    fun resetAuthState() {
        _authState.value = UiState.Idle
    }
}