package com.example.desafiopractico2

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.widget.Toast
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafiopractico2.adapter.TaskAdapter
import com.example.desafiopractico2.databinding.ActivityTodoBinding
import com.example.desafiopractico2.databinding.DialogTaskBinding
import com.example.desafiopractico2.model.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class TodoActivity : AppCompatActivity() {
    private lateinit var binding: ActivityTodoBinding
    private lateinit var database: DatabaseReference
    private val tasks = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityTodoBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val uid = FirebaseAuth.getInstance().currentUser?.uid ?: return
        database = FirebaseDatabase.getInstance().getReference("tasks/$uid")

        adapter = TaskAdapter(
            tasks,
            onCheck = { task, checked -> updateTaskStatus(task, checked) },
            onEdit  = { task -> showTaskDialog(task) },
            onDelete = { task -> deleteTask(task) }
        )
        binding.rvTasks.layoutManager = LinearLayoutManager(this)
        binding.rvTasks.adapter = adapter

        loadTasks()
        binding.fabAddTask.setOnClickListener { showTaskDialog(null) }

        binding.btnGoToPersonas.setOnClickListener {
            startActivity(Intent(this, MainActivity::class.java))
        }
    }

    private fun loadTasks() {
        database.addValueEventListener(object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                tasks.clear()
                for (child in snapshot.children) {
                    val task = child.getValue(Task::class.java)
                    if (task != null) tasks.add(task)
                }
                tasks.sortWith(compareBy({ it.completed }, { -it.createdAt }))
                adapter.notifyDataSetChanged()
            }
            override fun onCancelled(error: DatabaseError) {
                Toast.makeText(this@TodoActivity, "Error al cargar", Toast.LENGTH_SHORT).show()
            }
        })
    }

    private fun showTaskDialog(existingTask: Task?) {
        val dialogBinding = DialogTaskBinding.inflate(LayoutInflater.from(this))
        existingTask?.let {
            dialogBinding.etTaskTitle.setText(it.title)
            dialogBinding.etTaskDescription.setText(it.description)
        }
        AlertDialog.Builder(this)
            .setTitle(if (existingTask == null) "Nueva Tarea" else "Editar Tarea")
            .setView(dialogBinding.root)
            .setPositiveButton("Guardar") { _, _ ->
                val title = dialogBinding.etTaskTitle.text.toString().trim()
                val desc  = dialogBinding.etTaskDescription.text.toString().trim()
                if (title.isEmpty()) {
                    Toast.makeText(this, "El título es obligatorio", Toast.LENGTH_SHORT).show()
                    return@setPositiveButton
                }
                if (existingTask == null) createTask(title, desc)
                else updateTask(existingTask, title, desc)
            }
            .setNegativeButton("Cancelar", null).show()
    }

    private fun createTask(title: String, description: String) {
        val key = database.push().key ?: return
        val task = Task(id = key, title = title, description = description,
            completed = false, createdAt = System.currentTimeMillis())
        database.child(key).setValue(task)
            .addOnSuccessListener { Toast.makeText(this, "Tarea creada", Toast.LENGTH_SHORT).show() }
    }

    private fun updateTask(task: Task, title: String, description: String) {
        database.child(task.id).updateChildren(mapOf("title" to title, "description" to description))
        Toast.makeText(this, "Tarea actualizada", Toast.LENGTH_SHORT).show()
    }

    private fun updateTaskStatus(task: Task, completed: Boolean) {
        database.child(task.id).updateChildren(mapOf("completed" to completed))
    }

    private fun deleteTask(task: Task) {
        AlertDialog.Builder(this)
            .setTitle("Eliminar tarea")
            .setMessage("¿Eliminar \"${task.title}\"?")
            .setPositiveButton("Eliminar") { _, _ ->
                database.child(task.id).removeValue()
                Toast.makeText(this, "Tarea eliminada", Toast.LENGTH_SHORT).show()
            }
            .setNegativeButton("Cancelar", null).show()
    }
}