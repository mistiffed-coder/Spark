package app.sparksocial.android.feature.auth

import androidx.annotation.StringRes
import androidx.lifecycle.ViewModel
import app.sparksocial.android.R
import app.sparksocial.android.core.data.validation.AuthValidator
import app.sparksocial.android.core.data.validation.ValidationReason
import app.sparksocial.android.core.data.validation.ValidationResult
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

@StringRes
fun ValidationReason.toErrorRes(): Int =
  when (this) {
    ValidationReason.EMAIL_REQUIRED -> R.string.val_email_required
    ValidationReason.EMAIL_INVALID -> R.string.val_email_invalid
    ValidationReason.PASSWORD_REQUIRED -> R.string.val_password_required
    ValidationReason.PASSWORD_TOO_SHORT -> R.string.val_password_short
    ValidationReason.CONFIRM_PASSWORD_REQUIRED -> R.string.val_confirm_required
    ValidationReason.PASSWORDS_DO_NOT_MATCH -> R.string.val_passwords_mismatch
    ValidationReason.USERNAME_REQUIRED -> R.string.val_username_required
    ValidationReason.USERNAME_TOO_SHORT -> R.string.val_username_short
    ValidationReason.USERNAME_INVALID_CHARS -> R.string.val_username_chars
    ValidationReason.DOB_REQUIRED -> R.string.val_dob_required
    ValidationReason.DOB_INVALID_FORMAT -> R.string.val_dob_format
    ValidationReason.DOB_IN_FUTURE -> R.string.val_dob_future
    ValidationReason.DOB_UNDER_MINIMUM_AGE -> R.string.val_dob_age
    ValidationReason.POLICY_NOT_ACCEPTED -> R.string.val_policy_required
  }

data class LoginUiState(
  val email: String = "",
  val password: String = "",
  val passwordVisible: Boolean = false,
  val emailError: ValidationReason? = null,
  val passwordError: ValidationReason? = null,
  val showNotConnectedNotice: Boolean = false,
)

class LoginViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(LoginUiState())
  val uiState: StateFlow<LoginUiState> = _uiState.asStateFlow()

  fun onEmailChange(value: String) {
    _uiState.update {
      it.copy(
        email = value,
        emailError = if (it.emailError != null) (AuthValidator.validateEmail(value) as? ValidationResult.Invalid)?.reason else null,
        showNotConnectedNotice = false,
      )
    }
  }

  fun onPasswordChange(value: String) {
    _uiState.update {
      it.copy(
        password = value,
        passwordError = if (it.passwordError != null) (AuthValidator.validatePassword(value) as? ValidationResult.Invalid)?.reason else null,
        showNotConnectedNotice = false,
      )
    }
  }

  fun togglePasswordVisibility() {
    _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
  }

  fun submitLogin() {
    val current = _uiState.value
    val emailErr = (AuthValidator.validateEmail(current.email) as? ValidationResult.Invalid)?.reason
    val passwordErr = (AuthValidator.validatePassword(current.password) as? ValidationResult.Invalid)?.reason
    _uiState.update {
      it.copy(
        emailError = emailErr,
        passwordError = passwordErr,
        showNotConnectedNotice = emailErr == null && passwordErr == null,
      )
    }
  }
}

data class SignupUiState(
  val step: Int = 1,
  val email: String = "",
  val password: String = "",
  val confirmPassword: String = "",
  val passwordVisible: Boolean = false,
  val confirmPasswordVisible: Boolean = false,
  val username: String = "",
  val dateOfBirth: String = "",
  val policyAccepted: Boolean = false,
  val emailError: ValidationReason? = null,
  val passwordError: ValidationReason? = null,
  val confirmPasswordError: ValidationReason? = null,
  val usernameError: ValidationReason? = null,
  val dobError: ValidationReason? = null,
  val policyError: ValidationReason? = null,
  val showNotConnectedNotice: Boolean = false,
)

class SignupViewModel : ViewModel() {
  private val _uiState = MutableStateFlow(SignupUiState())
  val uiState: StateFlow<SignupUiState> = _uiState.asStateFlow()

  fun onEmailChange(value: String) {
    _uiState.update {
      it.copy(
        email = value,
        emailError = if (it.emailError != null) (AuthValidator.validateEmail(value) as? ValidationResult.Invalid)?.reason else null,
        showNotConnectedNotice = false,
      )
    }
  }

  fun onPasswordChange(value: String) {
    _uiState.update {
      it.copy(
        password = value,
        passwordError = if (it.passwordError != null) (AuthValidator.validatePassword(value) as? ValidationResult.Invalid)?.reason else null,
        confirmPasswordError =
          if (it.confirmPasswordError != null) {
            (AuthValidator.validateConfirmPassword(value, it.confirmPassword) as? ValidationResult.Invalid)?.reason
          } else {
            null
          },
        showNotConnectedNotice = false,
      )
    }
  }

  fun onConfirmPasswordChange(value: String) {
    _uiState.update {
      it.copy(
        confirmPassword = value,
        confirmPasswordError =
          if (it.confirmPasswordError != null) {
            (AuthValidator.validateConfirmPassword(it.password, value) as? ValidationResult.Invalid)?.reason
          } else {
            null
          },
        showNotConnectedNotice = false,
      )
    }
  }

  fun togglePasswordVisibility() {
    _uiState.update { it.copy(passwordVisible = !it.passwordVisible) }
  }

  fun toggleConfirmPasswordVisibility() {
    _uiState.update { it.copy(confirmPasswordVisible = !it.confirmPasswordVisible) }
  }

  fun onUsernameChange(value: String) {
    _uiState.update {
      it.copy(
        username = value,
        usernameError = if (it.usernameError != null) (AuthValidator.validateUsername(value) as? ValidationResult.Invalid)?.reason else null,
        showNotConnectedNotice = false,
      )
    }
  }

  fun onDateOfBirthChange(value: String) {
    _uiState.update {
      it.copy(
        dateOfBirth = value,
        dobError = if (it.dobError != null) (AuthValidator.validateDateOfBirth(value) as? ValidationResult.Invalid)?.reason else null,
        showNotConnectedNotice = false,
      )
    }
  }

  fun onPolicyAcceptedChange(accepted: Boolean) {
    _uiState.update {
      it.copy(
        policyAccepted = accepted,
        policyError = if (it.policyError != null) (AuthValidator.validatePolicyAccepted(accepted) as? ValidationResult.Invalid)?.reason else null,
        showNotConnectedNotice = false,
      )
    }
  }

  fun continueToStepTwo() {
    val current = _uiState.value
    val emailErr = (AuthValidator.validateEmail(current.email) as? ValidationResult.Invalid)?.reason
    val passwordErr = (AuthValidator.validatePassword(current.password) as? ValidationResult.Invalid)?.reason
    val confirmErr =
      (AuthValidator.validateConfirmPassword(current.password, current.confirmPassword) as? ValidationResult.Invalid)?.reason
    if (emailErr == null && passwordErr == null && confirmErr == null) {
      _uiState.update {
        it.copy(
          step = 2,
          emailError = null,
          passwordError = null,
          confirmPasswordError = null,
          showNotConnectedNotice = false,
        )
      }
    } else {
      _uiState.update {
        it.copy(
          emailError = emailErr,
          passwordError = passwordErr,
          confirmPasswordError = confirmErr,
        )
      }
    }
  }

  fun backToStepOne() {
    _uiState.update { it.copy(step = 1, showNotConnectedNotice = false) }
  }

  fun submitSignup() {
    val current = _uiState.value
    val usernameErr = (AuthValidator.validateUsername(current.username) as? ValidationResult.Invalid)?.reason
    val dobErr = (AuthValidator.validateDateOfBirth(current.dateOfBirth) as? ValidationResult.Invalid)?.reason
    val policyErr = (AuthValidator.validatePolicyAccepted(current.policyAccepted) as? ValidationResult.Invalid)?.reason
    _uiState.update {
      it.copy(
        usernameError = usernameErr,
        dobError = dobErr,
        policyError = policyErr,
        showNotConnectedNotice = usernameErr == null && dobErr == null && policyErr == null,
      )
    }
  }
}
