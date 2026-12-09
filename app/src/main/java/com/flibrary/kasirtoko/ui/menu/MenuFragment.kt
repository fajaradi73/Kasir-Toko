package com.flibrary.kasirtoko.ui.menu

import android.app.Activity
import android.graphics.Typeface
import android.os.Bundle
import android.text.Editable
import android.text.TextWatcher
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.LinearLayout
import android.widget.TextView
import androidx.activity.result.contract.ActivityResultContracts
import androidx.core.content.ContextCompat
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import androidx.recyclerview.widget.LinearLayoutManager
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.data.model.Product
import com.flibrary.kasirtoko.databinding.FragmentMenuBinding
import com.flibrary.kasirtoko.ui.checkout.CheckoutActivity
import com.flibrary.kasirtoko.util.FormatUtils
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class MenuFragment : Fragment() {

    private var _binding: FragmentMenuBinding? = null
    private val binding get() = requireNotNull(_binding) { "FragmentMenuBinding is only valid between onCreateView and onDestroyView." }

    private val viewModel: MenuViewModel by viewModels()
    private lateinit var productAdapter: ProductAdapter
    private var latestProducts: List<Product> = emptyList()
    private var latestTabs: List<CategoryTabItem> = emptyList()

    private val productDetailLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            val data = result.data ?: return@registerForActivityResult
            val productId = data.getIntExtra(ProductDetailActivity.RESULT_PRODUCT_ID, -1)
            val qty = data.getIntExtra(ProductDetailActivity.RESULT_QTY, 0)
            if (productId > 0) {
                viewModel.setCartQty(productId, qty)
            }
        }
    }

    private val checkoutLauncher = registerForActivityResult(
        ActivityResultContracts.StartActivityForResult()
    ) { result ->
        if (result.resultCode == Activity.RESULT_OK) {
            viewModel.clearCart()
            viewModel.loadProducts()
        }
    }

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentMenuBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        setupRecyclerView()
        setupListeners()
        setupObservers()
        viewModel.loadProducts()
    }

    override fun onHiddenChanged(hidden: Boolean) {
        super.onHiddenChanged(hidden)
        if (!hidden && _binding != null) {
            viewModel.loadProducts()
        }
    }

    fun refreshProducts() {
        if (_binding != null) {
            viewModel.loadProducts()
        }
    }

    private fun setupRecyclerView() {
        productAdapter = ProductAdapter(
            onProductClick = { product ->
                val currentQty = viewModel.cart.value.orEmpty()[product.productID]?.qty ?: 0
                productDetailLauncher.launch(
                    ProductDetailActivity.createIntent(requireContext(), product, currentQty)
                )
            },
            onIncrement = { product -> viewModel.incrementCart(product) },
            onDecrement = { product -> viewModel.decrementCart(product) }
        )
        binding.rvProducts.apply {
            layoutManager = LinearLayoutManager(requireContext())
            adapter = productAdapter
        }
    }

    private fun setupListeners() {
        binding.swipeRefresh.setColorSchemeResources(R.color.colorPrimary)
        binding.swipeRefresh.setOnRefreshListener {
            viewModel.loadProducts()
        }

        binding.btnRetry.setOnClickListener {
            viewModel.loadProducts()
        }

        binding.etSearch.addTextChangedListener(object : TextWatcher {
            override fun beforeTextChanged(s: CharSequence?, start: Int, count: Int, after: Int) = Unit
            override fun onTextChanged(s: CharSequence?, start: Int, before: Int, count: Int) {
                viewModel.setSearch(s?.toString() ?: "")
            }
            override fun afterTextChanged(s: Editable?) = Unit
        })

        binding.btnCheckout.setOnClickListener {
            val cartItems = viewModel.cart.value.orEmpty().values.toList()
            if (cartItems.isNotEmpty()) {
                checkoutLauncher.launch(
                    CheckoutActivity.createIntent(requireContext(), cartItems)
                )
            }
        }
    }

    private fun setupObservers() {
        viewModel.categoryTabs.observe(viewLifecycleOwner) { tabs ->
            latestTabs = tabs
            renderCategoryTabs(tabs, viewModel.selectedCategory.value ?: "")
        }

        viewModel.selectedCategory.observe(viewLifecycleOwner) { selected ->
            renderCategoryTabs(latestTabs, selected)
        }

        viewModel.uiState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is ProductUiState.Loading -> {
                    if (!binding.swipeRefresh.isRefreshing) {
                        binding.progressBar.visibility = View.VISIBLE
                    }
                    binding.llEmptyState.visibility = View.GONE
                }
                is ProductUiState.Success -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    latestProducts = state.products
                    refreshAdapter()
                    if (state.products.isEmpty()) {
                        binding.llEmptyState.visibility = View.VISIBLE
                        binding.tvEmptyMessage.text = getString(R.string.tidak_ada_produk)
                    } else {
                        binding.llEmptyState.visibility = View.GONE
                    }
                }
                is ProductUiState.Error -> {
                    binding.swipeRefresh.isRefreshing = false
                    binding.progressBar.visibility = View.GONE
                    binding.llEmptyState.visibility = View.VISIBLE
                    binding.tvEmptyMessage.text = state.message
                }
            }
        }

        viewModel.cart.observe(viewLifecycleOwner) { cartMap ->
            refreshAdapter()
            val totalQty = cartMap.values.sumOf { it.qty }
            val totalPrice = cartMap.values.sumOf { it.subtotal }
            if (totalQty > 0) {
                binding.cardCartBar.visibility = View.VISIBLE
                binding.tvCartCount.text = "$totalQty item dipilih"
                binding.tvCartTotal.text = FormatUtils.formatRupiah(totalPrice)
            } else {
                binding.cardCartBar.visibility = View.GONE
            }
        }
    }

    private fun renderCategoryTabs(tabs: List<CategoryTabItem>, selected: String) {
        val ctx = requireContext()
        val density = resources.displayMetrics.density
        val padH = (16 * density).toInt()
        val padV = (9 * density).toInt()
        val marginEnd = (8 * density).toInt()

        binding.llCategoryTabs.removeAllViews()
        tabs.forEach { tab ->
            val isSelected = tab.name.equals(selected, ignoreCase = true)
            val pill = TextView(ctx).apply {
                text = "${tab.name} (${tab.count})"
                textSize = 13f
                setTypeface(null, if (isSelected) Typeface.BOLD else Typeface.NORMAL)
                setPadding(padH, padV, padH, padV)
                setBackgroundResource(
                    if (isSelected) R.drawable.bg_pill_selected else R.drawable.bg_pill_unselected
                )
                setTextColor(
                    ContextCompat.getColor(
                        ctx,
                        if (isSelected) R.color.white else R.color.colorPrimaryDark
                    )
                )
                elevation = if (isSelected) 3f * density else 0f
                layoutParams = LinearLayout.LayoutParams(
                    LinearLayout.LayoutParams.WRAP_CONTENT,
                    LinearLayout.LayoutParams.WRAP_CONTENT
                ).apply {
                    setMargins(0, 0, marginEnd, 0)
                }
                setOnClickListener {
                    viewModel.setCategory(tab.name)
                }
            }
            binding.llCategoryTabs.addView(pill)
        }
    }

    private fun refreshAdapter() {
        val qtyMap = viewModel.cart.value.orEmpty().mapValues { it.value.qty }
        productAdapter.submitData(latestProducts, qtyMap)
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
