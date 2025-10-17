package com.ecocollet.user.ui.requests

import android.icu.text.SimpleDateFormat
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.view.animation.AnimationUtils
import android.widget.TextView
import androidx.core.content.ContextCompat
import androidx.recyclerview.widget.RecyclerView
import com.ecocollet.user.R
import com.ecocollet.user.model.CollectionRequest
import java.util.Date
import java.util.Locale

class RequestAdapter(private var requests: List<CollectionRequest> = emptyList()) :
    RecyclerView.Adapter<RequestAdapter.RequestViewHolder>() {

    var onItemClick: ((CollectionRequest) -> Unit)? = null

    class RequestViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvRequestCode: TextView = itemView.findViewById(R.id.tvRequestCode)
        val tvRequestStatus: TextView = itemView.findViewById(R.id.tvRequestStatus)
        val tvMaterial: TextView = itemView.findViewById(R.id.tvMaterial)
        val tvDescription: TextView = itemView.findViewById(R.id.tvDescription)
        val tvCreatedAt: TextView = itemView.findViewById(R.id.tvCreatedAt)
        val tvWeight: TextView = itemView.findViewById(R.id.tvWeight)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): RequestViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_request, parent, false)
        return RequestViewHolder(view)
    }
    override fun onBindViewHolder(holder: RequestViewHolder, position: Int) {
        val request = requests[position]

        with(holder) {
            tvRequestCode.text = request.code
            tvMaterial.text = request.material
            tvDescription.text = request.description ?: "Sin descripción"
            tvCreatedAt.text = formatDate(request.createdAt)

            tvWeight.text = if (request.weight != null) {
                "${request.weight} kg"
            } else {
                "Pendiente"
            }

            // Configurar estado
            val (statusText, backgroundRes) = getStatusInfo(request.status)
            tvRequestStatus.text = statusText
            tvRequestStatus.background = ContextCompat.getDrawable(itemView.context, backgroundRes)

            itemView.setOnClickListener {
                onItemClick?.invoke(request)
            }

            // Animación de entrada
            itemView.animation = AnimationUtils.loadAnimation(itemView.context, R.anim.item_animation)
        }
    }

    private fun getStatusInfo(status: String): Pair<String, Int> {
        return when (status.uppercase()) {
            "PENDING" -> "PENDIENTE" to R.drawable.bg_status_pending
            "COLLECTED" -> "RECOLECTADO" to R.drawable.bg_status_collected
            "SCHEDULED" -> "PROGRAMADO" to R.drawable.bg_status_scheduled
            "CANCELLED" -> "CANCELADO" to R.drawable.bg_status_cancelled
            else -> status to R.drawable.bg_status_pending
        }
    }

    private fun formatDate(dateString: String): String {
        return try {
            val inputFormat = SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss.SSSSSS", Locale.getDefault())
            val outputFormat = SimpleDateFormat("dd MMM yyyy", Locale.getDefault())
            val date = inputFormat.parse(dateString)
            outputFormat.format(date ?: Date())
        } catch (e: Exception) {
            dateString.substring(0, 10) // Fallback: primeros 10 caracteres
        }
    }

    override fun getItemCount(): Int = requests.size

    fun updateRequests(newRequests: List<CollectionRequest>) {
        requests = newRequests
        notifyDataSetChanged()
    }
}