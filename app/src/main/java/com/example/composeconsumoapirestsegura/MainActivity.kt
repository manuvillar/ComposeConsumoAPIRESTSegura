package com.example.composeconsumoapirestsegura

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.ui.Modifier
import com.example.composeconsumoapirestsegura.data.local.TokenManager
import com.example.composeconsumoapirestsegura.data.repository.ApiRepository
import com.example.composeconsumoapirestsegura.ui.navigation.AppNavigation
import com.example.composeconsumoapirestsegura.ui.theme.ComposeConsumoAPIRESTSeguraTheme
import com.example.composeconsumoapirestsegura.ui.viewmodel.AuthViewModel
import com.example.composeconsumoapirestsegura.ui.viewmodel.EmpleadoViewModel

/**
 * Actividad principal de la aplicación
 *
 * En Jetpack Compose, toda la aplicación vive dentro de una única Activity.
 * Las "pantallas" no son Activities, sino funciones Composable que se renderizan
 * dentro de esta Activity según la navegación.
 *
 * Esta clase es el punto de entrada de la aplicación.
 */
class MainActivity : ComponentActivity() {

    /**
     * onCreate se ejecuta cuando se crea la Activity (al abrir la app)
     *
     * @param savedInstanceState Estado guardado de una sesión anterior (normalmente null)
     */
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)

        /**
         * ========================================
         * INICIALIZACIÓN DE DEPENDENCIAS
         * ========================================
         *
         * En una app más grande, esto se haría con inyección de dependencias
         * (Dagger Hilt, Koin, etc.), pero para este proyecto didáctico
         * lo hacemos manualmente aquí.
         */

        /**
         * TokenManager: necesita el contexto de la aplicación para acceder a DataStore
         * applicationContext es el contexto global de la app (no se destruye al rotar)
         */
        val tokenManager = TokenManager(applicationContext)

        /**
         * Repositorio: no necesita dependencias externas
         */
        val repository = ApiRepository()

        /**
         * ViewModels: normalmente se crearían con ViewModelFactory o inyección de dependencias
         *
         * NOTA PARA PRODUCCIÓN:
         * Esta no es la forma ideal de crear ViewModels porque se crearán nuevos
         * en cada rotación de pantalla. Lo correcto es usar:
         *
         * val authViewModel: AuthViewModel by viewModels {
         *     AuthViewModelFactory(repository, tokenManager)
         * }
         *
         * Pero para simplificar el ejemplo didáctico, lo hacemos así.
         */
        val authViewModel = AuthViewModel(repository, tokenManager)
        val empleadoViewModel = EmpleadoViewModel(repository)

        /**
         * ========================================
         * CONFIGURACIÓN DE LA UI CON COMPOSE
         * ========================================
         *
         * setContent es el equivalente en Compose a setContentView(R.layout.activity_main)
         * Todo lo que esté dentro de setContent {} es código Compose que define la UI
         */
        setContent {
            /**
             * Tema de la aplicación (colores, tipografías, formas)
             * Definido en ui/theme/Theme.kt
             */
            ComposeConsumoAPIRESTSeguraTheme() {
                /**
                 * Surface es el contenedor base de Material Design
                 * Proporciona un fondo con el color del tema
                 */
                Surface(
                    modifier = Modifier.fillMaxSize(),
                    color = MaterialTheme.colorScheme.background
                ) {
                    /**
                     * Navegación principal de la aplicación
                     * Este composable gestiona qué pantalla se muestra según el estado
                     */
                    AppNavigation(
                        authViewModel = authViewModel,
                        empleadoViewModel = empleadoViewModel
                    )
                }
            }
        }
    }
}