
package com.example.cuidadodeplantas

import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import androidx.activity.enableEdgeToEdge
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat

class DetallePlantaActivity : AppCompatActivity() {

    private var cantidadRiegos = 0
    private lateinit var txtContador: TextView
    private lateinit var nombrePlanta: String

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_detalle_planta)

        nombrePlanta = intent.getStringExtra("nombre") ?: "Planta"
        val riego = intent.getStringExtra("riego") ?: "Sin información de riego"
        val tipo = intent.getStringExtra("tipo") ?: "Sin especificar"
        val luz = intent.getStringExtra("luz") ?: "Sin especificar"

        cantidadRiegos = intent.getIntExtra("riegos", 0)

        findViewById<TextView>(R.id.txtDetalleNombre).text = nombrePlanta
        findViewById<TextView>(R.id.txtDetalleRiego).text = riego
        findViewById<TextView>(R.id.txtDetalleTipo).text = "Tipo: $tipo"
        findViewById<TextView>(R.id.txtDetalleLuz).text = "Luz: $luz"

        txtContador = findViewById(R.id.txtDetalleContadorRiegos)
        actualizarContador()

        findViewById<Button>(R.id.btnMarcarPlanta).setOnClickListener {
            cantidadRiegos++
            actualizarContador()
            devolverResultado()
        }

        findViewById<Button>(R.id.btnVolverPlantas).setOnClickListener {
            devolverResultado()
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

    private fun actualizarContador() {
        txtContador.text = "Riegos realizados: $cantidadRiegos"
    }

    private fun devolverResultado() {
        val resultado = Intent().apply {
            putExtra("nombre", nombrePlanta)
            putExtra("riegos", cantidadRiegos)
        }
        setResult(RESULT_OK, resultado)
    }
}
