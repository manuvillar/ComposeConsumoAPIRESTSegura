package com.example.composeconsumoapirestsegura.data.remote

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import java.util.concurrent.TimeUnit

/**
 * Objeto singleton que proporciona la instancia configurada de Retrofit
 *
 * Singleton significa que solo existirá una instancia en toda la aplicación.
 * Esto es importante porque no queremos crear múltiples clientes HTTP innecesariamente.
 *
 * Retrofit es la librería que convierte nuestra interfaz ApiService en llamadas HTTP reales.
 */
object RetrofitClient {

    /**
     * URL base del servidor donde está desplegada la API REST
     *
     * IMPORTANTE PARA LOS ALUMNOS:
     * - Si usáis el emulador de Android Studio: http://10.0.2.2:8080/
     *   (10.0.2.2 es una IP especial que el emulador entiende como "localhost de mi PC")
     *
     * - Si usáis un móvil físico conectado a la misma WiFi: http://TU_IP_LOCAL:8080/
     *   (podéis ver vuestra IP en Windows con "ipconfig" o en Mac con "ifconfig")
     *
     * - Si habéis desplegado el servidor en la nube: https://tu-servidor.com/
     */
    private const val BASE_URL = "http://10.0.2.2:8080/"

    /**
     * Variable que almacena el token JWT actual
     * Se actualiza después del login o registro
     */
    private var currentToken: String? = null

    /**
     * Función para actualizar el token cuando el usuario se autentica
     * Debe llamarse desde el ViewModel después de un login/registro exitoso
     *
     * @param token El nuevo token JWT (o null para cerrar sesión)
     */
    fun updateToken(token: String?) {
        currentToken = token
    }

    /**
     * Cliente HTTP de OkHttp con configuración personalizada
     *
     * by lazy significa que se crea solo cuando se usa por primera vez (inicialización perezosa)
     */
    private val okHttpClient: OkHttpClient by lazy {
        OkHttpClient.Builder()
            // Interceptor para logging: imprime en Logcat todas las peticiones y respuestas
            // Muy útil para depurar durante el desarrollo
            .addInterceptor(HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BODY // Muestra el cuerpo completo del JSON
            })
            // Nuestro interceptor personalizado que añade el token JWT automáticamente
            .addInterceptor(AuthInterceptor { currentToken })
            // Timeouts: tiempo máximo de espera antes de dar error
            .connectTimeout(30, TimeUnit.SECONDS) // Tiempo para establecer conexión
            .readTimeout(30, TimeUnit.SECONDS)    // Tiempo para leer la respuesta
            .writeTimeout(30, TimeUnit.SECONDS)   // Tiempo para enviar datos
            .build()
    }

    /**
     * Instancia de Retrofit configurada con nuestro cliente HTTP
     */
    private val retrofit: Retrofit by lazy {
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .client(okHttpClient)
            // Conversor para transformar JSON ↔ objetos Kotlin automáticamente
            // Gson lee las anotaciones @SerializedName de nuestros modelos
            .addConverterFactory(GsonConverterFactory.create())
            .build()
    }

    /**
     * Servicio API listo para usar
     *
     * Esta es la instancia que usaremos en el repositorio para hacer las llamadas.
     * Retrofit genera automáticamente toda la implementación de ApiService.
     */
    val apiService: ApiService by lazy {
        retrofit.create(ApiService::class.java)
    }
}