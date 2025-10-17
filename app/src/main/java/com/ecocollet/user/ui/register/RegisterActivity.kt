package com.ecocollet.user.ui.register

import android.content.Intent
import android.os.Bundle
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.core.widget.addTextChangedListener
import androidx.lifecycle.ViewModelProvider
import com.ecocollet.user.databinding.ActivityRegisterBinding
import com.ecocollet.user.model.User
import com.ecocollet.user.ui.login.LoginActivity
import com.ecocollet.user.R
import com.google.android.material.snackbar.Snackbar
import java.util.regex.Pattern

class RegisterActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRegisterBinding
    private lateinit var viewModel: RegisterViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRegisterBinding.inflate(layoutInflater)
        setContentView(binding.root)

        viewModel = ViewModelProvider(this)[RegisterViewModel::class.java]

        setupUI()
        setupObservers()
        setupListeners()
        setupTextWatchers()
    }

    private fun setupUI() {
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        binding.root.startAnimation(fadeIn)
    }

    private fun setupObservers() {
        viewModel.registerResult.observe(this) { result ->
            hideLoading()
            binding.btnRegister.isEnabled = true

            if (result.success) {
                showSuccess("¡Cuenta creada exitosamente!")

                // Espera 1.5 segundos antes de navegar para que se vea el mensaje
                binding.root.postDelayed({
                    navigateToLogin()
                }, 1500)
            }
            else {
                showError(result.message ?: "Error desconocido")
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            if (isLoading) showLoading() else hideLoading()
        }
    }

    private fun setupListeners() {
        binding.btnRegister.setOnClickListener {
            val user = createUserFromInputs()
            if (validateInputs(user)) {
                viewModel.register(user)
            }
        }

        binding.tvLogin.setOnClickListener {
            navigateToLogin()
        }
    }

    private fun setupTextWatchers() {
        listOf(
            binding.etName,
            binding.etLastname,
            binding.etUsername,
            binding.etEmail,
            binding.etPhone,
            binding.etPassword,
            binding.etConfirmPassword
        ).forEach { editText ->
            editText.addTextChangedListener { validateFields() }
        }
    }

    private fun validateFields() {
        val user = createUserFromInputs()
        binding.btnRegister.isEnabled = areFieldsFilled(user)
    }

    private fun createUserFromInputs(): User {
        return User(
            name = binding.etName.text.toString().trim(),
            lastname = binding.etLastname.text.toString().trim(),
            username = binding.etUsername.text.toString().trim(),
            email = binding.etEmail.text.toString().trim(),
            phone = binding.etPhone.text.toString().trim(),
            password = binding.etPassword.text.toString().trim()
        )
    }

    private fun areFieldsFilled(user: User): Boolean {
        return user.name.isNotEmpty() &&
                user.lastname.isNotEmpty() &&
                user.username.isNotEmpty() &&
                user.email.isNotEmpty() &&
                user.phone.isNotEmpty() &&
                user.password.isNotEmpty() &&
                binding.etConfirmPassword.text.toString().isNotEmpty()
    }

    private fun validateInputs(user: User): Boolean {
        return when {
            user.name.isEmpty() -> {
                binding.etName.error = "Ingrese su nombre"
                binding.etName.requestFocus()
                false
            }
            user.lastname.isEmpty() -> {
                binding.etLastname.error = "Ingrese su apellido"
                binding.etLastname.requestFocus()
                false
            }
            user.username.isEmpty() -> {
                binding.etUsername.error = "Ingrese un nombre de usuario"
                binding.etUsername.requestFocus()
                false
            }
            user.username.length < 3 -> {
                binding.etUsername.error = "El usuario debe tener al menos 3 caracteres"
                binding.etUsername.requestFocus()
                false
            }
            user.email.isEmpty() -> {
                binding.etEmail.error = "Ingrese su email"
                binding.etEmail.requestFocus()
                false
            }
            !isValidEmail(user.email) -> {
                binding.etEmail.error = "Ingrese un email válido"
                binding.etEmail.requestFocus()
                false
            }
            user.phone.isEmpty() -> {
                binding.etPhone.error = "Ingrese su teléfono"
                binding.etPhone.requestFocus()
                false
            }
            !isValidPhone(user.phone) -> {
                binding.etPhone.error = "Ingrese un teléfono válido"
                binding.etPhone.requestFocus()
                false
            }
            user.password.isEmpty() -> {
                binding.etPassword.error = "Ingrese su contraseña"
                binding.etPassword.requestFocus()
                false
            }
            user.password.length < 6 -> {
                binding.etPassword.error = "La contraseña debe tener al menos 6 caracteres"
                binding.etPassword.requestFocus()
                false
            }
            binding.etConfirmPassword.text.toString() != user.password -> {
                binding.etConfirmPassword.error = "Las contraseñas no coinciden"
                binding.etConfirmPassword.requestFocus()
                false
            }
            else -> true
        }
    }

    private fun isValidEmail(email: String): Boolean {
        val emailPattern = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@(.+)\$",
            Pattern.CASE_INSENSITIVE
        )
        return emailPattern.matcher(email).matches()
    }

    private fun isValidPhone(phone: String): Boolean {
        return phone.length >= 9 && phone.all { it.isDigit() }
    }

    private fun showLoading() {
        binding.progressBar.visibility = View.VISIBLE
        binding.btnRegister.isEnabled = false
    }

    private fun hideLoading() {
        binding.progressBar.visibility = View.GONE
    }

    private fun showError(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_LONG)
            .setBackgroundTint(resources.getColor(android.R.color.holo_red_dark, theme))
            .show()
    }

    private fun showSuccess(message: String) {
        Snackbar.make(binding.root, message, Snackbar.LENGTH_SHORT)
            .setBackgroundTint(resources.getColor(R.color.green_primary, theme))
            .show()
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TOP or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
        finish()
    }

    override fun onBackPressed() {
        super.onBackPressed()
        overridePendingTransition(android.R.anim.fade_in, android.R.anim.fade_out)
    }
}