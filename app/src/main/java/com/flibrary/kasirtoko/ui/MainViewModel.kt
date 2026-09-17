package com.flibrary.kasirtoko.ui

import androidx.lifecycle.ViewModel
import com.flibrary.kasirtoko.repository.user.UserRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import javax.inject.Inject


/**
 * Created by fajar on 16/09/2026.
 * Email: fajar.prasetyo@jatis.com
 * Company: Jatis Solusindo
 */

@HiltViewModel
class MainViewModel @Inject constructor(
    private val userRepository: UserRepository
): ViewModel() {
    fun getName(): String {
        return userRepository.getUsername()
    }
}