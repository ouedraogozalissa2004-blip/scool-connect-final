package com.ukz.schoolconnect.ui.studentpicker

import android.content.Intent
import android.os.Bundle
import androidx.appcompat.app.AlertDialog
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.ukz.schoolconnect.databinding.ActivityStudentPickerBinding
import com.ukz.schoolconnect.ui.login.LoginActivity
import com.ukz.schoolconnect.ui.main.MainActivity
import com.ukz.schoolconnect.util.appRepository
import com.ukz.schoolconnect.util.appSession
import kotlinx.coroutines.launch

class StudentPickerActivity : AppCompatActivity() {

    private lateinit var binding: ActivityStudentPickerBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityStudentPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        val children = appSession().children

        binding.recyclerChildren.layoutManager = LinearLayoutManager(this)
        binding.recyclerChildren.adapter = ChildAdapter(children) { student ->
            appSession().selectedStudentId = student.id
            startActivity(Intent(this, MainActivity::class.java))
            finish()
        }

        binding.buttonLogout.setOnClickListener { confirmLogout() }
    }

    private fun confirmLogout() {
        AlertDialog.Builder(this)
            .setTitle("Déconnexion")
            .setMessage("Voulez-vous vraiment vous déconnecter ?")
            .setPositiveButton("Déconnexion") { _, _ -> performLogout() }
            .setNegativeButton("Annuler", null)
            .show()
    }

    private fun performLogout() {
        lifecycleScope.launch {
            appRepository().logout()
            startActivity(
                Intent(this@StudentPickerActivity, LoginActivity::class.java)
                    .addFlags(Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK)
            )
            finish()
        }
    }
}