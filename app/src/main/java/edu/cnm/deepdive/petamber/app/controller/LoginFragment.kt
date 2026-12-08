package edu.cnm.deepdive.petamber.app.controller

import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import androidx.fragment.app.Fragment
import androidx.fragment.app.activityViewModels
import androidx.navigation.fragment.findNavController
import com.google.android.material.snackbar.Snackbar
import dagger.hilt.android.AndroidEntryPoint
import edu.cnm.deepdive.petamber.app.R
import edu.cnm.deepdive.petamber.app.databinding.FragmentLoginBinding
import edu.cnm.deepdive.petamber.app.service.session.SessionState
import edu.cnm.deepdive.petamber.app.viewmodel.AuthViewModel

@AndroidEntryPoint
class LoginFragment : Fragment() {

    private var _binding: FragmentLoginBinding? = null
    private val binding get() = _binding!!
    private val authViewModel: AuthViewModel by activityViewModels()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View {
        _binding = FragmentLoginBinding.inflate(inflater, container, false)
        return binding.root
    }

    override fun onViewCreated(view: View, savedInstanceState: Bundle?) {
        super.onViewCreated(view, savedInstanceState)

        binding.btnSignInGoogle.setOnClickListener {
            authViewModel.signIn(requireActivity())
        }

        binding.btnContinueOffline.setOnClickListener {
            findNavController().navigateUp()
        }

        authViewModel.sessionState.observe(viewLifecycleOwner) { state ->
            if (state is SessionState.SignedIn &&
                findNavController().currentDestination?.id == R.id.loginFragment
            ) {
                findNavController().navigateUp()
            }
        }

        authViewModel.authError.observe(viewLifecycleOwner) { error ->
            if (!error.isNullOrBlank()) {
                Snackbar.make(binding.root, error, Snackbar.LENGTH_LONG).show()
                authViewModel.clearError()
            }
        }
    }

    override fun onDestroyView() {
        super.onDestroyView()
        _binding = null
    }
}
