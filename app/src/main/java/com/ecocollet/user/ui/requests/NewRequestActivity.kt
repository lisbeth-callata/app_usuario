package com.ecocollet.user.ui.requests

import android.Manifest
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Bundle
import android.widget.ArrayAdapter
import android.widget.Toast
import androidx.appcompat.app.AppCompatActivity
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import androidx.lifecycle.ViewModelProvider
import com.ecocollet.user.databinding.ActivityNewRequestBinding
import com.ecocollet.user.utils.AuthManager
import com.ecocollet.user.utils.LocationHelper

class NewRequestActivity : AppCompatActivity() {

    private lateinit var binding: ActivityNewRequestBinding
    private lateinit var viewModel: NewRequestViewModel
    private lateinit var authManager: AuthManager
    private var selectedMaterial: String = ""

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityNewRequestBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)
        viewModel = ViewModelProvider(this)[NewRequestViewModel::class.java]

        setupMaterialSpinner()
        setupObservers()
        setupListeners()
    }

    private fun setupMaterialSpinner() {
        val materials = resources.getStringArray(com.ecocollet.user.R.array.material_options)
        val adapter = ArrayAdapter(this, android.R.layout.simple_dropdown_item_1line, materials)
        binding.actvMaterial.setAdapter(adapter)

        binding.actvMaterial.setOnItemClickListener { parent, view, position, id ->
            if (position > 0) { // Ignorar el primer item "Seleccionar material"
                selectedMaterial = parent.getItemAtPosition(position).toString()
            } else {
                selectedMaterial = ""
            }
        }
    }

    private fun setupObservers() {
        viewModel.isLoading.observe(this) { isLoading ->
            binding.progressBar.visibility = if (isLoading) android.view.View.VISIBLE else android.view.View.GONE
            binding.btnSubmitRequest.isEnabled = !isLoading
        }

        viewModel.successMessage.observe(this) { message ->
            message?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                finish() // Regresar a la pantalla anterior
            }
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun setupListeners() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }

        binding.btnGetLocation.setOnClickListener {
            requestLocationPermission()
        }

        binding.btnOpenMap.setOnClickListener {
            val intent = Intent(this, MapPickerActivity::class.java)
            startActivityForResult(intent, MAP_PICKER_REQUEST_CODE)
        }

        binding.btnSubmitRequest.setOnClickListener {
            val description = binding.etDescription.text.toString().trim()
            val address = binding.etAddress.text.toString().trim()

            // Convertir latitud y longitud a Double (pueden ser null)
            val latitude = binding.etLatitude.text.toString().toDoubleOrNull()
            val longitude = binding.etLongitude.text.toString().toDoubleOrNull()

            if (validateInputs(selectedMaterial, description)) {
                val userId = authManager.getUserId()
                if (userId != -1L) {
                    viewModel.createRequest(
                        material = selectedMaterial,
                        description = description,
                        latitude = latitude,
                        longitude = longitude,
                        address = address,
                        userId = userId
                    )
                } else {
                    Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun requestLocationPermission() {
        if (ContextCompat.checkSelfPermission(
                this,
                Manifest.permission.ACCESS_FINE_LOCATION
            ) != PackageManager.PERMISSION_GRANTED
        ) {
            ActivityCompat.requestPermissions(
                this,
                arrayOf(
                    Manifest.permission.ACCESS_FINE_LOCATION,
                    Manifest.permission.ACCESS_COARSE_LOCATION
                ),
                LOCATION_PERMISSION_REQUEST_CODE
            )
        } else {
            getCurrentLocation()
        }
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                getCurrentLocation()
            } else {
                Toast.makeText(this, "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun validateInputs(material: String, description: String): Boolean {
        if (material.isEmpty() || material == "Seleccionar material") {
            Toast.makeText(this, "Seleccione un material a reciclar", Toast.LENGTH_SHORT).show()
            return false
        }

        if (description.isEmpty()) {
            Toast.makeText(this, "Ingrese una descripción", Toast.LENGTH_SHORT).show()
            return false
        }

        return true
    }

    private fun getCurrentLocation() {
        binding.btnGetLocation.isEnabled = false
        Toast.makeText(this, "Obteniendo ubicación...", Toast.LENGTH_SHORT).show()

        val locationHelper = LocationHelper(this)
        try {
            locationHelper.getCurrentLocation(
                onSuccess = { location ->
                    val latitude = location.latitude
                    val longitude = location.longitude
                    val address = locationHelper.getAddressFromLocation(latitude, longitude)

                    runOnUiThread {
                        binding.etLatitude.setText(latitude.toString())
                        binding.etLongitude.setText(longitude.toString())
                        binding.etAddress.setText(address)
                        binding.btnGetLocation.isEnabled = true
                        Toast.makeText(this, "Ubicación obtenida", Toast.LENGTH_SHORT).show()
                    }
                },
                onFailure = { exception ->
                    runOnUiThread {
                        binding.btnGetLocation.isEnabled = true
                        Toast.makeText(this, "Error: ${exception.message}", Toast.LENGTH_LONG).show()
                    }
                }
            )
        } catch (e: SecurityException) {
            binding.btnGetLocation.isEnabled = true
            Toast.makeText(this, "Permisos de ubicación no concedidos", Toast.LENGTH_LONG).show()
        }
    }

    override fun onActivityResult(requestCode: Int, resultCode: Int, data: Intent?) {
        super.onActivityResult(requestCode, resultCode, data)
        if (requestCode == MAP_PICKER_REQUEST_CODE && resultCode == RESULT_OK) {
            data?.let {
                val latitude = it.getDoubleExtra("latitude", 0.0)
                val longitude = it.getDoubleExtra("longitude", 0.0)
                val address = it.getStringExtra("address") ?: ""

                binding.etLatitude.setText(latitude.toString())
                binding.etLongitude.setText(longitude.toString())
                binding.etAddress.setText(address)
            }
        }
    }

    companion object {
        private const val LOCATION_PERMISSION_REQUEST_CODE = 1001
        private const val MAP_PICKER_REQUEST_CODE = 1002
    }
}