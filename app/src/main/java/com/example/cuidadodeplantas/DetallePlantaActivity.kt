
package com.example.cuidadodeplantas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class DetallePlantaActivity : AppCompatActivity() {

    private var cantidadRiegos = 0

    private lateinit var txtContador: TextView
    private lateinit var nombrePlanta: String
    private lateinit var idPlanta: String

    private val autenticacion = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_planta)

        idPlanta = intent.getStringExtra("id") ?: ""
        nombrePlanta = intent.getStringExtra("nombre") ?: "Planta"

        val riego = intent.getStringExtra("riego")
            ?: "Sin información de riego"

        val tipo = intent.getStringExtra("tipo")
            ?: "Sin especificar"

        val luz = intent.getStringExtra("luz")
            ?: "Sin especificar"

        cantidadRiegos = intent.getIntExtra("riegos", 0)

        findViewById<TextView>(R.id.txtDetalleNombre).text = nombrePlanta
        findViewById<TextView>(R.id.txtDetalleRiego).text = riego
        findViewById<TextView>(R.id.txtDetalleTipo).text = "Tipo: $tipo"
        findViewById<TextView>(R.id.txtDetalleLuz).text = "Luz: $luz"

        txtContador = findViewById(R.id.txtDetalleContadorRiegos)
        actualizarContador()

        findViewById<Button>(R.id.btnMarcarPlanta)
            .setOnClickListener {
                registrarRiego()
            }

        findViewById<Button>(R.id.btnEliminarPlanta)
            .setOnClickListener {
                confirmarEliminacion()
            }

        findViewById<Button>(R.id.btnVolverPlantas)
            .setOnClickListener {
                finish()
            }

        ViewCompat.setOnApplyWindowInsetsListener(
            findViewById(R.id.main)
        ) { view, insets ->

            val systemBars = insets.getInsets(
                WindowInsetsCompat.Type.systemBars()
            )

            view.setPadding(
                systemBars.left,
                systemBars.top,
                systemBars.right,
                systemBars.bottom
            )

            insets
        }
    }

    private fun obtenerDocumentoPlanta() =
        autenticacion.currentUser?.uid?.let { uid ->

            if (idPlanta.isNotBlank()) {
                db.collection("usuarios")
                    .document(uid)
                    .collection("plantas")
                    .document(idPlanta)
            } else {
                null
            }
        }

    private fun registrarRiego() {

        val documento = obtenerDocumentoPlanta()

        if (documento == null) {
            Toast.makeText(
                this,
                "No se encontró el ID de esta planta",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        val nuevoTotal = cantidadRiegos + 1

        documento.update("riegos", nuevoTotal)
            .addOnSuccessListener {

                cantidadRiegos = nuevoTotal
                actualizarContador()

                Toast.makeText(
                    this,
                    "Riego registrado correctamente",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "No se pudo registrar el riego",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun confirmarEliminacion() {

        AlertDialog.Builder(this)
            .setTitle("Eliminar planta")
            .setMessage("¿Estás segura de que deseas eliminar $nombrePlanta?")
            .setNegativeButton("Cancelar", null)
            .setPositiveButton("Eliminar") { _, _ ->
                eliminarPlanta()
            }
            .show()
    }

    private fun eliminarPlanta() {

        val documento = obtenerDocumentoPlanta()

        if (documento == null) {
            Toast.makeText(
                this,
                "No se encontró el ID de esta planta",
                Toast.LENGTH_LONG
            ).show()
            return
        }

        documento.delete()
            .addOnSuccessListener {

                Toast.makeText(
                    this,
                    "Planta eliminada correctamente",
                    Toast.LENGTH_SHORT
                ).show()

                finish()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "No se pudo eliminar la planta",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    private fun actualizarContador() {
        txtContador.text = "Riegos realizados: $cantidadRiegos"
    }
}
