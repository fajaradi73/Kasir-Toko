package com.flibrary.kasirtoko.ui.home

import android.content.Intent
import android.os.Bundle
import androidx.activity.enableEdgeToEdge
import androidx.activity.viewModels
import androidx.fragment.app.Fragment
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.databinding.ActivityHomeBinding
import com.flibrary.kasirtoko.ui.base.BaseActivity
import com.flibrary.kasirtoko.ui.history.HistoryFragment
import com.flibrary.kasirtoko.ui.menu.MenuFragment
import com.flibrary.kasirtoko.ui.setting.SettingFragment
import com.flibrary.kasirtoko.ui.transaction.TransactionFragment
import com.flibrary.kasirtoko.util.Constant
import com.flibrary.kasirtoko.util.applySystemBarsPadding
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

        homeBinding.main.applySystemBarsPadding(applyBottom = false)
        setToolbar()
        setUi()
        handleTargetTab(intent)
    }

    override fun onNewIntent(intent: Intent) {
        super.onNewIntent(intent)
        setIntent(intent)
        handleTargetTab(intent)
    }

    fun setToolbar() {
        setSupportActionBar(homeBinding.toolbar)
        supportActionBar?.title = getString(R.string.menu)
    }

    private fun handleTargetTab(intent: Intent?) {
        val targetTab = intent?.getStringExtra(EXTRA_TARGET_TAB) ?: return
        when (targetTab) {
            Constant.TRANSACTION -> {
                homeBinding.navView.selectedItemId = R.id.action_trx
                (fragmentManager.findFragmentByTag(Constant.TRANSACTION) as? TransactionFragment)?.refreshOrders()
            }
            Constant.MENU -> {
                homeBinding.navView.selectedItemId = R.id.action_menu
                (fragmentManager.findFragmentByTag(Constant.MENU) as? MenuFragment)?.refreshProducts()
            }
            Constant.HISTORY -> {
                homeBinding.navView.selectedItemId = R.id.action_history
            }
            Constant.SETTING -> {
                homeBinding.navView.selectedItemId = R.id.action_setting
            }
        }
    }

    fun setUi() {
        homeBinding.navView.setOnItemSelectedListener {
            when (it.itemId) {
                R.id.action_menu -> {
                    supportActionBar?.title = getString(R.string.menu)
                    currentFragment = viewModel.addFragment(MenuFragment(), Constant.MENU, fragmentManager, homeBinding)
                    return@setOnItemSelectedListener true
                }

                R.id.action_trx -> {
                    supportActionBar?.title = getString(R.string.pesanan)
                    currentFragment = viewModel.addFragment(TransactionFragment(), Constant.TRANSACTION, fragmentManager, homeBinding)
                    return@setOnItemSelectedListener true
                }

                R.id.action_history -> {
                    supportActionBar?.title = getString(R.string.riwayat)
                    currentFragment = viewModel.addFragment(HistoryFragment(), Constant.HISTORY, fragmentManager, homeBinding)
                    return@setOnItemSelectedListener true
                }

                R.id.action_setting -> {
                    supportActionBar?.title = getString(R.string.pengaturan)
                    currentFragment = viewModel.addFragment(SettingFragment(), Constant.SETTING, fragmentManager, homeBinding)
                    return@setOnItemSelectedListener true
                }
            }
            return@setOnItemSelectedListener false
        }
        homeBinding.navView.selectedItemId = R.id.action_menu
    }

    companion object {
        const val EXTRA_TARGET_TAB = "extra_target_tab"
    }
}
