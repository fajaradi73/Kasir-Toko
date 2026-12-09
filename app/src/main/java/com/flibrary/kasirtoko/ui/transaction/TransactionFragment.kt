package com.flibrary.kasirtoko.ui.transaction

import android.app.Activity
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.Toast
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.Order
import com.flibrary.kasirtoko.databinding.FragmentTransactionBinding
import com.flibrary.kasirtoko.ui.common.OrderAdapter
import com.flibrary.kasirtoko.ui.common.OrderDetailActivity
import com.flibrary.kasirtoko.util.applySegmentTabStyle
import com.flibrary.kasirtoko.util.showConfirmDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class TransactionFragment : Fragment() {

    private var _binding: FragmentTransactionBinding? = null
    private val binding get() = requireNotNull(_binding) { "FragmentTransactionBinding is only valid between onCreateView and onDestroyView." }

    private val viewModel: TransactionViewModel by viewModels()
    private lateinit var orderAdapter: OrderAdapter

    private val orderDetailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.loadProcessOrders()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentTransactionBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        setupObservers()
        updateFilterTabs(OrderTypeFilter.ALL)
        viewModel.loadProcessOrders()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            viewModel.loadProcessOrders()
        }
    }

    fun refreshOrders() {
        if (_binding != null) {
            viewModel.loadProcessOrders()
        }
    }

    private fun setupRecyclerView() {
        orderAdapter = OrderAdapter(
            showActions = true,
            onItemClick = { order ->
                orderDetailLauncher.launch(
                    OrderDetailActivity.createIntent(requireContext(), order)
                )
            },
            onCompleteClick = { order -> confirmComplete(order) },
            onCancelClick = { order -> confirmCancel(order) }
        )
        binding.rvOrders.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = orderAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setColorSchemeResources(R.color.colorPrimary)
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadProcessOrders()
        }
        binding.btnRetry.setOnClickListener {
            viewModel.loadProcessOrders()
        }

        binding.tabOrderAll.setOnClickListener { viewModel.setFilter(OrderTypeFilter.ALL) }
        binding.tabOrderDineIn.setOnClickListener { viewModel.setFilter(OrderTypeFilter.DINE_IN) }
        binding.tabOrderTakeaway.setOnClickListener { viewModel.setFilter(OrderTypeFilter.TAKEAWAY) }
        binding.tabOrderOjol.setOnClickListener { viewModel.setFilter(OrderTypeFilter.OJOL) }
    }

    private fun setupObservers() {
        viewModel.filterCounts.observe(viewLifecycleOwner) { counts ->
            binding.tabOrderAll.text = "Semua (${counts.all})"
            binding.tabOrderDineIn.text = "Dine In (${counts.dineIn})"
            binding.tabOrderTakeaway.text = "Takeaway (${counts.takeaway})"
            binding.tabOrderOjol.text = "Ojol (${counts.ojol})"
        }

        viewModel.activeFilter.observe(viewLifecycleOwner) { filter ->
            updateFilterTabs(filter)
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is OrdersUiState.Loading -> {
                    if (!binding.swipeRefresh.isRefreshing) {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    binding.llEmptyState.visibility = View.GONE
                }
                is OrdersUiState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    orderAdapter.submitList(state.orders)
                    if (state.orders.isEmpty()) {
                        binding.llEmptyState.visibility = View.VISIBLE
                        binding.tvEmptyMessage.text = getString(R.string.tidak_ada_pesanan)
                    } else {
                        binding.llEmptyState.visibility = View.GONE
                    }
                }
                is OrdersUiState.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.tvEmptyMessage.text = state.message
                }
            }
        }

        viewModel.actionState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is OrderActionState.Idle -> Unit
                is OrderActionState.Success -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_SHORT).show()
                    viewModel.resetActionState()
                }
                is OrderActionState.Error -> {
                    Toast.makeText(requireContext(), state.message, Toast.LENGTH_LONG).show()
                    viewModel.resetActionState()
                }
            }
        }
    }

    private fun updateFilterTabs(selected: OrderTypeFilter) {
        val primary = ContextCompat.getColor(requireContext(), R.color.colorPrimary)
        binding.tabOrderAll.applySegmentTabStyle(selected == OrderTypeFilter.ALL, primary)
        binding.tabOrderDineIn.applySegmentTabStyle(selected == OrderTypeFilter.DINE_IN, primary)
        binding.tabOrderTakeaway.applySegmentTabStyle(selected == OrderTypeFilter.TAKEAWAY, primary)
        binding.tabOrderOjol.applySegmentTabStyle(selected == OrderTypeFilter.OJOL, primary)
    }

    private fun confirmComplete(order: Order) {
        requireContext().showConfirmDialog(
            title = "Selesaikan Pesanan",
            message = "Tandai pesanan ${order.invoiceNumber} sebagai selesai?",
            positiveText = "Selesaikan"
        ) {
            viewModel.completeOrder(order)
        }
    }

    private fun confirmCancel(order: Order) {
        requireContext().showConfirmDialog(
            title = "Batalkan Pesanan",
            message = "Batalkan pesanan ${order.invoiceNumber}? Stok produk akan dikembalikan otomatis.",
            positiveText = "Ya, Batalkan",
            negativeText = "Tidak"
        ) {
            viewModel.cancelOrder(order)
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
