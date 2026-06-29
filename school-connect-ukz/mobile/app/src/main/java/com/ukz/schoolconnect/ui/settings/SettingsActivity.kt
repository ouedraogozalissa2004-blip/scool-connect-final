package com.ukz.schoolconnect.ui.settings

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import com.ukz.schoolconnect.databinding.ActivitySettingsBinding
import com.ukz.schoolconnect.ui.login.LoginActivity
import com.ukz.schoolconnect.util.ApiResult
import com.ukz.schoolconnect.util.appSession
import com.ukz.schoolconnect.util.viewModelFactory

class SettingsActivity : AppCompatActivity() {

    private lateinit var binding: ActivitySettingsBinding
    private val viewModel: SettingsViewModel by viewModels { viewModelFactory() }

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivitySettingsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        binding.toolbar.setNavigationOnClickListener { finish() }

        binding.textParentName.text = appSession().parentName ?: "Parent"
        binding.textParentEmail.text = appSession().parentEmail ?: ""

        binding.buttonSavePassword.setOnClickListener {
            viewModel.changePassword(
                binding.inputCurrentPassword.text?.toString().orEmpty(),
                binding.inputNewPassword.text?.toString().orEmpty(),
                binding.inputConfirmPassword.text?.toString().orEmpty()
            )
        }

        binding.buttonLogout.setOnClickListener { viewModel.logout() }

        viewModel.passwordResult.observe(this) { result ->
            binding.progressBar.visibility = android.view.View.GONE
            when (result) {
                is ApiResult.Success -> {
                    Toast.makeText(this, result.data.message, Toast.LENGTH_LONG).show()
                    binding.inputCurrentPassword.text?.clear()
                    binding.inputNewPassword.text?.clear()
                    binding.inputConfirmPassword.text?.clear()
                }
                is ApiResult.Error -> Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
            }
        }

        viewModel.logoutResult.observe(this) {
            // Qu'il y ait succès ou erreur réseau, la session locale est déjà
            // effacée par le repository : on redirige systématiquement vers le login.
            startActivity(Intent(this, LoginActivity::class.java).addFlags(
                Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            ))
            finish()
        }
    }
}
