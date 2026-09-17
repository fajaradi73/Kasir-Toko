package com.flibrary.kasirtoko.ui.menu

import androidx.lifecycle.ViewModel
import com.flibrary.kasirtoko.repository.menu.MenuRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class MenuViewModel @Inject constructor(
    private val menuRepository: MenuRepository
) : ViewModel() {
}
