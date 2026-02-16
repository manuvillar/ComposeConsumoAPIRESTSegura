package com.example.composeconsumoapirestsegura.data.remote

import okhttp3.Interceptor
import okhttp3.Response

/**
 * Interceptor personalizado que añade automáticamente el token JWT a las peticiones HTTP
 *
 * Un Interceptor es como un "vigilante de tráfico" que puede modificar las peticiones
 * antes de que salgan hacia el servidor, o las respuestas antes de que lleguen a nuestra app.
 *
 * En este caso, lo usamos para añadir el header "Authorization: Bearer [token]"
 * automáticamente a todas las peticiones (excepto las de login/registro).
 *
 * Así nos ahorramos tener que añadir manualmente el token en cada llamada de la API.
 *
 * @property tokenProvider Función que devuelve el token actual (puede ser null si no hay sesión)
 */
class AuthInterceptor(
    private val tokenProvider: () -> String?
) : Interceptor {

    /**
     * Método que se ejecuta automáticamente en cada petición HTTP
     *
     * @param chain Cadena de interceptors (patrón Chain of Responsibility)
     * @return Response La respuesta del servidor
     */
    override fun intercept(chain: Interceptor.Chain): Response {
        // Obtenemos la petición original que iba a salir
        val originalRequest = chain.request()

        // Obtenemos el token actual llamando a la función que nos pasaron
        val token = tokenProvider()

        // Si no hay token o la petición es para autenticarse, dejamos pasar la petición sin modificar
        // No tiene sentido añadir token a /login o /register porque aún no lo tenemos
        if (token.isNullOrEmpty() || originalRequest.url.encodedPath.contains("/api/auth/")) {
            return chain.proceed(originalRequest)
        }

        // Creamos una nueva petición basada en la original pero añadiendo el header Authorization
        // El formato "Bearer [token]" es el estándar para JWT
        val authenticatedRequest = originalRequest.newBuilder()
            .header("Authorization", "Bearer $token")
            .build()

        // Enviamos la petición modificada al servidor
        return chain.proceed(authenticatedRequest)
    }
}