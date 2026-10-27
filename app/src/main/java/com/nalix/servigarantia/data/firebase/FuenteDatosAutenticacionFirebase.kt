package com.nalix.servigarantia.data.firebase

import com.google.firebase.auth.FirebaseAuth
import kotlinx.coroutines.tasks.await

class FuenteDatosAutenticacionFirebase {

    private val autenticacion = FirebaseAuth.getInstance()

    //Función para poder iniciar sesión

    suspend fun iniciarSesion(
        correo: String,
        contrasena: String
    ): Result<String> {

        return try {
            val resultado = autenticacion
                .signInWithEmailAndPassword(correo, contrasena)
                .await()

            val uid = resultado.user?.uid
                ?: return Result.failure(
                    IllegalStateException("No se ha podido obtener el usuario.")
                )

            Result.success(uid)

        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    //Para restablecer la contraseña

    suspend fun enviarRestablecimientoContrasena(
        correo: String
    ): Result<Unit> {
        return try {
            autenticacion.setLanguageCode("es")
            autenticacion
                .sendPasswordResetEmail(correo)
                .await()

            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    //Función para poder cerrar sesión
    fun cerrarSesion() {
        autenticacion.signOut()
    }
}