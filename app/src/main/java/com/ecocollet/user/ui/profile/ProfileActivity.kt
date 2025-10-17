package com.ecocollet.user.ui.profile

import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import com.ecocollet.user.databinding.ActivityProfileBinding
import com.ecocollet.user.model.ProfileData
import com.ecocollet.user.utils.AuthManager

class ProfileActivity : AppCompatActivity() {

    private lateinit var binding: ActivityProfileBinding
    private lateinit var viewModel: ProfileViewModel
    private lateinit var authManager: AuthManager

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityProfileBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)
        viewModel = ViewModelProvider(this)[ProfileViewModel::class.java]

        setupToolbar()
        setupObservers()
        loadProfileData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish() // Cierra la actividad al presionar back
        }
    }

    private fun setupObservers() {
        viewModel.profileData.observe(this) { profile ->
            profile?.let {
                updateUI(it)
            }
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
            if (isLoading) {
                binding.tvEnvironmentalImpact.text = "Cargando datos..."
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                // Mostrar datos locales si hay error
                showLocalData()
            }
        }
    }

    private fun updateUI(profile: ProfileData) {
        // Nombre completo
        val fullName = "${profile.name} ${profile.lastname}".trim()
        binding.tvUserName.text = fullName

        // Información de contacto
        binding.tvUserEmail.text = profile.email
        binding.tvUserPhone.text = profile.phone
        binding.tvUserRole.text = profile.role

        // Estadísticas
        binding.tvTotalRequests.text = profile.totalRequests.toString()
        binding.tvTotalWeight.text = String.format("%.1f", profile.totalWeight)

        // Impacto ambiental
        val impact = calculateEnvironmentalImpact(profile.totalWeight)
        binding.tvEnvironmentalImpact.text = impact

        // Ocultar loading
        binding.progressBar.visibility = View.GONE
    }

    private fun showLocalData() {
        // Mostrar datos guardados localmente si la API falla
        val fullName = authManager.getUserFullName()
        if (fullName.isNotEmpty()) {
            binding.tvUserName.text = fullName
        }

        authManager.getUserEmail()?.let {
            binding.tvUserEmail.text = it
        }

        authManager.getPhone()?.let {
            binding.tvUserPhone.text = it
        }

        authManager.getUserRole()?.let {
            binding.tvUserRole.text = it
        }

        binding.progressBar.visibility = View.GONE
    }

    private fun calculateEnvironmentalImpact(weight: Double): String {
        // Cálculos de impacto ambiental
        val treesSaved = weight * 0.02 // 50kg salva aproximadamente 1 árbol
        val co2Reduced = weight * 1.5 // kg de CO2 reducido
        val waterSaved = weight * 100 // litros de agua ahorrados

        return "Has ahorrado ${"%.1f".format(co2Reduced)} kg de CO₂, " +
                "${"%.1f".format(waterSaved)}L de agua y " +
                "salvado ${"%.1f".format(treesSaved)} árboles"
    }

    private fun loadProfileData() {
        val userId = authManager.getUserId()
        if (userId != -1L) {
            viewModel.loadProfile(userId)
        } else {
            Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show()
            showLocalData()
        }
    }
}