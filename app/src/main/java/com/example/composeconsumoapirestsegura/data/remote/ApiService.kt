package com.example.composeconsumoapirestsegura.data.remote

import com.example.composeconsumoapirestsegura.data.model.*
import retrofit2.http.*

/**
 * Interfaz que define todos los endpoints (puntos de acceso) de nuestra API REST
 *
 * Retrofit lee esta interfaz y genera automáticamente todo el código necesario
 * para hacer las peticiones HTTP. Es como darle un "plano" de nuestra API.
 *
 * Todas las funciones son suspend porque las llamadas de red son asíncronas
 * y deben ejecutarse dentro de una corrutina para no bloquear la UI.
 */
interface ApiService {

    /**
     * ========================================
     * ENDPOINTS DE AUTENTICACIÓN
     * ========================================
     * Estos endpoints NO requieren token porque son públicos
     */

    /**
     * Registra un nuevo usuario en el sistema
     *
     * Endpoint: POST /api/auth/register
     * Body: { "username": "...", "password": "..." }
     *
     * @param request Objeto con username y password
     * @return AuthResponse con el token JWT para que el usuario acceda directamente
     */
    @POST("api/auth/register")
    suspend fun register(@Body request: AuthRequest): AuthResponse

    /**
     * Autentica un usuario existente (renovar token)
     *
     * Endpoint: POST /api/auth/login
     * Body: { "username": "...", "password": "..." }
     *
     * @param request Objeto con username y password
     * @return AuthResponse con un nuevo token JWT
     */
    @POST("api/auth/login")
    suspend fun login(@Body request: AuthRequest): AuthResponse

    /**
     * ========================================
     * ENDPOINTS DE EMPLEADOS (CRUD)
     * ========================================
     * Todos estos endpoints requieren token JWT válido
     * El interceptor AuthInterceptor lo añade automáticamente
     */

    /**
     * Obtiene la lista completa de empleados
     *
     * Endpoint: GET /api-rest/empleados
     *
     * @return Lista de todos los empleados registrados en el sistema
     */
    @GET("api-rest/empleados")
    suspend fun getEmpleados(): List<Empleado>

    /**
     * Obtiene un empleado específico por su ID
     *
     * Endpoint: GET /api-rest/empleados/{id}
     *
     * @param id Identificador único del empleado
     * @return Empleado con ese ID
     */
    @GET("api-rest/empleados/{id}")
    suspend fun getEmpleadoById(@Path("id") id: Int): Empleado

    /**
     * Crea un nuevo empleado en la base de datos
     *
     * Endpoint: POST /api-rest/empleados
     * Body: JSON con los datos del empleado (nombre, puesto, departamento)
     *
     * @param empleado Objeto Empleado con los datos (el id será null porque lo asigna el servidor)
     * @return El empleado creado con su ID ya asignado por la base de datos
     */
    @POST("api-rest/empleados")
    suspend fun createEmpleado(@Body empleado: Empleado): Empleado

    /**
     * Actualiza los datos de un empleado existente
     *
     * Endpoint: PUT /api-rest/empleados/{id}
     * Body: JSON con los datos actualizados del empleado
     *
     * @param id Identificador del empleado a actualizar
     * @param empleado Objeto con los nuevos datos
     * @return El empleado actualizado
     */
    @PUT("api-rest/empleados/{id}")
    suspend fun updateEmpleado(
        @Path("id") id: Int,
        @Body empleado: Empleado
    ): Empleado

    /**
     * Elimina un empleado de la base de datos
     *
     * Endpoint: DELETE /api-rest/empleados/{id}
     *
     * @param id Identificador del empleado a eliminar
     */
    @DELETE("api-rest/empleados/{id}")
    suspend fun deleteEmpleado(@Path("id") id: Int)

    /**
     * ========================================
     * ENDPOINTS DE DEPARTAMENTOS
     * ========================================
     */

    /**
     * Obtiene la lista completa de departamentos
     *
     * Endpoint: GET /api-rest/departamentos
     *
     * Esta lista es necesaria para mostrar un selector en el formulario
     * de crear/editar empleado, ya que cada empleado debe pertenecer a un departamento.
     *
     * @return Lista de todos los departamentos disponibles
     */
    @GET("api-rest/departamentos")
    suspend fun getDepartamentos(): List<Departamento>
}