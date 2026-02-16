package com.example.composeconsumoapirestsegura.data.local

import android.content.Context
import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import androidx.datastore.preferences.preferencesDataStore
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

/**
 * Extensión que crea una instancia de DataStore asociada al contexto de la aplicación
 * DataStore es la evolución moderna de SharedPreferences, más segura y con soporte para corrutinas
 */
private val Context.dataStore: DataStore<Preferences> by preferencesDataStore(name = "auth_preferences")

/**
 * Clase responsable de gestionar el almacenamiento persistente del token JWT
 *
 * El token se guarda de forma local para que el usuario no tenga que iniciar sesión
 * cada vez que abre la aplicación. Esto es similar a cómo funciona WhatsApp o Instagram.
 *
 * @property context Contexto de la aplicación necesario para acceder a DataStore
 */
class TokenManager(private val context: Context) {

    companion object {
        /**
         * Clave que identifica el token dentro de las preferencias
         * Es como el "nombre de la caja" donde guardamos el token
         */
        private val TOKEN_KEY = stringPreferencesKey("jwt_token")
    }

    /**
     * Guarda el token JWT recibido del servidor tras un login o registro exitoso
     *
     * Esta función es suspend porque la escritura en disco no debe bloquear la UI.
     * DataStore garantiza que la escritura es segura incluso si la app se cierra bruscamente.
     *
     * @param token El token JWT en formato String (ej: "eyJhbGciOiJIUzI1NiJ9...")
     */
    suspend fun saveToken(token: String) {
        context.dataStore.edit { preferences ->
            // edit nos permite modificar las preferencias de forma atómica
            preferences[TOKEN_KEY] = token
        }
    }

    /**
     * Recupera el token guardado como un Flow
     *
     * Flow es como un "río de datos": cada vez que el token cambia, todos los que
     * estén escuchando recibirán automáticamente el nuevo valor.
     *
     * Esto es perfecto para Compose, que se redibuja automáticamente cuando cambian los datos.
     *
     * @return Flow que emite el token actual (null si no hay ninguno guardado)
     */
    val token: Flow<String?> = context.dataStore.data.map { preferences ->
        // Extraemos el token de las preferencias (o null si no existe)
        preferences[TOKEN_KEY]
    }

    /**
     * Elimina el token almacenado
     *
     * Se usa cuando el usuario cierra sesión o cuando el token ha expirado
     * y queremos forzar un nuevo login.
     */
    suspend fun clearToken() {
        context.dataStore.edit { preferences ->
            // Eliminamos la entrada del token de las preferencias
            preferences.remove(TOKEN_KEY)
        }
    }
}