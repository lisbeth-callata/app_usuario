package com.ecocollet.user.ui.requests

import android.content.Intent
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.util.Log
import android.widget.Toast
import androidx.core.app.ActivityCompat
import androidx.core.content.ContextCompat
import com.ecocollet.user.R
import com.ecocollet.user.databinding.ActivityMapPickerBinding
import com.ecocollet.user.utils.LocationHelper
import com.google.android.gms.common.ConnectionResult
import com.google.android.gms.common.GoogleApiAvailability
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.GoogleMap
import com.google.android.gms.maps.OnMapReadyCallback
import com.google.android.gms.maps.SupportMapFragment
import com.google.android.gms.maps.model.LatLng
import com.google.android.gms.maps.model.Marker
import com.google.android.gms.maps.model.MarkerOptions
import java.util.Locale

class MapPickerActivity : AppCompatActivity(), OnMapReadyCallback, GoogleMap.OnMarkerDragListener {

    private lateinit var binding: ActivityMapPickerBinding
    private lateinit var googleMap: GoogleMap
    private var marker: Marker? = null
    private lateinit var fusedLocationClient: FusedLocationProviderClient
    private val LOCATION_PERMISSION_REQUEST_CODE = 1001

    // Variables para almacenar la información geográfica
    private var selectedDistrict: String = ""
    private var selectedProvince: String = ""
    private var selectedRegion: String = ""
    private var selectedAddress: String = ""


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityMapPickerBinding.inflate(layoutInflater)
        setContentView(binding.root)

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this)

        setupToolbar()
        if (checkGooglePlayServices()) {
            setupMap()
        } else {
            Toast.makeText(this, "Google Play Services requeridos", Toast.LENGTH_LONG).show()
            finish()
        }

        setupListeners()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener { finish() }
    }

    private fun checkGooglePlayServices(): Boolean {
        val googleApiAvailability = GoogleApiAvailability.getInstance()
        val resultCode = googleApiAvailability.isGooglePlayServicesAvailable(this)
        return if (resultCode != ConnectionResult.SUCCESS) {
            if (googleApiAvailability.isUserResolvableError(resultCode)) {
                googleApiAvailability.getErrorDialog(this, resultCode, 9000)?.show()
            } else {
                Toast.makeText(this, "Google Play Services no disponibles", Toast.LENGTH_LONG).show()
            }
            false
        } else {
            true
        }
    }

    private fun setupMap() {
        val mapFragment = supportFragmentManager
            .findFragmentById(R.id.map) as? SupportMapFragment
        mapFragment?.getMapAsync(this) ?: run {
            Toast.makeText(this, "Error al cargar el mapa", Toast.LENGTH_SHORT).show()
            finish()
        }
    }

    override fun onMapReady(map: GoogleMap) {
        googleMap = map
        googleMap.uiSettings.isZoomControlsEnabled = true
        googleMap.uiSettings.isMyLocationButtonEnabled = true
        googleMap.setOnMarkerDragListener(this)

        // Configurar click listener en el mapa
        googleMap.setOnMapClickListener { location ->
            addMarker(location)
        }

        // Solicitar permisos de ubicación
        if (checkLocationPermission()) {
            enableMyLocation()
            getCurrentLocation()
        } else {
            // Centrar en ubicación default (Lima) si no hay permisos
            val defaultLocation = LatLng(-12.0464, -77.0428)
            googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))
            addMarker(defaultLocation)
        }
    }

    private fun checkLocationPermission(): Boolean {
        return ContextCompat.checkSelfPermission(
            this,
            android.Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }

    private fun enableMyLocation() {
        if (checkLocationPermission()) {
            googleMap.isMyLocationEnabled = true
        } else {
            requestLocationPermission()
        }
    }

    private fun requestLocationPermission() {
        ActivityCompat.requestPermissions(
            this,
            arrayOf(
                android.Manifest.permission.ACCESS_FINE_LOCATION,
                android.Manifest.permission.ACCESS_COARSE_LOCATION
            ),
            LOCATION_PERMISSION_REQUEST_CODE
        )
    }

    override fun onRequestPermissionsResult(
        requestCode: Int,
        permissions: Array<out String>,
        grantResults: IntArray
    ) {
        super.onRequestPermissionsResult(requestCode, permissions, grantResults)
        if (requestCode == LOCATION_PERMISSION_REQUEST_CODE) {
            if (grantResults.isNotEmpty() && grantResults[0] == PackageManager.PERMISSION_GRANTED) {
                enableMyLocation()
                getCurrentLocation()
            } else {
                Toast.makeText(this, "Permisos de ubicación denegados", Toast.LENGTH_SHORT).show()
            }
        }
    }

    private fun getCurrentLocation() {
        if (checkLocationPermission()) {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    location?.let {
                        val currentLatLng = LatLng(it.latitude, it.longitude)
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(currentLatLng, 15f))
                        addMarker(currentLatLng)
                    } ?: run {
                        // Si no se puede obtener la ubicación actual, usar ubicación default
                        val defaultLocation = LatLng(-12.0464, -77.0428)
                        googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))
                        addMarker(defaultLocation)
                        Toast.makeText(this, "No se pudo obtener la ubicación actual", Toast.LENGTH_SHORT).show()
                    }
                }
                .addOnFailureListener { e ->
                    Log.e("MapPickerActivity", "Error getting location: ${e.message}")
                    val defaultLocation = LatLng(-12.0464, -77.0428)
                    googleMap.moveCamera(CameraUpdateFactory.newLatLngZoom(defaultLocation, 12f))
                    addMarker(defaultLocation)
                }
        }
    }

    private fun addMarker(location: LatLng) {
        marker?.remove()
        marker = googleMap.addMarker(
            MarkerOptions()
                .position(location)
                .draggable(true)
                .title("Arrastra para ajustar")
        )
        marker?.showInfoWindow()
        updateAddressAndLocationInfo(location)
    }

    override fun onMarkerDragStart(marker: Marker) {}

    override fun onMarkerDrag(marker: Marker) {}

    override fun onMarkerDragEnd(marker: Marker) {
        updateAddressAndLocationInfo(marker.position)
    }

    private fun updateAddressAndLocationInfo(location: LatLng) {
        try {
            val locationHelper = LocationHelper(this)
            val addressInfo = locationHelper.getDetailedAddressFromLocation(
                location.latitude,
                location.longitude
            )

            selectedDistrict = addressInfo["district"] ?: ""
            selectedProvince = addressInfo["province"] ?: ""
            selectedRegion = addressInfo["region"] ?: ""
            selectedAddress = addressInfo["address"] ?: ""

            binding.tvAddress.text = buildString {
                append("📍 Dirección automática: \"${addressInfo["address"]}\"\n\n")
                append("🗺️ Información geográfica:\n")
                append("• Distrito: ${selectedDistrict.ifEmpty { "No identificado" }}\n")
                append("• Provincia: ${selectedProvince.ifEmpty { "No identificada" }}\n")
                append("• Región: ${selectedRegion.ifEmpty { "No identificada" }}\n")
                append("• Latitud: ${location.latitude}\n")
                append("• Longitud: ${location.longitude}")
            }
        } catch (e: Exception) {
            Log.e("MapPickerActivity", "Error getting address: ${e.message}")
            selectedAddress = "Ubicación: ${location.latitude}, ${location.longitude}"
            binding.tvAddress.text = selectedAddress
        }
    }

    private fun setupListeners() {
        binding.btnConfirmLocation.setOnClickListener {
            marker?.position?.let { location ->
                val resultIntent = Intent()
                resultIntent.putExtra("latitude", location.latitude)
                resultIntent.putExtra("longitude", location.longitude)
                resultIntent.putExtra("address", selectedAddress)
                resultIntent.putExtra("district", selectedDistrict)
                resultIntent.putExtra("province", selectedProvince)
                resultIntent.putExtra("region", selectedRegion)
                setResult(RESULT_OK, resultIntent)
                finish()
            } ?: run {
                Toast.makeText(this, "Selecciona una ubicación en el mapa", Toast.LENGTH_SHORT).show()
            }
        }

        // Botón para centrar en ubicación actual
        binding.btnMyLocation.setOnClickListener {
            getCurrentLocation()
        }
    }
}