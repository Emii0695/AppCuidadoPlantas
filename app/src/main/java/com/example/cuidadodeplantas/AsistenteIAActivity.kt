package com.example.cuidadodeplantas

import android.os.Bundle
import android.widget.Button
import android.widget.EditText
import android.widget.TextView
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import com.google.firebase.Firebase
import com.google.firebase.ai.ai
import com.google.firebase.ai.type.GenerativeBackend
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore
import com.google.firebase.firestore.Source
import kotlinx.coroutines.launch

class AsistenteIAActivity : AppCompatActivity() {

    private lateinit var pregunta: EditText
    private lateinit var respuesta: TextView
    private lateinit var boton: Button

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_asistente_iaactivity)

        pregunta = findViewById(R.id.edtPreguntaIA)
        respuesta = findViewById(R.id.txtRespuestaIA)
        boton = findViewById(R.id.btnPreguntarIA)

        boton.setOnClickListener {
            val texto = pregunta.text.toString().trim()

            if (texto.isEmpty()) {
                pregunta.error = getString(R.string.ia_pregunta_vacia)
                pregunta.requestFocus()
                return@setOnClickListener
            }

            boton.isEnabled = false
            respuesta.text = getString(R.string.ia_espera)

            consultarPlantas(texto)
        }

        findViewById<Button>(R.id.btnSalirIA).setOnClickListener {
            finish()
        }
    }

    private fun consultarPlantas(texto: String) {
        val uid = FirebaseAuth.getInstance().currentUser?.uid

        if (uid == null) {
            mostrarError()
            return
        }

        FirebaseFirestore.getInstance()
            .collection("usuarios")
            .document(uid)
            .collection("plantas")
            .get(Source.SERVER)
            .addOnCompleteListener { tarea ->

                if (isFinishing || isDestroyed) {
                    return@addOnCompleteListener
                }

                if (!tarea.isSuccessful) {
                    mostrarError()
                    return@addOnCompleteListener
                }

                val documentos = tarea.result.documents

                if (documentos.isEmpty()) {
                    respuesta.text = getString(R.string.ia_sin_plantas)
                    boton.isEnabled = true
                    return@addOnCompleteListener
                }

                val plantas = documentos.joinToString("\n") { documento ->
                    val nombre = documento.getString("nombre").orEmpty()
                    val tipo = documento.getString("tipo")
                        ?: documento.getString("especie")
                        ?: "Sin especificar"

                    val riego = documento.get("riego")?.toString()
                        ?: "Sin especificar"

                    val luz = documento.getString("luz")
                        ?: "Sin especificar"

                    val riegos = documento.getLong("riegos") ?: 0L

                    "Nombre: $nombre, tipo: $tipo, riego: $riego, luz: $luz, riegos realizados: $riegos"
                }

                consultarGemini(texto, plantas)
            }
    }

    private fun consultarGemini(texto: String, plantas: String) {
        lifecycleScope.launch {
            try {
                val modelo = Firebase.ai(
                    backend = GenerativeBackend.googleAI()
                ).generativeModel(
                    modelName = getString(R.string.gemini_modelo)
                )

                val prompt = getString(
                    R.string.gemini_prompt,
                    texto,
                    plantas
                )

                val resultado = modelo.generateContent(prompt)

                respuesta.text = resultado.text
                    ?: getString(R.string.ia_error)

            } catch (e: Exception) {
                mostrarError()
            } finally {
                boton.isEnabled = true
            }
        }
    }

    private fun mostrarError() {
        respuesta.text = getString(R.string.ia_error)
        boton.isEnabled = true
    }
}