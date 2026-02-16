package com.example.composeconsumoapirestsegura.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.composeconsumoapirestsegura.data.model.Empleado
import com.example.composeconsumoapirestsegura.data.model.UiState
import kotlinx.coroutines.flow.StateFlow

/**
 * Pantalla principal que muestra la lista de empleados
 *
 * Incluye:
 * - TopAppBar con botón de refrescar y cerrar sesión
 * - Lista de empleados con tarjetas (cards)
 * - Botón flotante para añadir nuevo empleado
 * - Indicador de carga mientras se obtienen los datos
 * - Mensajes de error si algo falla
 *
 * @param empleadosState Estado de la lista de empleados
 * @param onLoadEmpleados Callback para recargar la lista
 * @param onAddEmpleado Callback para navegar a la pantalla de crear empleado
 * @param onEditEmpleado Callback para navegar a la pantalla de editar empleado
 * @param onDeleteEmpleado Callback para eliminar un empleado
 * @param onLogout Callback para cerrar sesión
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EmpleadosScreen(
    empleadosState: StateFlow<UiState<List<Empleado>>>,
    onLoadEmpleados: () -> Unit,
    onAddEmpleado: () -> Unit,
    onEditEmpleado: (Empleado) -> Unit,
    onDeleteEmpleado: (Int) -> Unit,
    onLogout: () -> Unit
) {
    /**
     * Observamos el estado de los empleados
     */
    val currentState by empleadosState.collectAsState()

    /**
     * LaunchedEffect con Unit se ejecuta solo una vez cuando se crea la pantalla
     * Lo usamos para cargar los empleados al entrar
     */
    LaunchedEffect(Unit) {
        onLoadEmpleados()
    }

    /**
     * Scaffold proporciona la estructura básica de una pantalla Material Design
     * Incluye topBar, floatingActionButton, etc.
     */
    Scaffold(
        topBar = {
            /**
             * Barra superior de la aplicación
             */
            TopAppBar(
                title = { Text("Empleados") },
                actions = {
                    /**
                     * Botón para recargar la lista manualmente
                     */
                    IconButton(onClick = onLoadEmpleados) {
                        Icon(Icons.Default.Refresh, contentDescription = "Recargar")
                    }

                    /**
                     * Botón para cerrar sesión
                     */
                    IconButton(onClick = onLogout) {
                        Icon(Icons.Default.ExitToApp, contentDescription = "Cerrar sesión")
                    }
                }
            )
        },
        floatingActionButton = {
            /**
             * Botón flotante circular para añadir nuevo empleado
             * Aparece en la esquina inferior derecha
             */
            FloatingActionButton(onClick = onAddEmpleado) {
                Icon(Icons.Default.Add, contentDescription = "Añadir empleado")
            }
        }
    ) { paddingValues ->
        /**
         * Box permite apilar elementos unos sobre otros
         * Lo usamos para centrar los mensajes de estado
         */
        Box(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues) // Respeta el padding del Scaffold
        ) {
            /**
             * when es como un switch que comprueba el tipo del estado
             * Renderizamos contenido diferente según el estado actual
             */
            when (val state = currentState) {
                is UiState.Idle -> {
                    /**
                     * Estado inicial: todavía no se ha intentado cargar nada
                     */
                    Text(
                        text = "Pulsa el botón de refrescar para cargar los empleados",
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is UiState.Loading -> {
                    /**
                     * Estado de carga: mostramos un spinner centrado
                     */
                    CircularProgressIndicator(
                        modifier = Modifier.align(Alignment.Center)
                    )
                }

                is UiState.Success -> {
                    /**
                     * Estado de éxito: tenemos la lista de empleados
                     */
                    val empleados = state.data

                    if (empleados.isEmpty()) {
                        /**
                         * Si la lista está vacía, mostramos un mensaje
                         */
                        Text(
                            text = "No hay empleados registrados",
                            modifier = Modifier
                                .align(Alignment.Center)
                                .padding(16.dp)
                        )
                    } else {
                        /**
                         * LazyColumn es como un RecyclerView optimizado para Compose
                         * Solo renderiza los elementos visibles en pantalla
                         */
                        LazyColumn(
                            modifier = Modifier.fillMaxSize(),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(8.dp) // Espacio entre items
                        ) {
                            /**
                             * items genera un composable por cada empleado en la lista
                             * key es importante para que Compose identifique cada item de forma única
                             */
                            items(empleados, key = { it.id ?: 0 }) { empleado ->
                                EmpleadoCard(
                                    empleado = empleado,
                                    onEdit = { onEditEmpleado(empleado) },
                                    onDelete = { empleado.id?.let { onDeleteEmpleado(it) } }
                                )
                            }
                        }
                    }
                }

                is UiState.Error -> {
                    /**
                     * Estado de error: mostramos el mensaje y un botón para reintentar
                     */
                    Column(
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(16.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = state.message,
                            color = MaterialTheme.colorScheme.error,
                            modifier = Modifier.padding(bottom = 16.dp)
                        )
                        Button(onClick = onLoadEmpleados) {
                            Text("Reintentar")
                        }
                    }
                }
            }
        }
    }
}

/**
 * Componente que representa una tarjeta individual de empleado
 *
 * Muestra:
 * - Nombre del empleado
 * - Puesto
 * - Departamento
 * - Botones de editar y eliminar
 *
 * @param empleado Datos del empleado a mostrar
 * @param onEdit Callback cuando se pulsa el botón de editar
 * @param onDelete Callback cuando se confirma la eliminación
 */
@Composable
fun EmpleadoCard(
    empleado: Empleado,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    /**
     * Estado local para controlar la visibilidad del diálogo de confirmación
     */
    var showDeleteDialog by remember { mutableStateOf(false) }

    /**
     * Card es un contenedor con elevación (sombra) siguiendo Material Design
     */
    Card(
        modifier = Modifier.fillMaxWidth(),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        /**
         * Row organiza los elementos horizontalmente
         */
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(16.dp),
            horizontalArrangement = Arrangement.SpaceBetween, // Espacio entre elementos
            verticalAlignment = Alignment.CenterVertically
        ) {
            /**
             * Información del empleado (ocupa el espacio disponible)
             */
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = empleado.nombre,
                    style = MaterialTheme.typography.titleMedium
                )
                Text(
                    text = empleado.puesto,
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "Departamento: ${empleado.departamento.nombre ?: "Sin departamento"}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            /**
             * Botones de acción (editar y eliminar)
             */
            Row {
                IconButton(onClick = onEdit) {
                    Icon(
                        Icons.Default.Edit,
                        contentDescription = "Editar",
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
                IconButton(onClick = { showDeleteDialog = true }) {
                    Icon(
                        Icons.Default.Delete,
                        contentDescription = "Eliminar",
                        tint = MaterialTheme.colorScheme.error
                    )
                }
            }
        }
    }

    /**
     * Diálogo de confirmación para eliminar
     * Solo se muestra si showDeleteDialog es true
     */
    if (showDeleteDialog) {
        AlertDialog(
            onDismissRequest = { showDeleteDialog = false },
            title = { Text("Confirmar eliminación") },
            text = { Text("¿Estáis seguros de que queréis eliminar a ${empleado.nombre}?") },
            confirmButton = {
                TextButton(
                    onClick = {
                        onDelete()
                        showDeleteDialog = false
                    }
                ) {
                    Text("Eliminar")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteDialog = false }) {
                    Text("Cancelar")
                }
            }
        )
    }
}