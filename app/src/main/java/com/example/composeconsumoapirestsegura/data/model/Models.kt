package com.example.composeconsumoapirestsegura.data.model

import com.google.gson.annotations.SerializedName

/**
 * ========================================
 * MODELOS DE AUTENTICACIÓN
 * ========================================
 */

/**
 * Clase que representa la solicitud de autenticación (login o registro)
 * Se envía al servidor cuando un usuario quiere iniciar sesión o crear una cuenta
 */
data class AuthRequest(
    @SerializedName("username") val username: String,
    @SerializedName("password") val password: String
)

/**
 * Clase que representa la respuesta del servidor tras autenticarse
 * Contiene el token JWT que debemos guardar y enviar en futuras peticiones
 */
data class AuthResponse(
    @SerializedName("token") val token: String
)

/**
 * ========================================
 * MODELOS DE NEGOCIO
 * ========================================
 */

/**
 * Clase que representa un empleado en el sistema
 *
 * @property id Identificador único del empleado (null al crear uno nuevo)
 * @property nombre Nombre completo del empleado
 * @property puesto Cargo o posición del empleado (ej: "Desarrollador", "Gerente")
 * @property departamento Departamento al que pertenece el empleado
 */
data class Empleado(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("nombre") val nombre: String,
    @SerializedName("puesto") val puesto: String,
    @SerializedName("departamento") val departamento: Departamento
)

/**
 * Clase que representa un departamento de la empresa
 *
 * @property id Identificador único del departamento
 * @property nombre Nombre del departamento (ej: "Recursos Humanos", "IT")
 * @property ubicacion Localización física del departamento
 */
data class Departamento(
    @SerializedName("id") val id: Int? = null,
    @SerializedName("nombre") val nombre: String? = null,
    @SerializedName("ubicacion") val ubicacion: String? = null
)

/**
 * ========================================
 * GESTIÓN DE ESTADOS DE LA UI
 * ========================================
 */

/**
 * Clase sellada que representa los diferentes estados de una operación asíncrona
 * Es sealed para que el compilador sepa que estos son los únicos estados posibles
 * y nos obligue a manejar todos los casos en un when
 *
 * @param T El tipo de datos que contendrá en caso de éxito
 */
sealed class UiState<out T> {
    /**
     * Estado inicial, antes de realizar ninguna operación
     * Útil para resetear el estado después de mostrar un mensaje
     */
    object Idle : UiState<Nothing>()

    /**
     * Estado mientras se está cargando información del servidor
     * En la UI mostraremos un CircularProgressIndicator
     */
    object Loading : UiState<Nothing>()

    /**
     * Estado cuando la operación se completa exitosamente
     * Contiene los datos recibidos del servidor
     *
     * @property data Los datos obtenidos (puede ser un String, List<Empleado>, etc.)
     */
    data class Success<T>(val data: T) : UiState<T>()

    /**
     * Estado cuando ocurre un error durante la operación
     * Contiene un mensaje descriptivo para mostrar al usuario
     *
     * @property message Descripción del error ocurrido
     */
    data class Error(val message: String) : UiState<Nothing>()
}