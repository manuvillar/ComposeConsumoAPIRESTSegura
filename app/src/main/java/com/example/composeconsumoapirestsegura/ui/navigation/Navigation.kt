package com.example.composeconsumoapirestsegura.ui.navigation

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.rememberNavController
import androidx.navigation.navArgument
import com.example.composeconsumoapirestsegura.data.model.UiState
import com.example.composeconsumoapirestsegura.ui.screens.AuthScreen
import com.example.composeconsumoapirestsegura.ui.screens.EmpleadoFormScreen
import com.example.composeconsumoapirestsegura.ui.screens.EmpleadosScreen
import com.example.composeconsumoapirestsegura.ui.viewmodel.AuthViewModel
import com.example.composeconsumoapirestsegura.ui.viewmodel.EmpleadoViewModel

/**
 * Clase sellada que define todas las rutas de navegación de la aplicación
 *
 * Una clase sellada es perfecta para esto porque el compilador nos obliga
 * a manejar todos los casos posibles cuando usemos un when.
 *
 * Cada ruta es como una "dirección" de pantalla en nuestra app.
 */
sealed class Screen(val route: String) {
    /**
     * Pantalla de autenticación (login/registro)
     * Es la pantalla inicial si el usuario no está autenticado
     */
    object Auth : Screen("auth")

    /**
     * Pantalla principal con la lista de empleados
     * Es la pantalla inicial si el usuario ya está autenticado
     */
    object Empleados : Screen("empleados")

    /**
     * Pantalla de formulario de empleado (crear o editar)
     *
     * La ruta incluye un parámetro {empleadoId} que puede ser:
     * - "new" si estamos creando un empleado nuevo
     * - Un número (ID del empleado) si estamos editando
     */
    object EmpleadoForm : Screen("empleado_form/{empleadoId}") {
        /**
         * Función auxiliar para crear la ruta con el parámetro correcto
         *
         * @param empleadoId ID del empleado a editar (null para crear uno nuevo)
         * @return String con la ruta completa (ej: "empleado_form/5" o "empleado_form/new")
         */
        fun createRoute(empleadoId: Int? = null) =
            if (empleadoId == null) "empleado_form/new"
            else "empleado_form/$empleadoId"
    }
}

/**
 * Composable principal que configura el grafo de navegación de la aplicación
 *
 * El grafo de navegación es como un "mapa" que define:
 * - Qué pantallas existen
 * - Cómo navegar entre ellas
 * - Qué datos se pasan entre pantallas
 *
 * @param authViewModel ViewModel de autenticación
 * @param empleadoViewModel ViewModel de empleados
 * @param navController Controlador de navegación (se crea automáticamente si no se pasa)
 */
@Composable
fun AppNavigation(
    authViewModel: AuthViewModel,
    empleadoViewModel: EmpleadoViewModel,
    navController: NavHostController = rememberNavController()
) {
    /**
     * Observamos si el usuario está autenticado
     * Esto determina qué pantalla se muestra al iniciar
     */
    val isAuthenticated by authViewModel.isAuthenticated.collectAsState()

    /**
     * NavHost es el contenedor principal de navegación
     * Define la pantalla inicial y todas las rutas disponibles
     */
    NavHost(
        navController = navController,
        // Pantalla inicial según el estado de autenticación
        startDestination = if (isAuthenticated) Screen.Empleados.route else Screen.Auth.route
    ) {
        /**
         * ========================================
         * RUTA: PANTALLA DE AUTENTICACIÓN
         * ========================================
         */
        composable(Screen.Auth.route) {
            AuthScreen(
                authState = authViewModel.authState,
                onLoginClick = { username, password ->
                    // El usuario pulsa "Entrar"
                    authViewModel.login(username, password)
                },
                onRegisterClick = { username, password ->
                    // El usuario pulsa "Crear cuenta"
                    authViewModel.register(username, password)
                },
                onAuthSuccess = {
                    /**
                     * Cuando el login/registro es exitoso, navegamos a la lista de empleados
                     *
                     * popUpTo elimina todas las pantallas anteriores de la pila de navegación
                     * Así evitamos que el usuario pueda volver a la pantalla de login con el botón "atrás"
                     */
                    navController.navigate(Screen.Empleados.route) {
                        popUpTo(Screen.Auth.route) { inclusive = true }
                    }
                    // Reseteamos el estado de autenticación para futuras operaciones
                    authViewModel.resetAuthState()
                }
            )
        }

        /**
         * ========================================
         * RUTA: PANTALLA DE LISTA DE EMPLEADOS
         * ========================================
         */
        composable(Screen.Empleados.route) {
            EmpleadosScreen(
                empleadosState = empleadoViewModel.empleadosState,
                onLoadEmpleados = {
                    // Cargamos la lista cuando el usuario entra o refresca
                    empleadoViewModel.loadEmpleados()
                },
                onAddEmpleado = {
                    /**
                     * El usuario pulsa el botón flotante de añadir
                     * Navegamos al formulario en modo "crear"
                     */
                    navController.navigate(Screen.EmpleadoForm.createRoute())
                },
                onEditEmpleado = { empleado ->
                    /**
                     * El usuario pulsa el botón de editar en una tarjeta
                     * Navegamos al formulario en modo "editar" con el ID del empleado
                     */
                    navController.navigate(Screen.EmpleadoForm.createRoute(empleado.id))
                },
                onDeleteEmpleado = { id ->
                    // El usuario confirma eliminar un empleado
                    empleadoViewModel.deleteEmpleado(id)
                },
                onLogout = {
                    /**
                     * El usuario cierra sesión
                     * Limpiamos el token y navegamos a la pantalla de login
                     */
                    authViewModel.logout()
                    navController.navigate(Screen.Auth.route) {
                        popUpTo(Screen.Empleados.route) { inclusive = true }
                    }
                }
            )
        }

        /**
         * ========================================
         * RUTA: PANTALLA DE FORMULARIO DE EMPLEADO
         * ========================================
         */
        composable(
            route = Screen.EmpleadoForm.route,
            arguments = listOf(
                /**
                 * Definimos que esta ruta acepta un argumento llamado "empleadoId"
                 * - Tipo: String (puede ser "new" o un número)
                 * - Puede ser null (nullable = true)
                 */
                navArgument("empleadoId") {
                    type = NavType.StringType
                    nullable = true
                }
            )
        ) { backStackEntry ->
            /**
             * Extraemos el parámetro de la URL
             */
            val empleadoIdParam = backStackEntry.arguments?.getString("empleadoId")

            /**
             * Convertimos el parámetro:
             * - Si es "new" → empleadoId = null (crear nuevo)
             * - Si es un número → empleadoId = ese número (editar)
             */
            val empleadoId = if (empleadoIdParam != "new") empleadoIdParam?.toIntOrNull() else null

            /**
             * Buscamos el empleado en la lista actual (solo si estamos editando)
             * Esto nos permite pasar los datos del empleado al formulario
             */
            val empleadosState by empleadoViewModel.empleadosState.collectAsState()
            val empleadoToEdit = if (empleadoId != null && empleadosState is UiState.Success) {
                (empleadosState as UiState.Success).data.find { it.id == empleadoId }
            } else null

            EmpleadoFormScreen(
                empleadoToEdit = empleadoToEdit,
                departamentosState = empleadoViewModel.departamentosState,
                operationState = empleadoViewModel.operationState,
                onLoadDepartamentos = {
                    // Cargamos los departamentos para el selector
                    empleadoViewModel.loadDepartamentos()
                },
                onSave = { nombre, puesto, departamentoId ->
                    /**
                     * Guardamos según el modo:
                     * - Si empleadoId es null → crear nuevo
                     * - Si empleadoId tiene valor → actualizar existente
                     */
                    if (empleadoId == null) {
                        empleadoViewModel.createEmpleado(nombre, puesto, departamentoId)
                    } else {
                        empleadoViewModel.updateEmpleado(empleadoId, nombre, puesto, departamentoId)
                    }
                },
                onNavigateBack = {
                    /**
                     * Volvemos a la pantalla anterior (lista de empleados)
                     * Reseteamos el estado de operación para limpiar mensajes
                     */
                    empleadoViewModel.resetOperationState()
                    navController.popBackStack()
                }
            )
        }
    }
}