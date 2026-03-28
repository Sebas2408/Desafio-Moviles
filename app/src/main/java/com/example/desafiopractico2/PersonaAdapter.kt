package com.example.desafiopractico2

import android.app.Activity
import android.view.View
import android.view.ViewGroup
import android.widget.ArrayAdapter
import android.widget.TextView
import com.example.desafiopractico2.datos.Persona

class PersonaAdapter(private val context: Activity, var personas: List<Persona>) :
    ArrayAdapter<Persona>(context, R.layout.persona_layout, personas) {

    override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
        val rowView: View = convertView
            ?: context.layoutInflater.inflate(R.layout.persona_layout, parent, false)
        val persona = personas[position]
        rowView.findViewById<TextView>(R.id.tvNombre).text  = "Nombre: ${persona.nombre}"
        rowView.findViewById<TextView>(R.id.tvDUI).text     = "DUI: ${persona.dui}"
        rowView.findViewById<TextView>(R.id.tvFecha).text   = "Fecha: ${persona.fechaNacimiento}"
        rowView.findViewById<TextView>(R.id.tvGenero).text  = "Género: ${persona.genero}"
        rowView.findViewById<TextView>(R.id.tvPeso).text    = "Peso: ${persona.peso} kg"
        rowView.findViewById<TextView>(R.id.tvAltura).text  = "Altura: ${persona.altura} m"
        return rowView
    }
}