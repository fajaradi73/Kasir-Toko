package com.flibrary.kasirtoko.ui.setting

import androidx.lifecycle.ViewModel
import com.flibrary.kasirtoko.repository.setting.SettingRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject

@HiltViewModel
class SettingViewModel @Inject constructor(
    private val settingRepository: SettingRepository
) : ViewModel() {
}
