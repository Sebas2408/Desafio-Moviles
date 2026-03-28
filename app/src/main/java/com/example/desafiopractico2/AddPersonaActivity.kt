package com.example.desafiopractico2

import android.app.DatePickerDialog
import android.os.Bundle
import android.view.View
import android.widget.*
import androidx.appcompat.app.AppCompatActivity
import com.example.desafiopractico2.datos.Persona
import com.google.firebase.database.FirebaseDatabase
import java.util.Calendar

class AddPersonaActivity : AppCompatActivity() {
    private var edtNombre: EditText? = null
    private var edtDUI: EditText? = null
    private var edtFecha: EditText? = null
    private var spinnerGenero: Spinner? = null
    private var edtPeso: EditText? = null
    private var edtAltura: EditText? = null
    private var key = ""; private var accion = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        setContentView(R.layout.activity_add_persona)
        inicializar()
    }

    private fun inicializar() {
        edtNombre      = findViewById(R.id.edtNombre)
        edtDUI         = findViewById(R.id.edtDUI)
        edtFecha       = findViewById(R.id.edtFechaNacimiento)
        spinnerGenero  = findViewById(R.id.spinnerGenero)
        edtPeso        = findViewById(R.id.edtPeso)
        edtAltura      = findViewById(R.id.edtAltura)

        val generos = listOf("Seleccionar", "Masculino", "Femenino", "Otro")
        spinnerGenero!!.adapter = ArrayAdapter(this,
            android.R.layout.simple_spinner_item, generos).also {
            it.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item) }

        edtFecha!!.setOnClickListener {
            val cal = Calendar.getInstance()
            DatePickerDialog(this, { _, y, m, d ->
                edtFecha!!.setText("$d/${m+1}/$y")
            }, cal.get(Calendar.YEAR), cal.get(Calendar.MONTH), cal.get(Calendar.DAY_OF_MONTH)).show()
        }

        intent.extras?.let {
            key = it.getString("key", ""); accion = it.getString("accion", "")
            edtNombre!!.setText(it.getString("nombre", ""))
            edtDUI!!.setText(it.getString("dui", ""))
            edtFecha!!.setText(it.getString("fechaNacimiento", ""))
            edtPeso!!.setText(it.getString("peso", ""))
            edtAltura!!.setText(it.getString("altura", ""))
            val pos = generos.indexOf(it.getString("genero", "Seleccionar"))
            if (pos >= 0) spinnerGenero!!.setSelection(pos)
        }
    }

    fun guardar(v: View?) {
        val nombre = edtNombre?.text.toString().trim()
        val dui    = edtDUI?.text.toString().trim()
        val fecha  = edtFecha?.text.toString().trim()
        val genero = spinnerGenero?.selectedItem.toString()
        val peso   = edtPeso?.text.toString().trim()
        val altura = edtAltura?.text.toString().trim()

        if (nombre.isEmpty()) { edtNombre?.error = "Obligatorio"; return }
        if (dui.isEmpty())    { edtDUI?.error = "Obligatorio"; return }
        if (fecha.isEmpty())  { edtFecha?.error = "Obligatorio"; return }
        if (genero == "Seleccionar") {
            Toast.makeText(this, "Selecciona un género", Toast.LENGTH_SHORT).show(); return }
        if (peso.isEmpty())   { edtPeso?.error = "Obligatorio"; return }
        if (altura.isEmpty()) { edtAltura?.error = "Obligatorio"; return }

        val db = FirebaseDatabase.getInstance().getReference("personas")
        val persona = Persona(dui, nombre, fecha, genero, peso, altura)

        if (accion == "a") {
            val newKey = db.push().key ?: return
            db.child(newKey).setValue(persona)
                .addOnSuccessListener { Toast.makeText(this, "Guardado", Toast.LENGTH_SHORT).show(); finish() }
                .addOnFailureListener { Toast.makeText(this, "Error", Toast.LENGTH_SHORT).show() }
        } else if (accion == "e" && key.isNotEmpty()) {
            db.child(key).updateChildren(persona.toMap() as Map<String, Any>)
                .addOnSuccessListener { Toast.makeText(this, "Actualizado", Toast.LENGTH_SHORT).show(); finish() }
        }
    }

    fun cancelar(v: View?) { finish() }
}