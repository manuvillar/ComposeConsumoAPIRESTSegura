package com.example.composeconsumoapirestsegura.data.repository

import com.example.composeconsumoapirestsegura.data.model.*
import com.example.composeconsumoapirestsegura.data.remote.RetrofitClient

/**
 * Repositorio que actúa como fuente única de verdad para los datos de la aplicación
 *
 * El patrón Repository separa la lógica de acceso a datos de la lógica de negocio.
 * Los ViewModels no llaman directamente a la API, sino a este repositorio.
 *
 * Ventajas:
 * - Si en el futuro queremos añadir caché local, solo cambiamos el repositorio
 * - Facilita las pruebas unitarias (podemos crear un repositorio falso)
 * - Centraliza el manejo de errores
 */
class ApiRepository {

    /**
     * Instancia del servicio API de Retrofit
     */
    private val apiService = RetrofitClient.apiService

    /**
     * ========================================
     * OPERACIONES DE AUTENTICACIÓN
     * ========================================
     */

    /**
     * Registra un nuevo usuario en el sistema
     *
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return Result<String> con el token si es exitoso, o el error si falla
     */
    suspend fun register(username: String, password: String): Result<String> {
        return try {
            // Llamamos a la API y esperamos la respuesta
            val response = apiService.register(AuthRequest(username, password))
            // Si llegamos aquí, la petición fue exitosa
            Result.success(response.token)
        } catch (e: Exception) {
            // Si hay cualquier error (red, servidor, etc.), lo capturamos
            Result.failure(e)
        }
    }

    /**
     * Autentica un usuario existente y obtiene un nuevo token
     *
     * @param username Nombre de usuario
     * @param password Contraseña
     * @return Result<String> con el token si es exitoso, o el error si falla
     */
    suspend fun login(username: String, password: String): Result<String> {
        return try {
            val response = apiService.login(AuthRequest(username, password))
            Result.success(response.token)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * ========================================
     * OPERACIONES CRUD DE EMPLEADOS
     * ========================================
     */

    /**
     * Obtiene la lista completa de empleados desde el servidor
     *
     * @return Result con la lista de empleados si es exitoso, o el error si falla
     */
    suspend fun getEmpleados(): Result<List<Empleado>> {
        return try {
            val empleados = apiService.getEmpleados()
            Result.success(empleados)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Crea un nuevo empleado en la base de datos
     *
     * @param empleado Objeto Empleado con los datos (sin ID)
     * @return Result con el empleado creado (ahora con ID asignado), o el error
     */
    suspend fun createEmpleado(empleado: Empleado): Result<Empleado> {
        return try {
            val nuevoEmpleado = apiService.createEmpleado(empleado)
            Result.success(nuevoEmpleado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Actualiza los datos de un empleado existente
     *
     * @param id Identificador del empleado a actualizar
     * @param empleado Objeto con los nuevos datos
     * @return Result con el empleado actualizado, o el error
     */
    suspend fun updateEmpleado(id: Int, empleado: Empleado): Result<Empleado> {
        return try {
            val empleadoActualizado = apiService.updateEmpleado(id, empleado)
            Result.success(empleadoActualizado)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * Elimina un empleado de la base de datos
     *
     * @param id Identificador del empleado a eliminar
     * @return Result<Unit> (Unit es como "void" en Java, no devuelve nada útil)
     */
    suspend fun deleteEmpleado(id: Int): Result<Unit> {
        return try {
            apiService.deleteEmpleado(id)
            // Si llegamos aquí sin excepciones, la eliminación fue exitosa
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    /**
     * ========================================
     * OPERACIONES DE DEPARTAMENTOS
     * ========================================
     */

    /**
     * Obtiene la lista completa de departamentos
     *
     * Necesaria para mostrar el selector en el formulario de empleados
     *
     * @return Result con la lista de departamentos, o el error
     */
    suspend fun getDepartamentos(): Result<List<Departamento>> {
        return try {
            val departamentos = apiService.getDepartamentos()
            Result.success(departamentos)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
}