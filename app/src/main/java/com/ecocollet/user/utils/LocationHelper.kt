package com.ecocollet.user.utils

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Geocoder
import android.location.Location
import androidx.core.app.ActivityCompat
import com.google.android.gms.location.FusedLocationProviderClient
import com.google.android.gms.location.LocationServices
import java.util.Locale

class LocationHelper(private val context: Context) {

    private val fusedLocationClient: FusedLocationProviderClient =
        LocationServices.getFusedLocationProviderClient(context)

    @SuppressLint("MissingPermission")
    fun getCurrentLocation(onSuccess: (Location) -> Unit, onFailure: (Exception) -> Unit) {
        if (hasLocationPermission()) {
            fusedLocationClient.lastLocation
                .addOnSuccessListener { location: Location? ->
                    if (location != null && location.latitude != 0.0 && location.longitude != 0.0) {
                        onSuccess(location)
                    } else {
                        onFailure(Exception("Ubicación no disponible. Asegúrate de tener el GPS activado."))
                    }
                }
                .addOnFailureListener { exception ->
                    onFailure(exception)
                }
        } else {
            onFailure(Exception("Permisos de ubicación no concedidos"))
        }
    }

    // MÉTODO NUEVO Y MEJORADO: Obtiene información detallada incluyendo distrito, provincia y región
    fun getDetailedAddressFromLocation(latitude: Double, longitude: Double): Map<String, String> {
        return try {
            val geocoder = Geocoder(context, Locale("es", "PE")) // Especificamos español y Perú
            val addresses = geocoder.getFromLocation(latitude, longitude, 1)

            if (addresses?.isNotEmpty() == true) {
                val address = addresses[0]

                // Extraer información específica para Perú
                val district = extractDistrict(address)
                val province = extractProvince(address)
                val region = extractRegion(address)
                val fullAddress = buildFullAddress(address)

                mapOf(
                    "address" to fullAddress,
                    "district" to district,
                    "province" to province,
                    "region" to region,
                    "latitude" to latitude.toString(),
                    "longitude" to longitude.toString()
                )
            } else {
                mapOf(
                    "address" to "Ubicación: $latitude, $longitude",
                    "district" to "",
                    "province" to "",
                    "region" to "",
                    "latitude" to latitude.toString(),
                    "longitude" to longitude.toString()
                )
            }
        } catch (e: Exception) {
            mapOf(
                "address" to "Error obteniendo dirección: ${e.message}",
                "district" to "",
                "province" to "",
                "region" to "",
                "latitude" to latitude.toString(),
                "longitude" to longitude.toString()
            )
        }
    }

    // Métodos auxiliares para extraer información específica de direcciones peruanas
    private fun extractDistrict(address: android.location.Address): String {
        // En Perú, el distrito suele estar en subLocality o locality
        return address.subLocality ?: address.locality ?: ""
    }

    private fun extractProvince(address: android.location.Address): String {
        // En Perú, la provincia suele estar en adminArea
        return address.adminArea ?: ""
    }

    private fun extractRegion(address: android.location.Address): String {
        // En Perú, la región/departamento puede estar en adminArea o lo inferimos
        val adminArea = address.adminArea ?: ""

        // Si el adminArea contiene "Provincia de" o similar, extraemos la región
        return if (adminArea.contains("Provincia de")) {
            adminArea.replace("Provincia de", "").trim()
        } else {
            adminArea
        }
    }

    private fun buildFullAddress(address: android.location.Address): String {
        return buildString {
            // Calle y número
            if (!address.thoroughfare.isNullOrEmpty()) {
                append(address.thoroughfare)
            }
            if (!address.subThoroughfare.isNullOrEmpty()) {
                append(" ${address.subThoroughfare}")
            }

            // Localidad/Urbanización
            if (!address.featureName.isNullOrEmpty() && address.featureName != address.thoroughfare) {
                if (isNotEmpty()) append(", ")
                append(address.featureName)
            }

            // Distrito
            val district = extractDistrict(address)
            if (district.isNotEmpty()) {
                if (isNotEmpty()) append(", ")
                append(district)
            }

            // Provincia
            val province = extractProvince(address)
            if (province.isNotEmpty() && province != district) {
                if (isNotEmpty()) append(", ")
                append(province)
            }

            // Si no se pudo construir una dirección, usar coordenadas
            if (isEmpty()) {
                append("Ubicación: ${address.latitude}, ${address.longitude}")
            }
        }.trim()
    }

    // Método anterior mantenido para compatibilidad
    fun getAddressFromLocation(latitude: Double, longitude: Double): String {
        val detailedInfo = getDetailedAddressFromLocation(latitude, longitude)
        return detailedInfo["address"] ?: "Ubicación no encontrada"
    }

    private fun hasLocationPermission(): Boolean {
        return ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED && ActivityCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
    }
}