
package com.example.cuidadodeplantas

import android.content.Intent
import android.os.Bundle
import android.util.Patterns
import android.widget.Button
import android.widget.CheckBox
import android.widget.EditText
import android.widget.RadioGroup
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.FirebaseAuthException
import com.google.firebase.auth.UserProfileChangeRequest

class RegistroActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_registro)

        auth = FirebaseAuth.getInstance()

        val nombre = findViewById<EditText>(R.id.edtNombre)
        val correo = findViewById<EditText>(R.id.edtCorreoRegistro)
        val contrasena = findViewById<EditText>(R.id.edtContrasenaRegistro)
        val confirmar = findViewById<EditText>(R.id.edtConfirmarContrasena)
        val experiencia = findViewById<RadioGroup>(R.id.rgExperiencia)
        val terminos = findViewById<CheckBox>(R.id.chkTerminos)
        val btnRegistrarse = findViewById<Button>(R.id.btnRegistrarse)
        val btnVolver = findViewById<Button>(R.id.btnVolverLogin)

        // Regresar al inicio de sesión
        btnVolver.setOnClickListener {
            finish()
        }

        btnRegistrarse.setOnClickListener {

            val nombreTexto = nombre.text.toString().trim()
            val correoTexto = correo.text.toString().trim()
            val password = contrasena.text.toString()
            val confirmarTexto = confirmar.text.toString()

            when {
                nombreTexto.isBlank() -> {
                    nombre.error = "Ingresa tu nombre"
                    nombre.requestFocus()
                }

                correoTexto.isBlank() -> {
                    correo.error = "Ingresa tu correo"
                    correo.requestFocus()
                }

                !Patterns.EMAIL_ADDRESS.matcher(correoTexto).matches() -> {
                    correo.error = "Ingresa un correo válido"
                    correo.requestFocus()
                }

                password.length < 6 -> {
                    contrasena.error = "La contraseña debe tener al menos 6 caracteres"
                    contrasena.requestFocus()
                }

                password != confirmarTexto -> {
                    confirmar.error = "Las contraseñas no coinciden"
                    confirmar.requestFocus()
                }

                experiencia.checkedRadioButtonId == -1 -> {
                    Toast.makeText(this, "Selecciona tu nivel de experiencia", Toast.LENGTH_SHORT).show()
                }

                !terminos.isChecked -> {
                    Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    btnRegistrarse.isEnabled = false

                    auth.createUserWithEmailAndPassword(correoTexto, password)
                        .addOnCompleteListener { tarea ->

                            if (tarea.isSuccessful) {

                                val perfil = UserProfileChangeRequest.Builder()
                                    .setDisplayName(nombreTexto)
                                    .build()

                                auth.currentUser?.updateProfile(perfil)
                                    ?.addOnCompleteListener {

                                        Toast.makeText(
                                            this,
                                            "¡Registro exitoso! Bienvenida a GreenSoul",
                                            Toast.LENGTH_LONG
                                        ).show()

                                        startActivity(
                                            Intent(this, ListaPlantasActivity::class.java)
                                        )
                                        finish()
                                    }

                            } else {
                                btnRegistrarse.isEnabled = true

                                val codigo = (tarea.exception as? FirebaseAuthException)?.errorCode

                                val mensaje = when (codigo) {
                                    "ERROR_EMAIL_ALREADY_IN_USE" ->
                                        "Este correo ya está registrado"

                                    "ERROR_INVALID_EMAIL" ->
                                        "El correo ingresado no es válido"

                                    "ERROR_WEAK_PASSWORD" ->
                                        "La contraseña es demasiado débil"

                                    "ERROR_NETWORK_REQUEST_FAILED" ->
                                        "Revisa tu conexión a internet"

                                    else ->
                                        "No se pudo crear la cuenta. Inténtalo nuevamente"
                                }

                                Toast.makeText(this, mensaje, Toast.LENGTH_LONG).show()
                            }
                        }
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { vista, insets ->
            val barras = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            vista.setPadding(
                barras.left,
                barras.top,
                barras.right,
                barras.bottom
            )
            insets
        }
    }
}
