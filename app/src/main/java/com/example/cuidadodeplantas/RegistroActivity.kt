
package com.example.cuidadodeplantas

import android.content.Intent
import android.os.Bundle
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
        val confirmarContrasena = findViewById<EditText>(R.id.edtConfirmarContrasena)
        val experiencia = findViewById<RadioGroup>(R.id.rgExperiencia)
        val terminos = findViewById<CheckBox>(R.id.chkTerminos)
        val btnRegistrarse = findViewById<Button>(R.id.btnRegistrarse)

        btnRegistrarse.setOnClickListener {
            Toast.makeText(this, "Botón presionado", Toast.LENGTH_SHORT).show()
            val nombreTexto = nombre.text.toString().trim()
            val correoTexto = correo.text.toString().trim()
            val contrasenaTexto = contrasena.text.toString()
            val confirmarTexto = confirmarContrasena.text.toString()

            when {
                nombreTexto.isBlank() -> {
                    nombre.error = "Ingresa tu nombre"
                }

                correoTexto.isBlank() -> {
                    correo.error = "Ingresa tu correo"
                }

                !android.util.Patterns.EMAIL_ADDRESS.matcher(correoTexto).matches() -> {
                    correo.error = "Ingresa un correo válido"
                }

                contrasenaTexto.length < 6 -> {
                    contrasena.error = "La contraseña debe tener al menos 6 caracteres"
                }

                contrasenaTexto != confirmarTexto -> {
                    confirmarContrasena.error = "Las contraseñas no coinciden"
                }

                experiencia.checkedRadioButtonId == -1 -> {
                    Toast.makeText(this, "Selecciona tu nivel de experiencia", Toast.LENGTH_SHORT).show()
                }

                !terminos.isChecked -> {
                    Toast.makeText(this, "Debes aceptar los términos y condiciones", Toast.LENGTH_SHORT).show()
                }

                else -> {
                    btnRegistrarse.isEnabled = false

                    auth.createUserWithEmailAndPassword(correoTexto, contrasenaTexto)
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

                                        val intent = Intent(this, ListaPlantasActivity::class.java)
                                        startActivity(intent)
                                        finish()
                                    }

                            } else {
                                btnRegistrarse.isEnabled = true

                                Toast.makeText(
                                    this,
                                    tarea.exception?.localizedMessage
                                        ?: "No se pudo completar el registro",
                                    Toast.LENGTH_LONG
                                ).show()
                            }
                        }
                }
            }
        }

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())

            v.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )
            insets
        }
    }
}
