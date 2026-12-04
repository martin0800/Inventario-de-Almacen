package com.example.stockcontrol

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthUserCollisionException

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_registro)

        // Inicializar Firebase
        auth = FirebaseAuth.getInstance()

        val nombre = findViewById<EditText>(R.id.etNombre)
        val correo = findViewById<EditText>(R.id.etCorreoRegistro)
        val usuario = findViewById<EditText>(R.id.etUsuario)
        val password = findViewById<EditText>(R.id.etPasswordRegistro)
        val confirmar = findViewById<EditText>(R.id.etConfirmarPassword)

        val terminos = findViewById<CheckBox>(R.id.cbTerminos)
        val usoAplicacion = findViewById<RadioGroup>(R.id.rgUsoAplicacion)

        val btnRegistrar = findViewById<Button>(R.id.btnRegistrar)
        val btnVolver = findViewById<Button>(R.id.btnVolver)

        // Regresar al Login
        btnVolver.setOnClickListener {
            finish()
        }

        // Registrar usuario
        btnRegistrar.setOnClickListener {

            val nombreTexto = nombre.text.toString().trim()
            val correoTexto = correo.text.toString().trim()
            val usuarioTexto = usuario.text.toString().trim()
            val passwordTexto = password.text.toString()
            val confirmarTexto = confirmar.text.toString()

            when {

                nombreTexto.isEmpty() -> {
                    nombre.error = "Ingresa tu nombre"
                    nombre.requestFocus()
                    return@setOnClickListener
                }

                correoTexto.isEmpty() -> {
                    correo.error = "Ingresa tu correo"
                    correo.requestFocus()
                    return@setOnClickListener
                }

                !Patterns.EMAIL_ADDRESS.matcher(correoTexto).matches() -> {
                    correo.error = "Ingresa un correo válido"
                    correo.requestFocus()
                    return@setOnClickListener
                }

                usuarioTexto.isEmpty() -> {
                    usuario.error = "Ingresa un nombre de usuario"
                    usuario.requestFocus()
                    return@setOnClickListener
                }

                passwordTexto.isEmpty() -> {
                    password.error = "Ingresa una contraseña"
                    password.requestFocus()
                    return@setOnClickListener
                }

                passwordTexto.length < 6 -> {
                    password.error = "Mínimo 6 caracteres"
                    password.requestFocus()
                    return@setOnClickListener
                }

                confirmarTexto.isEmpty() -> {
                    confirmar.error = "Confirma tu contraseña"
                    confirmar.requestFocus()
                    return@setOnClickListener
                }

                passwordTexto != confirmarTexto -> {
                    confirmar.error = "Las contraseñas no coinciden"
                    confirmar.requestFocus()
                    return@setOnClickListener
                }

                usoAplicacion.checkedRadioButtonId == -1 -> {
                    mensaje("Selecciona una opción sobre el uso de la aplicación")
                    return@setOnClickListener
                }

                !terminos.isChecked -> {
                    mensaje("Debes aceptar los términos y condiciones")
                    return@setOnClickListener
                }

                else -> {

                    // Leer la opción seleccionada
                    val opcionSeleccionada =
                        findViewById<android.widget.RadioButton>(
                            usoAplicacion.checkedRadioButtonId
                        ).text.toString()

                    registrarUsuarioFirebase(
                        correoTexto,
                        passwordTexto,
                        opcionSeleccionada
                    )
                }
            }
        }
    }

    private fun registrarUsuarioFirebase(
        email: String,
        password: String,
        opcion: String
    ) {

        auth.createUserWithEmailAndPassword(email, password)
            .addOnCompleteListener(this) { tarea ->

                if (tarea.isSuccessful) {

                    mensaje("Cuenta creada correctamente. Uso: $opcion")

                    // Cerrar sesión para regresar al Login
                    auth.signOut()

                    val intent = Intent(this, LoginActivity::class.java)
                    intent.flags =
                        Intent.FLAG_ACTIVITY_CLEAR_TOP or
                                Intent.FLAG_ACTIVITY_SINGLE_TOP

                    startActivity(intent)
                    finish()

                } else {

                    if (tarea.exception is FirebaseAuthUserCollisionException) {

                        val correo = findViewById<EditText>(
                            R.id.etCorreoRegistro
                        )

                        correo.error = "Este correo ya está registrado"
                        correo.requestFocus()

                    } else {

                        mensaje("No se pudo crear la cuenta")
                    }
                }
            }
    }

    private fun mensaje(texto: String) {
        Toast.makeText(
            this,
            texto,
            Toast.LENGTH_SHORT
        ).show()
    }
}