package com.example.stockcontrol

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.appcompat.app.AppCompatDelegate
import com.google.firebase.auth.FirebaseAuth

class LoginActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {

        // Recuperar el tema guardado
        val preferencias = getSharedPreferences(
            "StockControlPreferencias",
            MODE_PRIVATE
        )

        when (preferencias.getString("tema", "sistema")) {
            "claro" -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_NO
            )

            "oscuro" -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_YES
            )

            else -> AppCompatDelegate.setDefaultNightMode(
                AppCompatDelegate.MODE_NIGHT_FOLLOW_SYSTEM
            )
        }

        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_login)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()

        // Comprobar si ya existe una sesión
        if (auth.currentUser != null) {
            irALista()
            return
        }

        val correo = findViewById<EditText>(R.id.etCorreo)
        val contrasena = findViewById<EditText>(R.id.etContrasena)

        val btnIniciar = findViewById<Button>(R.id.btnIniciarSesion)
        val btnCrear = findViewById<Button>(R.id.btnCrearCuenta)

        // Abrir pantalla de registro
        btnCrear.setOnClickListener {
            val intent = Intent(this, RegistroActivity::class.java)
            startActivity(intent)
        }

        // Iniciar sesión
        btnIniciar.setOnClickListener {

            val email = correo.text.toString().trim()
            val password = contrasena.text.toString()

            when {
                email.isEmpty() -> {
                    correo.error = "Ingresa tu correo"
                    correo.requestFocus()
                    return@setOnClickListener
                }

                !Patterns.EMAIL_ADDRESS.matcher(email).matches() -> {
                    correo.error = "Ingresa un correo válido"
                    correo.requestFocus()
                    return@setOnClickListener
                }

                password.isEmpty() -> {
                    contrasena.error = "Ingresa tu contraseña"
                    contrasena.requestFocus()
                    return@setOnClickListener
                }

                password.length < 6 -> {
                    contrasena.error = "Mínimo 6 caracteres"
                    contrasena.requestFocus()
                    return@setOnClickListener
                }

                else -> {
                    iniciarSesionFirebase(email, password)
                }
            }
        }
    }

    private fun iniciarSesionFirebase(
        email: String,
        password: String
    ) {

        auth.signInWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { tarea ->

                if (tarea.isSuccessful) {

                    mensaje("Bienvenido a Inventario de Almacén")
                    irALista()

                } else {

                    mensaje("Correo o contraseña incorrectos")
                }
            }
    }

    private fun irALista() {

        val intent = Intent(this, MainActivity::class.java)
        startActivity(intent)
        finish()
    }

    private fun mensaje(texto: String) {
        Toast.makeText(
            this,
            texto,
            Toast.LENGTH_SHORT
        ).show()
    }
}