
package com.example.cuidadodeplantas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth

class MainActivity : AppCompatActivity() {

    private lateinit var auth: FirebaseAuth

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_main)

        auth = FirebaseAuth.getInstance()

        // Si ya existe una sesión, entrar directamente a las plantas.
        if (auth.currentUser != null) {
            startActivity(Intent(this, ListaPlantasActivity::class.java))
            finish()
            return
        }

        val correo = findViewById<EditText>(R.id.edtCorreo)
        val contrasena = findViewById<EditText>(R.id.edtContrasena)
        val btnIngresar = findViewById<Button>(R.id.btnIngresar)
        val btnRegistro = findViewById<Button>(R.id.btnIrRegistro)

        btnRegistro.setOnClickListener {
            startActivity(Intent(this, RegistroActivity::class.java))
        }

        btnIngresar.setOnClickListener {

            val email = correo.text.toString().trim()
            val password = contrasena.text.toString()

            if (email.isEmpty() || password.isEmpty()) {
                Toast.makeText(
                    this,
                    "Completa todos los campos",
                    Toast.LENGTH_SHORT
                ).show()
                return@setOnClickListener
            }

            btnIngresar.isEnabled = false

            auth.signInWithEmailAndPassword(email, password)
                .addOnCompleteListener(this) { tarea ->

                    btnIngresar.isEnabled = true

                    if (tarea.isSuccessful) {
                        Toast.makeText(
                            this,
                            "Inicio de sesión exitoso",
                            Toast.LENGTH_SHORT
                        ).show()

                        startActivity(
                            Intent(this, ListaPlantasActivity::class.java)
                        )
                        finish()

                    } else {
                        Toast.makeText(
                            this,
                            "Correo o contraseña incorrectos",
                            Toast.LENGTH_SHORT
                        ).show()
                    }
                }
        }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { vista, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            vista.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }
}
