package com.example.composeconsumoapirestsegura.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.composeconsumoapirestsegura.data.model.Departamento
import com.example.composeconsumoapirestsegura.data.model.Empleado
import com.example.composeconsumoapirestsegura.data.model.UiState
import com.example.composeconsumoapirestsegura.data.repository.ApiRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch

/**
 * ViewModel para gestionar todas las operaciones CRUD de empleados
 *
 * Este ViewModel mantiene tres estados principales:
 * 1. Estado de la lista de empleados (para mostrar en la pantalla principal)
 * 2. Estado de las operaciones individuales (crear, actualizar, eliminar)
 * 3. Estado de la lista de departamentos (para los selectores del formulario)
 *
 * @property repository Repositorio para acceder a la API
 */
class EmpleadoViewModel(
    private val repository: ApiRepository
) : ViewModel() {

    /**
     * Estado de la lista de empleados
     * Puede estar en Idle, Loading, Success<List<Empleado>> o Error
     */
    private val _empleadosState = MutableStateFlow<UiState<List<Empleado>>>(UiState.Idle)
    val empleadosState: StateFlow<UiState<List<Empleado>>> = _empleadosState.asStateFlow()

    /**
     * Estado de las operaciones individuales (crear, actualizar, eliminar)
     * Success<Unit> significa que la operación se completó pero no devuelve datos específicos
     */
    private val _operationState = MutableStateFlow<UiState<Unit>>(UiState.Idle)
    val operationState: StateFlow<UiState<Unit>> = _operationState.asStateFlow()

    /**
     * Estado de la lista de departamentos
     * Se carga cuando el usuario abre el formulario de crear/editar empleado
     */
    private val _departamentosState = MutableStateFlow<UiState<List<Departamento>>>(UiState.Idle)
    val departamentosState: StateFlow<UiState<List<Departamento>>> = _departamentosState.asStateFlow()

    /**
     * ========================================
     * OPERACIONES DE LECTURA
     * ========================================
     */

    /**
     * Carga la lista completa de empleados desde el servidor
     *
     * Esta función se llama cuando:
     * - El usuario entra en la pantalla de empleados
     * - El usuario pulsa el botón de refrescar
     * - Se completa una operación de crear/actualizar/eliminar
     */
    fun loadEmpleados() {
        viewModelScope.launch {
            // Cambiamos el estado a Loading para mostrar el indicador de carga
            _empleadosState.value = UiState.Loading

            // Llamamos al repositorio para obtener los empleados
            val result = repository.getEmpleados()

            // Actualizamos el estado según el resultado
            result.onSuccess { empleados ->
                _empleadosState.value = UiState.Success(empleados)
            }.onFailure { error ->
                _empleadosState.value = UiState.Error(
                    error.message ?: "Error al cargar empleados"
                )
            }
        }
    }

    /**
     * Carga la lista de departamentos
     *
     * Se ejecuta cuando el usuario abre el formulario de empleado,
     * ya que necesita seleccionar un departamento
     */
    fun loadDepartamentos() {
        viewModelScope.launch {
            _departamentosState.value = UiState.Loading

            val result = repository.getDepartamentos()

            result.onSuccess { departamentos ->
                _departamentosState.value = UiState.Success(departamentos)
            }.onFailure { error ->
                _departamentosState.value = UiState.Error(
                    error.message ?: "Error al cargar departamentos"
                )
            }
        }
    }

    /**
     * ========================================
     * OPERACIONES DE ESCRITURA (CREATE, UPDATE, DELETE)
     * ========================================
     */

    /**
     * Crea un nuevo empleado en la base de datos
     *
     * @param nombre Nombre del empleado
     * @param puesto Puesto o cargo del empleado
     * @param departamentoId ID del departamento al que pertenece
     */
    fun createEmpleado(nombre: String, puesto: String, departamentoId: Int) {
        // Validación de los datos antes de enviar al servidor
        if (nombre.isBlank() || puesto.isBlank()) {
            _operationState.value = UiState.Error("El nombre y puesto son obligatorios")
            return
        }

        viewModelScope.launch {
            _operationState.value = UiState.Loading

            // Creamos el objeto Empleado
            // El ID es null porque el servidor lo asignará automáticamente
            val nuevoEmpleado = Empleado(
                nombre = nombre,
                puesto = puesto,
                departamento = Departamento(id = departamentoId)
            )

            // Enviamos al servidor
            val result = repository.createEmpleado(nuevoEmpleado)

            result.onSuccess {
                // Operación exitosa
                _operationState.value = UiState.Success(Unit)

                // Recargamos la lista de empleados para mostrar el nuevo empleado
                loadEmpleados()

            }.onFailure { error ->
                _operationState.value = UiState.Error(
                    error.message ?: "Error al crear empleado"
                )
            }
        }
    }

    /**
     * Actualiza los datos de un empleado existente
     *
     * @param id ID del empleado a actualizar
     * @param nombre Nuevo nombre
     * @param puesto Nuevo puesto
     * @param departamentoId Nuevo departamento
     */
    fun updateEmpleado(id: Int, nombre: String, puesto: String, departamentoId: Int) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading

            // Creamos el objeto con los datos actualizados
            val empleadoActualizado = Empleado(
                id = id,
                nombre = nombre,
                puesto = puesto,
                departamento = Departamento(id = departamentoId)
            )

            // Enviamos la actualización al servidor
            val result = repository.updateEmpleado(id, empleadoActualizado)

            result.onSuccess {
                _operationState.value = UiState.Success(Unit)

                // Recargamos la lista para mostrar los cambios
                loadEmpleados()

            }.onFailure { error ->
                _operationState.value = UiState.Error(
                    error.message ?: "Error al actualizar empleado"
                )
            }
        }
    }

    /**
     * Elimina un empleado de la base de datos
     *
     * @param id ID del empleado a eliminar
     */
    fun deleteEmpleado(id: Int) {
        viewModelScope.launch {
            _operationState.value = UiState.Loading

            val result = repository.deleteEmpleado(id)

            result.onSuccess {
                _operationState.value = UiState.Success(Unit)

                // Recargamos la lista para que desaparezca el empleado eliminado
                loadEmpleados()

            }.onFailure { error ->
                _operationState.value = UiState.Error(
                    error.message ?: "Error al eliminar empleado"
                )
            }
        }
    }

    /**
     * Resetea el estado de las operaciones a Idle
     *
     * Se llama después de navegar de vuelta desde el formulario
     * para limpiar mensajes de éxito o error anteriores
     */
    fun resetOperationState() {
        _operationState.value = UiState.Idle
    }
}