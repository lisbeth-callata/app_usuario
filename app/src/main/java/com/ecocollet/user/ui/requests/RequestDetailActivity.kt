package com.ecocollet.user.ui.requests
import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import com.ecocollet.user.databinding.ActivityRequestDetailBinding
import com.ecocollet.user.model.CollectionRequest

class RequestDetailActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRequestDetailBinding

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestDetailBinding.inflate(layoutInflater)
        setContentView(binding.root)

        setupToolbar()
        loadRequestData()
    }

    private fun setupToolbar() {
        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadRequestData() {
        val request = intent.getParcelableExtra<CollectionRequest>("REQUEST")
        request?.let {
            populateRequestData(it)
        }
    }


    private fun populateRequestData(request: CollectionRequest) {
        binding.tvRequestCode.text = request.code
        binding.tvMaterial.text = request.material
        binding.tvDescription.text = request.description
        binding.tvStatus.text = getStatusText(request.status)
        binding.tvWeight.text = if (request.weight != null) "${request.weight} kg" else "Pendiente"
        binding.tvCreatedAt.text = formatDate(request.createdAt)
        binding.tvAddress.text = request.address ?: "No especificada"
        binding.tvLatitude.text = request.latitude?.toString() ?: "No disponible"
        binding.tvLongitude.text = request.longitude?.toString() ?: "No disponible"

        // Cambiar color según estado
        when (request.status) {
            "PENDING" -> binding.tvStatus.setBackgroundResource(com.ecocollet.user.R.drawable.bg_status_pending)
            "COLLECTED" -> binding.tvStatus.setBackgroundResource(com.ecocollet.user.R.drawable.bg_status_collected)
            "SCHEDULED" -> binding.tvStatus.setBackgroundResource(com.ecocollet.user.R.drawable.bg_status_scheduled)
            "CANCELLED" -> binding.tvStatus.setBackgroundResource(com.ecocollet.user.R.drawable.bg_status_cancelled)
        }
    }

    private fun getStatusText(status: String): String {
        return when (status) {
            "PENDING" -> "Pendiente"
            "COLLECTED" -> "Recolectado"
            "SCHEDULED" -> "Programado"
            "CANCELLED" -> "Cancelado"
            else -> status
        }
    }

    private fun formatDate(dateString: String): String {
        return try {
            dateString.substring(0, 10) // Mostrar solo la fecha (YYYY-MM-DD)
        } catch (e: Exception) {
            dateString
        }
    }
}