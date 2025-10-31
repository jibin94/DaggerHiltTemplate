package com.jibin.daggerhilttemplate.presentation.ui

import android.os.Bundle
import android.view.View
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.jibin.daggerhilttemplate.R
import com.jibin.daggerhilttemplate.databinding.ActivityMainBinding
import com.jibin.daggerhilttemplate.presentation.adapter.ProductAdapter
import com.jibin.daggerhilttemplate.utils.Resource
import dagger.hilt.android.AndroidEntryPoint
import kotlinx.coroutines.flow.collectLatest
import kotlinx.coroutines.launch

@AndroidEntryPoint
class MainActivity : AppCompatActivity() {
    
    private val viewModel: ProductViewModel by viewModels()
    private lateinit var binding: ActivityMainBinding
    private lateinit var adapter: ProductAdapter
    
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        binding = DataBindingUtil.setContentView(this, R.layout.activity_main)
        
        setupRecyclerView()
        observeProducts()
        observeRefreshState()
    }
    
    private fun setupRecyclerView() {
        adapter = ProductAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }
    
    private fun observeProducts() {
        lifecycleScope.launch {
            adapter.loadStateFlow.collectLatest { loadStates ->
                binding.progressBar.visibility = if (loadStates.refresh is androidx.paging.LoadState.Loading) {
                    View.VISIBLE
                } else {
                    View.GONE
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.products.collectLatest { pagingData ->
                adapter.submitData(pagingData)
            }
        }
    }
    
    private fun observeRefreshState() {
        lifecycleScope.launch {
            viewModel.refreshState.collectLatest { resource ->
                when (resource) {
                    is Resource.Loading -> {
                        // Handle loading state if needed
                    }
                    is Resource.Error -> {
                        // Handle error state - could show snackbar or toast
                    }
                    is Resource.Success -> {
                        // Handle success state if needed
                    }
                    null -> {
                        // Initial state
                    }
                }
            }
        }
    }
}