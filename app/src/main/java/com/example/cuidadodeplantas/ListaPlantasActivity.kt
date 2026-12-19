
package com.example.cuidadodeplantas

import android.app.Activity
import android.content.Intent
import android.os.Bundle
import android.widget.Button
import android.widget.TextView
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.result.contract.ActivityResultContracts
import androidx.appcompat.app.AppCompatActivity
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.recyclerview.widget.LinearLayoutManager
import androidx.recyclerview.widget.RecyclerView
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.firestore.FirebaseFirestore

class ListaPlantasActivity : AppCompatActivity() {

    private val listaPlantas = mutableListOf<Planta>()

    private lateinit var adaptador: PlantaAdapter

    private val autenticacion = FirebaseAuth.getInstance()
    private val db = FirebaseFirestore.getInstance()

    private val agregarPlantaLauncher =
        registerForActivityResult(
            ActivityResultContracts.StartActivityForResult()
        ) { resultado ->

            if (resultado.resultCode == Activity.RESULT_OK) {

                val datos = resultado.data
                val nombre = datos?.getStringExtra("nombre")
                val dias = datos?.getIntExtra("riego", 0) ?: 0
                val tipo = datos?.getStringExtra("tipo")
                    ?: "Sin especificar"
                val luz = datos?.getStringExtra("luz")
                    ?: "Sin especificar"

                if (!nombre.isNullOrBlank() && dias in 1..365) {

                    val nuevaPlanta = Planta(
                        nombre = nombre,
                        riego = "Riego: cada $dias días",
                        tipo = tipo,
                        luz = luz
                    )

                    guardarNuevaPlanta(nuevaPlanta)
                }
            }
        }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContentView(R.layout.activity_lista_plantas)

        // Verificar que exista una sesión activa.
        val usuario = autenticacion.currentUser

        if (usuario == null) {

            Toast.makeText(
                this,
                "Debes iniciar sesión",
                Toast.LENGTH_LONG
            ).show()

            volverAlLogin()
            return
        }

        // Mostrar el nombre de la persona que inició sesión.
        val nombreUsuario = usuario.displayName
            ?.takeIf { it.isNotBlank() }
            ?: "Usuario"

        findViewById<TextView>(R.id.txtNombreUsuario).text =
            "Bienvenida, $nombreUsuario"

        // Configurar RecyclerView.
        val recyclerView =
            findViewById<RecyclerView>(R.id.rvPlantas)

        adaptador = PlantaAdapter(listaPlantas) { planta ->

            val intent = Intent(
                this,
                DetallePlantaActivity::class.java
            )

            intent.putExtra("id", planta.id)
            intent.putExtra("nombre", planta.nombre)
            intent.putExtra("riego", planta.riego)
            intent.putExtra("tipo", planta.tipo)
            intent.putExtra("luz", planta.luz)
            intent.putExtra("riegos", planta.riegos)

            startActivity(intent)
        }

        recyclerView.layoutManager = LinearLayoutManager(this)
        recyclerView.adapter = adaptador

        // Abrir formulario para agregar plantas.
        findViewById<Button>(R.id.btnAgregarPlanta)
            .setOnClickListener {

                val intent = Intent(
                    this,
                    AgregarPlantaActivity::class.java
                )

                agregarPlantaLauncher.launch(intent)
            }

        // Abrir asistente de IA.
        findViewById<Button>(R.id.btnAsistenteIA)
            .setOnClickListener {

                val intent = Intent(
                    this,
                    AsistenteIAActivity::class.java
                )

                startActivity(intent)
            }

        // Cerrar sesión.
        findViewById<Button>(R.id.btnCerrarSesion)
            .setOnClickListener {

                autenticacion.signOut()
                volverAlLogin()
            }

        // Configurar márgenes de pantalla.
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

    override fun onResume() {
        super.onResume()

        if (::adaptador.isInitialized) {
            cargarPlantasDesdeFirestore()
        }
    }

    // Obtener exclusivamente la colección del usuario autenticado.
    private fun obtenerColeccionPlantas() =
        autenticacion.currentUser?.uid?.let { uid ->

            db.collection("usuarios")
                .document(uid)
                .collection("plantas")
        }

    // Cargar plantas desde Firestore ordenadas por nombre.
    private fun cargarPlantasDesdeFirestore() {

        val coleccion = obtenerColeccionPlantas()

        if (coleccion == null) {
            volverAlLogin()
            return
        }

        coleccion
            .orderBy("nombre")
            .get()
            .addOnSuccessListener { resultado ->

                listaPlantas.clear()

                for (documento in resultado.documents) {

                    val planta = Planta(
                        id = documento.id,
                        nombre = documento.getString("nombre") ?: "",
                        riego = documento.getString("riego") ?: "",
                        tipo = documento.getString("tipo")
                            ?: "Sin especificar",
                        luz = documento.getString("luz")
                            ?: "Sin especificar",
                        riegos = documento.getLong("riegos")?.toInt() ?: 0
                    )

                    listaPlantas.add(planta)
                }

                adaptador.notifyDataSetChanged()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "No se pudieron cargar las plantas",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Guardar una nueva planta en la colección del usuario actual.
    private fun guardarNuevaPlanta(planta: Planta) {

        val coleccion = obtenerColeccionPlantas()

        if (coleccion == null) {

            Toast.makeText(
                this,
                "No se encontró una sesión activa",
                Toast.LENGTH_LONG
            ).show()

            volverAlLogin()
            return
        }

        val datos = hashMapOf(
            "nombre" to planta.nombre,
            "riego" to planta.riego,
            "tipo" to planta.tipo,
            "luz" to planta.luz,
            "riegos" to planta.riegos
        )

        coleccion.add(datos)
            .addOnSuccessListener { documento ->

                listaPlantas.add(
                    planta.copy(id = documento.id)
                )

                listaPlantas.sortBy { it.nombre.lowercase() }

                adaptador.notifyDataSetChanged()

                Toast.makeText(
                    this,
                    "Planta guardada correctamente",
                    Toast.LENGTH_SHORT
                ).show()
            }
            .addOnFailureListener {

                Toast.makeText(
                    this,
                    "No se pudo guardar la planta",
                    Toast.LENGTH_LONG
                ).show()
            }
    }

    // Guardar los cambios del contador de riegos.
    fun guardarCambiosRiegos() {

        val coleccion = obtenerColeccionPlantas() ?: return

        listaPlantas.forEach { planta ->

            if (planta.id.isNotBlank()) {

                coleccion.document(planta.id)
                    .update("riegos", planta.riegos)
            }
        }
    }

    // Regresar al inicio de sesión.
    private fun volverAlLogin() {

        val intent = Intent(
            this,
            MainActivity::class.java
        )

        intent.flags =
            Intent.FLAG_ACTIVITY_NEW_TASK or
                    Intent.FLAG_ACTIVITY_CLEAR_TASK

        startActivity(intent)
        finish()
    }
}
