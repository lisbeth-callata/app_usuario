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

    // MÉTODO MEJORADO: Obtiene información detallada con mejor extracción de distrito
    fun getDetailedAddressFromLocation(latitude: Double, longitude: Double): Map<String, String> {
        return try {
            val geocoder = Geocoder(context, Locale("es", "PE"))
            val addresses = geocoder.getFromLocation(latitude, longitude, 3) // Pedir más resultados para mejor precisión

            if (addresses?.isNotEmpty() == true) {
                // Usar el primer resultado como principal
                val address = addresses[0]

                // MEJORA: Buscar en todos los resultados para encontrar el mejor distrito
                val bestDistrict = findBestDistrict(addresses)
                val province = extractProvince(address)
                val region = extractRegion(address)
                val fullAddress = buildFullAddress(address)

                mapOf(
                    "address" to fullAddress,
                    "district" to bestDistrict,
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

    // NUEVO MÉTODO MEJORADO: Busca el mejor distrito entre múltiples resultados
    private fun findBestDistrict(addresses: List<android.location.Address>): String {
        // Lista de distritos conocidos de Lima para validación
        val limaDistricts = listOf(
            "Ancón", "Ate", "Barranco", "Breña", "Carabayllo", "Chaclacayo", "Chorrillos",
            "Cieneguilla", "Comas", "El Agustino", "Independencia", "Jesús María",
            "La Molina", "La Victoria", "Lima", "Lince", "Los Olivos", "Lurigancho",
            "Lurín", "Magdalena del Mar", "Miraflores", "Pachacámac", "Pucusana",
            "Pueblo Libre", "Puente Piedra", "Punta Hermosa", "Punta Negra",
            "Rímac", "San Bartolo", "San Borja", "San Isidro", "San Juan de Lurigancho",
            "San Juan de Miraflores", "San Luis", "San Martín de Porres", "San Miguel",
            "Santa Anita", "Santa María del Mar", "Santa Rosa", "Santiago de Surco",
            "Surquillo", "Villa El Salvador", "Villa María del Triunfo"
        )

        for (address in addresses) {
            // Primero buscar en subLocality (donde suele estar el distrito)
            address.subLocality?.let { subLocality ->
                if (limaDistricts.any { district ->
                        subLocality.contains(district, ignoreCase = true)
                    }) {
                    return subLocality
                }
            }

            // Buscar en locality
            address.locality?.let { locality ->
                if (limaDistricts.any { district ->
                        locality.contains(district, ignoreCase = true)
                    }) {
                    return locality
                }
            }

            // Buscar en adminArea (a veces contiene "Provincia de Lima - Distrito de X")
            address.adminArea?.let { adminArea ->
                val districtMatch = limaDistricts.firstOrNull { district ->
                    adminArea.contains(district, ignoreCase = true)
                }
                if (districtMatch != null) {
                    return districtMatch
                }
            }

            // Si no encontramos un distrito conocido, usar subLocality o locality
            if (!address.subLocality.isNullOrEmpty()) {
                return address.subLocality
            }
            if (!address.locality.isNullOrEmpty()) {
                return address.locality
            }
        }

        return "Distrito no identificado"
    }

    private fun extractProvince(address: android.location.Address): String {
        return when {
            address.adminArea?.contains("Provincia de") == true -> {
                address.adminArea.replace("Provincia de", "").trim()
            }
            address.adminArea?.contains("Lima") == true -> "Lima"
            !address.adminArea.isNullOrEmpty() -> address.adminArea
            else -> "Provincia no identificada"
        }
    }

    private fun extractRegion(address: android.location.Address): String {
        return when {
            address.adminArea?.contains("Lima") == true -> "Lima"
            address.countryName == "Perú" -> "Lima" // Por defecto para Perú
            !address.countryName.isNullOrEmpty() -> address.countryName
            else -> "Región no identificada"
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