package com.ukz.schoolconnect.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ukz.schoolconnect.databinding.ActivityLoginBinding
import com.ukz.schoolconnect.ui.main.MainActivity
import com.ukz.schoolconnect.ui.studentpicker.StudentPickerActivity
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory

class LoginActivity : AppCompatActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels { viewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        // Déjà connecté ? on saute directement à l'écran principal.
        if (appSession().isLoggedIn()) {
            goToNextScreen()
            return
        }

        binding.buttonLogin.setOnClickListener {
            val email = binding.inputEmail.text?.toString().orEmpty()
            val password = binding.inputPassword.text?.toString().orEmpty()
            viewModel.login(email, password)
        }

        viewModel.loading.observe(this) { loading ->
            binding.buttonLogin.isEnabled = !loading
            binding.progressBar.visibility = if (loading) android.view.View.VISIBLE else android.view.View.GONE
        }

        viewModel.loginResult.observe(this) { result ->
            when (result) {
                is ApiResult.Success -> goToNextScreen()
                is ApiResult.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
            }
        }
    }

    private fun goToNextScreen() {
        val target = if (appSession().children.size > 1) {
            StudentPickerActivity::class.java
        } else {
            MainActivity::class.java
        }
        startActivity(Intent(this, target))
        finish()
    }
}
