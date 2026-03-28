package com.example.desafiopractico2

import android.app.AlertDialog
import android.content.Intent
import android.os.Bundle
import android.widget.AdapterView
import android.widget.ListView
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import com.example.desafiopractico2.datos.Persona
import com.google.android.material.floatingactionbutton.FloatingActionButton
import com.google.firebase.database.*

class MainActivity : AppCompatActivity() {
    private val consultaOrdenada: Query = refPersonas.orderByChild("nombre")
    private var personas: MutableList<Persona>? = null
    private var listaPersonas: ListView? = null

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_main)
        inicializar()
    }

    private fun inicializar() {
        val fabAgregar: FloatingActionButton = findViewById(R.id.fab_agregar)
        listaPersonas = findViewById(R.id.ListaPersonas)

        listaPersonas!!.setOnItemClickListener { _, _, i, _ ->
            val persona = personas!![i]
            startActivity(Intent(this, AddPersonaActivity::class.java).apply {
                putExtra("accion", "e")
                putExtra("key",             persona.key)
                putExtra("nombre",          persona.nombre)
                putExtra("dui",             persona.dui)
                putExtra("fechaNacimiento", persona.fechaNacimiento)
                putExtra("genero",          persona.genero)
                putExtra("peso",            persona.peso)
                putExtra("altura",          persona.altura)
            })
        }

        listaPersonas!!.onItemLongClickListener =
            AdapterView.OnItemLongClickListener { _, _, position, _ ->
                AlertDialog.Builder(this)
                    .setTitle("Confirmación")
                    .setMessage("¿Eliminar este registro?")
                    .setPositiveButton("Sí") { _, _ ->
                        personas!![position].key?.let { refPersonas.child(it).removeValue() }
                        Toast.makeText(this, "Registro borrado", Toast.LENGTH_SHORT).show()
                    }
                    .setNegativeButton("No", null).show()
                true
            }

        fabAgregar.setOnClickListener {
            startActivity(Intent(this, AddPersonaActivity::class.java).apply {
                putExtra("accion", "a")
                putExtra("key", ""); putExtra("nombre", ""); putExtra("dui", "")
                putExtra("fechaNacimiento", ""); putExtra("genero", "")
                putExtra("peso", ""); putExtra("altura", "")
            })
        }

        personas = ArrayList()
        consultaOrdenada.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(dataSnapshot: DataSnapshot) {
                personas!!.clear()
                for (dato in dataSnapshot.children) {
                    val persona: Persona? = dato.getValue(Persona::class.java)
                    persona?.key = dato.key
                    if (persona != null) personas!!.add(persona)
                }
                listaPersonas!!.adapter = PersonaAdapter(
                    this@MainActivity, personas as ArrayList<Persona>)
            }
            override fun onCancelled(error: DatabaseError) {}
        })
    }

    companion object {
        private val database: FirebaseDatabase = FirebaseDatabase.getInstance()
        val refPersonas: DatabaseReference = database.getReference("personas")
    }
}