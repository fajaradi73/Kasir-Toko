package com.flibrary.kasirtoko.ui.setting

import android.content.Intent
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.viewModels
import com.flibrary.kasirtoko.R
import com.flibrary.kasirtoko.databinding.FragmentSettingBinding
import com.flibrary.kasirtoko.ui.login.LoginActivity
import com.flibrary.kasirtoko.util.loadRemoteImage
import com.flibrary.kasirtoko.util.showConfirmDialog
import dagger.hilt.android.AndroidEntryPoint

@AndroidEntryPoint
class SettingFragment : Fragment() {

    private var _binding: FragmentSettingBinding? = null
    private val binding get() = requireNotNull(_binding) { "FragmentSettingBinding is only valid between onCreateView and onDestroyView." }

    private val viewModel: SettingViewModel by viewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentSettingBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)
        bindProfile()
        binding.btnLogout.setOnClickListener {
            confirmLogout()
        }
    }

    private fun bindProfile() {
        val user = viewModel.getUserProfile()
        binding.tvFullname.text = user.fullname.ifBlank { user.username }.ifBlank { "Pengguna" }
        binding.tvRoleBadge.text = user.role.ifBlank { "Kasir" }
        binding.tvUsername.text = user.username.ifBlank { "-" }
        binding.tvEmail.text = user.email.ifBlank { "-" }
        binding.tvMobilePhone.text = user.mobilePhone.ifBlank { "-" }

        binding.ivProfilePhoto.loadRemoteImage(
            path = user.picture,
            placeholderRes = R.drawable.ic_person,
            circleCrop = true
        )
    }

    private fun confirmLogout() {
        requireContext().showConfirmDialog(
            title = getString(R.string.keluar),
            message = "Apakah Anda yakin ingin keluar dari akun ini?",
            positiveText = getString(R.string.keluar),
            negativeText = getString(R.string.batal)
        ) {
            viewModel.logout()
            val intent = Intent(requireContext(), LoginActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
            startActivity(intent)
            requireActivity().finish()
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
