package com.ecocollet.user.ui.requests

import android.content.Intent
import androidx.appcompat.app.AppCompatActivity
import android.os.Bundle
import android.widget.Toast
import androidx.lifecycle.ViewModelProvider
import androidx.recyclerview.widget.LinearLayoutManager
import com.ecocollet.user.databinding.ActivityRequestsBinding
import com.ecocollet.user.ui.login.LoginViewModel
import com.ecocollet.user.utils.AuthManager

class RequestsActivity : AppCompatActivity() {

    private lateinit var binding: ActivityRequestsBinding
    private lateinit var viewModel: RequestsViewModel
    private lateinit var authManager: AuthManager
    private lateinit var adapter: RequestAdapter

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = ActivityRequestsBinding.inflate(layoutInflater)
        setContentView(binding.root)

        authManager = AuthManager(this)
        viewModel = ViewModelProvider(this)[RequestsViewModel::class.java]

        setupRecyclerView()
        setupObservers()
        setupListeners()

        loadRequests()
    }

    private fun setupRecyclerView() {
        adapter = RequestAdapter()
        adapter.onItemClick = { request ->
            val intent = Intent(this, RequestDetailActivity::class.java)
            intent.putExtra("REQUEST", request) // Ahora funciona con Parcelable
            startActivity(intent)
        }
        binding.rvRequests.layoutManager = LinearLayoutManager(this)
        binding.rvRequests.adapter = adapter
    }

    private fun setupObservers() {
        viewModel.requests.observe(this) { requests ->
            adapter.updateRequests(requests)
            binding.swipeRefreshLayout.isRefreshing = false
        }

        viewModel.isLoading.observe(this) { isLoading ->
            binding.swipeRefreshLayout.isRefreshing = isLoading
        }

        viewModel.errorMessage.observe(this) { error ->
            error?.let {
                Toast.makeText(this, it, Toast.LENGTH_SHORT).show()
                binding.swipeRefreshLayout.isRefreshing = false
            }
        }
    }

    private fun setupListeners() {
        binding.swipeRefreshLayout.setOnRefreshListener {
            loadRequests()
        }

        binding.fabAddRequest.setOnClickListener {
            startActivity(Intent(this, NewRequestActivity::class.java))
        }

        binding.toolbar.setNavigationOnClickListener {
            finish()
        }
    }

    private fun loadRequests() {
        val userId = authManager.getUserId()
        if (userId != -1L) {
            viewModel.loadRequests(userId)
        } else {
            Toast.makeText(this, "Error: Usuario no identificado", Toast.LENGTH_SHORT).show()
        }
    }
}