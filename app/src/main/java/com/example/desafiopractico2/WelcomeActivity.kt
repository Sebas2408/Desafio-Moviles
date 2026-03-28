package com.example.desafiopractico2

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AppCompatActivity
import androidx.recyclerview.widget.LinearLayoutManager
import com.example.desafiopractico2.adapter.TaskAdapter
import com.example.desafiopractico2.databinding.ActivityWelcomeBinding
import com.example.desafiopractico2.model.Task
import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.*

class WelcomeActivity : AppCompatActivity() {
    private lateinit var binding: ActivityWelcomeBinding
    private lateinit var auth: FirebaseAuth
    private lateinit var database: DatabaseReference
    private val pendingTasks = mutableListOf<Task>()
    private lateinit var adapter: TaskAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityWelcomeBinding.inflate(layoutInflater)
        setContentView(binding.root)

        auth = FirebaseAuth.getInstance()
        val uid = auth.currentUser?.uid ?: return
        val userName = auth.currentUser?.displayName ?: "Usuario"
        binding.tvWelcome.text = "Bienvenido $userName"
        database = FirebaseDatabase.getInstance().getReference("tasks/$uid")

        adapter = TaskAdapter(pendingTasks, onCheck = { _, _ -> }, onEdit = {}, onDelete = {})
        binding.rvPendingTasks.layoutManager = LinearLayoutManager(this)
        binding.rvPendingTasks.adapter = adapter

        database.orderByChild("completed").equalTo(false)
            .addValueEventListener(object : ValueEventListener {
                override fun onDataChange(snapshot: DataSnapshot) {
                    pendingTasks.clear()
                    for (child in snapshot.children) {
                        val task = child.getValue(Task::class.java)
                        if (task != null) pendingTasks.add(task)
                    }
                    adapter.notifyDataSetChanged()
                }
                override fun onCancelled(error: DatabaseError) {}
            })

        binding.btnLogout.setOnClickListener {
            auth.signOut()
            startActivity(Intent(this, LoginActivity::class.java))
            finish()
        }
        binding.btnGoToTasks.setOnClickListener {
            startActivity(Intent(this, TodoActivity::class.java))
        }
    }
}