package com.flibrary.kasirtoko.ui.history

import android.graphics.Color
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.databinding.FragmentHistoryBinding
import com.flibrary.kasirtoko.ui.common.OrderAdapter
import com.flibrary.kasirtoko.ui.common.OrderDetailActivity
import com.flibrary.kasirtoko.util.applySegmentTabStyle
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HistoryFragment : Fragment() {

    private var _binding: FragmentHistoryBinding? = null
    private val binding get() = requireNotNull(_binding) { "FragmentHistoryBinding is only valid between onCreateView and onDestroyView." }

    private val viewModel: HistoryViewModel by viewModels()
    private lateinit var orderAdapter: OrderAdapter

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentHistoryBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        setupObservers()
        updateFilterTabs(HistoryFilter.ALL)
        viewModel.loadHistory()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            viewModel.loadHistory()
        }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(
            showActions = false,
            onItemClick = { order ->
                startActivity(OrderDetailActivity.createIntent(requireContext(), order))
            }
        )
        binding.rvHistory.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = orderAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setColorSchemeResources(R.color.colorPrimary)
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadHistory()
        }
        binding.btnRetry.setOnClickListener {
            viewModel.loadHistory()
        }

        binding.tabHistoryAll.setOnClickListener { viewModel.setFilter(HistoryFilter.ALL) }
        binding.tabHistoryCompleted.setOnClickListener { viewModel.setFilter(HistoryFilter.COMPLETED) }
        binding.tabHistoryCancelled.setOnClickListener { viewModel.setFilter(HistoryFilter.CANCELLED) }
    }

    private fun setupObservers() {
        viewModel.filterCounts.observe(viewLifecycleOwner) { counts ->
            binding.tabHistoryAll.text = "Semua (${counts.all})"
            binding.tabHistoryCompleted.text = "Selesai (${counts.completed})"
            binding.tabHistoryCancelled.text = "Batal (${counts.cancelled})"
        }

        viewModel.activeFilter.observe(viewLifecycleOwner) { filter ->
            updateFilterTabs(filter)
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is HistoryUiState.Loading -> {
                    if (!binding.swipeRefresh.isRefreshing) {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    binding.llEmptyState.visibility = View.GONE
                }
                is HistoryUiState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    orderAdapter.submitList(state.orders)
                    if (state.orders.isEmpty()) {
                        binding.llEmptyState.visibility = View.VISIBLE
                        binding.tvEmptyMessage.text = getString(R.string.tidak_ada_riwayat)
                    } else {
                        binding.llEmptyState.visibility = View.GONE
                    }
                }
                is HistoryUiState.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.tvEmptyMessage.text = state.message
                }
            }
        }
    }

    private fun updateFilterTabs(selected: HistoryFilter) {
        val primary = ContextCompat.getColor(requireContext(), R.color.colorPrimary)
        val green = Color.parseColor("#2E7D32")
        val red = Color.parseColor("#D32F2F")

        binding.tabHistoryAll.applySegmentTabStyle(selected == HistoryFilter.ALL, primary)
        binding.tabHistoryCompleted.applySegmentTabStyle(selected == HistoryFilter.COMPLETED, green)
        binding.tabHistoryCancelled.applySegmentTabStyle(selected == HistoryFilter.CANCELLED, red)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
