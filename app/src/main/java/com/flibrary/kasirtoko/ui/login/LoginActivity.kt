package com.flibrary.kasirtoko.ui.login

import android.content.Intent
import android.os.Bundle
import android.widget.Toast
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import com.flibrary.kasirtoko.databinding.ActivityLoginBinding
import com.flibrary.kasirtoko.ui.MainActivity
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.ui.home.HomeActivity
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class LoginActivity : BaseActivity() {

    private lateinit var binding: ActivityLoginBinding
    private val viewModel: LoginViewModel by viewModels()

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        binding = ActivityLoginBinding.inflate(layoutInflater)
        setContentView(binding.root)

        ViewCompat.setOnApplyWindowInsetsListener(binding.main) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom)
            insets
        }

        setupObserver()
        setupAction()
    }

    private fun setupAction() {
        binding.btnMasuk.setOnClickListener {
            val userId = binding.userID.text.toString().trim()
            val password = binding.password.text.toString().trim()
            viewModel.login(userId, password)
        }
    }

    private fun setupObserver() {
        viewModel.loginResult.observe(this) { result ->
            when (result) {
                is LoginResult.Idle -> {
                    binding.btnMasuk.isEnabled = true
                }
                is LoginResult.Loading -> {
                    binding.btnMasuk.isEnabled = false
                    Toast.makeText(this, "Memverifikasi akun...", Toast.LENGTH_SHORT).show()
                }
                is LoginResult.Success -> {
                    binding.btnMasuk.isEnabled = true
                    Toast.makeText(this, result.message, Toast.LENGTH_SHORT).show()

                    // Navigasi ke MainActivity
                    val intent = Intent(this, HomeActivity::class.java)
                    startActivity(intent)
                    finish()
                }
                is LoginResult.Error -> {
                    binding.btnMasuk.isEnabled = true
                    Toast.makeText(this, result.message, Toast.LENGTH_LONG).show()
                }
            }
        }
    }
}