//LaSobremesa
// vista de login usuario
//
package com.example.lasobremesa.ui.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.lasobremesa.data.repository.UserRepository
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch

data class LoginUiState(
    val email: String = "",
    val password: String = "",
    val passwordVisible: Boolean = false,
    val emailError: String? = null,
    val passwordError: String? = null,
    val generalError: String? = null,
    val isLoading: Boolean = false,
    val loginSuccess: Boolean = false
)

class LoginViewModel(private val userRepository: UserRepository) : ViewModel() {

    private val _uiState = MutableStateFlow(LoginUiState())
    val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

    fun onEmailChange(value: String) {
        _uiState.update {
            it.copy(
                email = value,
                emailError = null,
                generalError = null
            )
        }
    }

    fun onPasswordChange(value: String) {
        _uiState.update {
            it.copy(
                password = value,
                passwordError = null,
                generalError = null
            )
        }
    }

    fun togglePasswordVisibility() {
        _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
    }

    fun clearGeneralError() {
        _uiState.update { it.copy(generalError = null) }
    }

    fun consumeLoginSuccess() {
        _uiState.update {it.copy(loginSuccess = false) }
    }

    fun onLoginClick() {
        val currentState = uiState.value
        val trimmedEmail = currentState.email.trim()
        val password = currentState.password

        if (trimmedEmail.isBlank() || password.isBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    loginSuccess = false,
                    generalError = "Ingresa tu correo y contraseña"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update {
                it.copy(
                    isLoading = true,
                    loginSuccess = false,
                    generalError = null
                )
            }

            val result = userRepository.login(trimmedEmail, password)

            result.fold(
                onSuccess = {
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSuccess = true,
                            generalError = null
                        )
                    }
                },
                onFailure = { error ->
                    _uiState.update {
                        it.copy(
                            isLoading = false,
                            loginSuccess = false,
                            generalError = error.message ?: "Correo o contraseña incorrectos"
                        )
                    }
                }
            )
        }

    }
    // GOOGLE Y FACEBOOK
    fun onGoogleSignInClick(idToken: String?) {
        if (idToken.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    generalError = "no se obtuvo el token de google"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
               // userRepository.loginWithGoogle(idToken)
                // TODO: Conectar con Google Sign-In / Credential Manager o endpoint de login social

                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loginSuccess = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = e.message ?: "No se pudo continuar con Google"
                    )
                }
            }
        }
    }
    fun onFacebookSignInClick(accessToken: String?) {
        if (accessToken.isNullOrBlank()) {
            _uiState.update {
                it.copy(
                    isLoading = false,
                    generalError = "No se obtuvo el token de Facebook"
                )
            }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, generalError = null) }
            try {
                //userRepository.loginWithFacebook(accessToken)
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        loginSuccess = true
                    )
                }
            } catch (e: Exception) {
                _uiState.update {
                    it.copy(
                        isLoading = false,
                        generalError = e.message ?: "No se pudo continuar con Facebook"
                    )
                }
            }
        }
    }
}

