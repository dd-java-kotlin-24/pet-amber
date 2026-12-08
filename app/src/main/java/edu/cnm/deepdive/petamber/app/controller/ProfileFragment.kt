package edu.cnm.deepdive.petamber.app.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.fragment.app.viewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.FragmentProfileBinding
import edu.cnm.deepdive.petamber.app.service.session.SessionState
import edu.cnm.deepdive.petamber.app.viewmodel.AuthViewModel
import edu.cnm.deepdive.petamber.app.viewmodel.ProfileViewModel

@AndroidEntryPoint
class ProfileFragment : Fragment() {

    private var _binding: FragmentProfileBinding? = null
    private val binding get() = _binding!!
    private val viewModel: ProfileViewModel by viewModels()
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentProfileBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        viewModel.profile.observe(viewLifecycleOwner) { profile ->
            profile?.let {
                binding.displayNameInput.setText(it.displayName)
                binding.emailInput.setText(it.email)
                binding.phoneInput.setText(it.phoneNumber.orEmpty())
                binding.homeLatInput.setText(it.homeLatitude?.toString().orEmpty())
                binding.homeLonInput.setText(it.homeLongitude?.toString().orEmpty())
            }
        }

        binding.btnSaveProfile.setOnClickListener {
            val displayName = binding.displayNameInput.text.toString().trim()
            val email = binding.emailInput.text.toString().trim()
            val phone = binding.phoneInput.text.toString().trim()
            val homeLat = binding.homeLatInput.text.toString().toDoubleOrNull()
            val homeLon = binding.homeLonInput.text.toString().toDoubleOrNull()

            if (displayName.isNotBlank() && email.isNotBlank()) {
                viewModel.saveProfile(displayName, email, phone, homeLat, homeLon)
                Snackbar.make(view, "Profile saved", Snackbar.LENGTH_SHORT).show()
            } else {
                Snackbar.make(view, "Display name and email are required", Snackbar.LENGTH_SHORT).show()
            }
        }

        binding.btnOpenSettings.setOnClickListener {
            findNavController().navigate(ProfileFragmentDirections.actionProfileToSettings())
        }

        authViewModel.sessionState.observe(viewLifecycleOwner) { state ->
            when (state) {
                is SessionState.SignedIn -> {
                    binding.authStatusText.text = getString(R.string.auth_status_signed_in, state.user.email.ifBlank { state.user.displayName })
                    binding.btnAuthAction.setText(R.string.btn_sign_out)
                    binding.btnAuthAction.setOnClickListener {
                        authViewModel.signOut()
                        Snackbar.make(view, R.string.signed_out_success, Snackbar.LENGTH_SHORT).show()
                    }
                }
                is SessionState.SignedOut -> {
                    binding.authStatusText.setText(R.string.auth_status_signed_out)
                    binding.btnAuthAction.setText(R.string.btn_sign_in_google)
                    binding.btnAuthAction.setOnClickListener {
                        findNavController().navigate(ProfileFragmentDirections.actionProfileToLogin())
                    }
                }
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}