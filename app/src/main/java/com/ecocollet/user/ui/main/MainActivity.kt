package com.ecocollet.user.ui.main

import android.content.Intent
import android.os.Bundle
import android.view.Menu
import android.view.MenuItem
import android.view.View
import android.view.animation.AnimationUtils
import androidx.appcompat.app.AppCompatActivity
import androidx.lifecycle.ViewModelProvider
import com.ecocollet.user.databinding.ActivityMainBinding
import com.ecocollet.user.ui.login.LoginActivity
import com.ecocollet.user.ui.profile.ProfileActivity
import com.ecocollet.user.ui.requests.NewRequestActivity
import com.ecocollet.user.ui.requests.RequestsActivity
import com.ecocollet.user.R
import com.ecocollet.user.model.ProfileData
import com.ecocollet.user.utils.AuthManager
import com.google.android.material.dialog.MaterialAlertDialogBuilder

class MainActivity : AppCompatActivity() {

    private lateinit var binding: ActivityMainBinding
    private lateinit var authManager: AuthManager
    private lateinit var viewModel: MainViewModel

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMainBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)
        viewModel = ViewModelProvider(this)[MainViewModel::class.java]

        setupToolbar()
        setupUI()
        setupObservers()
        setupListeners()
        loadUserData()
    }

    private fun setupToolbar() {
        setSupportActionBar(binding.toolbar)
        binding.toolbar.setNavigationOnClickListener {
            // Aquí puedes agregar un drawer navigation si lo deseas
        }
    }

    private fun setupUI() {
        // Animaciones de entrada
        val fadeIn = AnimationUtils.loadAnimation(this, android.R.anim.fade_in)
        val slideUp = AnimationUtils.loadAnimation(this, android.R.anim.slide_in_left)

        binding.tvWelcome.startAnimation(fadeIn)
        binding.cardProfile.startAnimation(slideUp)
    }

    private fun setupObservers() {
        viewModel.profileData.observe(this) { profile ->
            profile?.let {
                updateUI(it)
            }
        }
    }

    private fun setupListeners() {
        // Módulo Perfil
        binding.cardProfile.setOnClickListener {
            navigateToProfile()
        }

        // Módulo Nueva Solicitud
        binding.cardNewRequest.setOnClickListener {
            navigateToNewRequest()
        }

        // Módulo Mis Solicitudes
        binding.cardMyRequests.setOnClickListener {
            navigateToMyRequests()
        }

        // Módulo Estadísticas
        binding.cardStats.setOnClickListener {
            showStats()
        }

        // FAB para acción rápida
        binding.fabQuickAction.setOnClickListener {
            navigateToNewRequest()
        }
    }

    private fun loadUserData() {
        val userId = authManager.getUserId()
        if (userId != -1L) {
            viewModel.loadUserProfile(userId)
        } else {
            // Usuario no autenticado, redirigir al login
            navigateToLogin()
        }
    }

    private fun updateUI(profile: ProfileData) {
        binding.tvWelcome.text = "Bienvenido, ${authManager.getUserFullName()}!"
        binding.tvUserRole.text = "Rol: ${profile.role}"
        binding.tvTotalRequests.text = profile.totalRequests.toString()
        binding.tvTotalWeight.text = String.format("%.1f", profile.totalWeight)
    }

    private fun navigateToProfile() {
        val intent = Intent(this, ProfileActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToNewRequest() {
        val intent = Intent(this, NewRequestActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToMyRequests() {
        val intent = Intent(this, RequestsActivity::class.java)
        startActivity(intent)
    }

    private fun navigateToLogin() {
        val intent = Intent(this, LoginActivity::class.java)
        intent.flags = Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
        startActivity(intent)
        finish()
    }

    private fun showStats() {
        // Aquí puedes implementar un diálogo o actividad de estadísticas
        MaterialAlertDialogBuilder(this)
            .setTitle("Estadísticas")
            .setMessage("Próximamente: Gráficos y estadísticas detalladas de tu contribución al reciclaje")
            .setPositiveButton("Entendido", null)
            .show()
    }

    override fun onCreateOptionsMenu(menu: Menu): Boolean {
        menuInflater.inflate(R.menu.menu_main, menu)
        return true
    }

    override fun onOptionsItemSelected(item: MenuItem): Boolean {
        return when (item.itemId) {
            R.id.action_profile -> {
                navigateToProfile()
                true
            }
            R.id.action_settings -> {
                // Navegar a configuración
                true
            }
            R.id.action_logout -> {
                showLogoutConfirmation()
                true
            }
            else -> super.onOptionsItemSelected(item)
        }
    }

    private fun showLogoutConfirmation() {
        MaterialAlertDialogBuilder(this)
            .setTitle("Cerrar Sesión")
            .setMessage("¿Estás seguro de que quieres cerrar sesión?")
            .setPositiveButton("Sí") { _, _ ->
                logout()
            }
            .setNegativeButton("Cancelar", null)
            .show()
    }

    private fun logout() {
        authManager.clearAuthData()
        navigateToLogin()
    }

    override fun onResume() {
        super.onResume()
        // Recargar datos cuando la actividad se reanude
        loadUserData()
    }
}