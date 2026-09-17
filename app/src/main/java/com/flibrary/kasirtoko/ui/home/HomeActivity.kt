package com.flibrary.kasirtoko.ui.home

import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.core.view.ViewCompat
import androidx.core.view.WindowInsetsCompat
import androidx.fragment.app.Fragment
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.databinding.ActivityHomeBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.ui.history.HistoryFragment
import com.flibrary.kasirtoko.ui.menu.MenuFragment
import com.flibrary.kasirtoko.ui.setting.SettingFragment
import com.flibrary.kasirtoko.ui.transaction.TransactionFragment
import com.flibrary.kasirtoko.util.Constant
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class HomeActivity : BaseActivity() {

    private lateinit var homeBinding: ActivityHomeBinding

    private val fragmentManager = supportFragmentManager
    private var currentFragment: Fragment? = null

    private val viewModel: HomeViewModel by viewModels()


    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        homeBinding = ActivityHomeBinding.inflate(layoutInflater)
        setContentView(homeBinding.root)

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(R.id.main)) { v, insets ->
            val systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars())
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, 0)
            insets
        }
        setToolbar()
        setUi()
    }

    fun setToolbar() {
        setSupportActionBar(homeBinding.toolbar)
        homeBinding.toolbar.title = "Kasir Toko"
    }

    fun setUi() {

        homeBinding.navView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.action_menu -> {
                    currentFragment = viewModel.addFragment(MenuFragment(),Constant.MENU,fragmentManager,homeBinding)
                    return@setOnItemSelectedListener true
                }

                R.id.action_trx -> {
                    currentFragment = viewModel.addFragment(TransactionFragment(),Constant.TRANSACTION,fragmentManager,homeBinding)
                    return@setOnItemSelectedListener true
                }

                R.id.action_history -> {
                    currentFragment = viewModel.addFragment(HistoryFragment(),Constant.HISTORY,fragmentManager,homeBinding)
                    return@setOnItemSelectedListener true
                }

                R.id.action_setting -> {
                    currentFragment = viewModel.addFragment(SettingFragment(),Constant.SETTING,fragmentManager,homeBinding)
                    return@setOnItemSelectedListener true
                }
            }
            return@setOnItemSelectedListener false
        }
        homeBinding.navView.selectedItemId = R.id.action_menu
    }
}