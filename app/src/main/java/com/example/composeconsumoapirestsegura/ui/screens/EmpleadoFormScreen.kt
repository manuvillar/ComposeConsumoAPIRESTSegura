package com.example.composeconsumoapirestsegura.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowBack
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.ejemplo.apirestclient.data.model.Departamento
import com.ejemplo.apirestclient.data.model.Empleado
import com.ejemplo.apirestclient.data.model.UiState
import kotlinx.coroutines.flow.StateFlow
import perfetto.protos.UiState

/**
 * Pantalla de formulario para crear o editar un empleado
 *
 * Es reutilizable: si recibe un empleado, funciona en modo "edición"
 * Si no recibe nada (null), funciona en modo "creación"
 *
 * @param empleadoToEdit Empleado a editar (null si estamos creando uno nuevo)
 * @param departamentosState Estado de la lista de departamentos
 * @param operationState Estado de la operación de guardar
 * @param onLoadDepartamentos Callback para cargar los departamentos
 * @param onSave Callback que se ejecuta al guardar (crear o actualizar)
 * @param onNavigateBack Callback para volver a la pantalla anterior
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadoFormScreen(
    empleadoToEdit: Empleado? = null,
    departamentosState: StateFlow<UiState<List<Departamento>>>,
    operationState: StateFlow<UiState<Unit>>,
    onLoadDepartamentos: () -> Unit,
    onSave: (nombre: String, puesto: String, departamentoId: Int) -> Unit,
    onNavigateBack: () -> Unit
) {
    /**
     * Estados locales para los campos del formulario
     * Si estamos editando, inicializamos con los valores del empleado
     * Si estamos creando, inicializamos con valores vacíos
     */
    var nombre by remember { mutableStateOf(empleadoToEdit?.nombre ?: "") }
    var puesto by remember { mutableStateOf(empleadoToEdit?.puesto ?: "") }
    var departamentoSeleccionado by remember {
        mutableStateOf(empleadoToEdit?.departamento?.id ?: 0)
    }
    var expandedDropdown by remember { mutableStateOf(false) }

    /**
     * Observamos los estados
     */
    val currentDeptoState by departamentosState.collectAsState()
    val currentOpState by operationState.collectAsState()

    /**
     * Cargamos los departamentos al entrar en la pantalla
     */
    LaunchedEffect(Unit) {
        onLoadDepartamentos()
    }

    /**
     * Navegamos automáticamente de vuelta cuando la operación es exitosa
     */
    LaunchedEffect(currentOpState) {
        if (currentOpState is UiState.Success) {
            onNavigateBack()
        }
    }

    Scaffold(
        topBar = {
            TopAppBar(
                /**
                 * El título cambia según si estamos creando o editando
                 */
                title = {
                    Text(if (empleadoToEdit == null) "Nuevo empleado" else "Editar empleado")
                },
                navigationIcon = {
                    /**
                     * Botón de volver (flecha hacia atrás)
                     */
                    IconButton(onClick = onNavigateBack) {
                        Icon(Icons.Default.ArrowBack, contentDescription = "Volver")
                    }
                }
            )
        }
    ) { paddingValues ->
        /**
         * Column con scroll vertical por si el teclado ocupa espacio
         * verticalScroll permite hacer scroll si el contenido no cabe
         */
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(16.dp)
                .verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(16.dp)
        ) {
            /**
             * Campo de texto para el nombre
             */
            OutlinedTextField(
                value = nombre,
                onValueChange = { nombre = it },
                label = { Text("Nombre") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            /**
             * Campo de texto para el puesto
             */
            OutlinedTextField(
                value = puesto,
                onValueChange = { puesto = it },
                label = { Text("Puesto") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth()
            )

            /**
             * Selector desplegable de departamento
             * Solo se muestra si los departamentos se han cargado correctamente
             */
            when (val state = currentDeptoState) {
                is UiState.Success -> {
                    val departamentos = state.data

                    /**
                     * ExposedDropdownMenuBox es el selector desplegable de Material 3
                     */
                    ExposedDropdownMenuBox(
                        expanded = expandedDropdown,
                        onExpandedChange = { expandedDropdown = it }
                    ) {
                        /**
                         * Campo de texto que muestra el departamento seleccionado
                         * Es de solo lectura (readOnly = true), el usuario solo puede
                         * seleccionar del menú desplegable
                         */
                        OutlinedTextField(
                            value = departamentos.find { it.id == departamentoSeleccionado }?.nombre
                                ?: "Selecciona un departamento",
                            onValueChange = {},
                            readOnly = true,
                            label = { Text("Departamento") },
                            trailingIcon = {
                                ExposedDropdownMenuDefaults.TrailingIcon(expanded = expandedDropdown)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor() // Necesario para que funcione el menú desplegable
                        )

                        /**
                         * Menú desplegable con la lista de departamentos
                         */
                        ExposedDropdownMenu(
                            expanded = expandedDropdown,
                            onDismissRequest = { expandedDropdown = false }
                        ) {
                            departamentos.forEach { departamento ->
                                DropdownMenuItem(
                                    text = { Text(departamento.nombre ?: "Sin nombre") },
                                    onClick = {
                                        departamentoSeleccionado = departamento.id ?: 0
                                        expandedDropdown = false
                                    }
                                )
                            }
                        }
                    }
                }

                is UiState.Loading -> {
                    /**
                     * Mientras se cargan los departamentos, mostramos un indicador
                     */
                    CircularProgressIndicator()
                }

                is UiState.Error -> {
                    /**
                     * Si hay un error al cargar departamentos, lo mostramos
                     */
                    Text(
                        text = "Error al cargar departamentos: ${state.message}",
                        color = MaterialTheme.colorScheme.error
                    )
                }

                else -> {}
            }

            /**
             * Botón para guardar (crear o actualizar)
             */
            Button(
                onClick = {
                    /**
                     * Validamos que todos los campos estén completos antes de guardar
                     */
                    if (nombre.isNotBlank() && puesto.isNotBlank() && departamentoSeleccionado != 0) {
                        onSave(nombre, puesto, departamentoSeleccionado)
                    }
                },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp),
                enabled = currentOpState !is UiState.Loading
            ) {
                if (currentOpState is UiState.Loading) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(24.dp),
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    /**
                     * El texto del botón cambia según el modo
                     */
                    Text(if (empleadoToEdit == null) "Crear" else "Guardar cambios")
                }
            }

            /**
             * Mensaje de error si la operación de guardar falla
             */
            if (currentOpState is UiState.Error) {
                Text(
                    text = (currentOpState as UiState.Error).message,
                    color = MaterialTheme.colorScheme.error,
                    style = MaterialTheme.typography.bodyMedium
                )
            }
        }
    }
}