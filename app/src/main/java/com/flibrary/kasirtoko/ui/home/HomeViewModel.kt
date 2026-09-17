package com.flibrary.kasirtoko.ui.home

import androidx.fragment.app.Fragment
import androidx.fragment.app.FragmentManager
import androidx.fragment.app.FragmentTransaction
import androidx.lifecycle.ViewModel
import com.flibrary.kasirtoko.databinding.ActivityHomeBinding
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


/**
 * Created by fajar on 17/09/2026.
 * Email: fajar.prasetyo@jatis.com
 * Company: Jatis Solusindo
 */
@HiltViewModel
class HomeViewModel @Inject constructor() : ViewModel() {

    fun addFragment(fragments: Fragment, tag: String, fragmentManager: FragmentManager, homeBinding : ActivityHomeBinding): Fragment {

        val fragmentTransaction: FragmentTransaction = fragmentManager.beginTransaction()

        var curFrag: Fragment? = null
        if (fragmentManager.primaryNavigationFragment != null) {
            curFrag = fragmentManager.primaryNavigationFragment
        }
        if (curFrag != null) {
            fragmentTransaction.hide(curFrag)
        }

        var fragment: Fragment? =
            fragmentManager.findFragmentByTag(tag)
        if (fragment == null) {
            fragment = fragments
            fragmentTransaction.add(homeBinding.container.id, fragment, tag)
        } else {
            fragmentTransaction.attach(fragment)
            fragmentTransaction.show(fragment)
        }

        fragmentTransaction.setPrimaryNavigationFragment(fragment)
        fragmentTransaction.commit()
        return fragment
    }
}