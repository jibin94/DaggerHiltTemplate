package com.jibin.daggerhilttemplate

import android.os.Bundle
import android.view.View
import android.widget.Toast
import androidx.activity.viewModels
import androidx.appcompat.app.AppCompatActivity
import androidx.databinding.DataBindingUtil
import androidx.lifecycle.lifecycleScope
import androidx.recyclerview.widget.LinearLayoutManager
import com.jibin.daggerhilttemplate.databinding.ActivityMainBinding
import com.jibin.daggerhilttemplate.presentation.ui.ProductViewModel
import com.jibin.daggerhilttemplate.presentation.adapter.ProductAdapter
import com.jibin.daggerhilttemplate.utils.NetworkUtils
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
    }
    
    private fun setupRecyclerView() {
        adapter = ProductAdapter()
        binding.recyclerView.layoutManager = LinearLayoutManager(this)
        binding.recyclerView.adapter = adapter
    }
    
    private fun observeProducts() {
        lifecycleScope.launch {
            adapter.loadStateFlow.collectLatest { loadStates ->
                val isLoading = loadStates.refresh is androidx.paging.LoadState.Loading
                binding.progressBar.visibility = if (isLoading) View.VISIBLE else View.GONE
                
                if (loadStates.refresh is androidx.paging.LoadState.NotLoading && adapter.itemCount == 0) {
                    binding.noDataText.visibility = View.VISIBLE
                } else {
                    binding.noDataText.visibility = View.GONE
                }
            }
        }
        
        lifecycleScope.launch {
            viewModel.products.collectLatest { pagingData ->
                adapter.submitData(pagingData)
            }
        }
        
        lifecycleScope.launch {
            viewModel.refreshState.collectLatest { resource ->
                when (resource) {
                    is Resource.Error -> {
                        if (!NetworkUtils.isNetworkAvailable(this@MainActivity)) {
                            Toast.makeText(this@MainActivity, "No internet connection", Toast.LENGTH_SHORT).show()
                        }
                        binding.progressBar.visibility = View.GONE
                        if (adapter.itemCount == 0) {
                            binding.noDataText.visibility = View.VISIBLE
                        }
                    }
                    else -> {}
                }
            }
        }
    }
}