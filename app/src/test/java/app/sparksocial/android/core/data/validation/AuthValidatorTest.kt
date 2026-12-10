package app.sparksocial.android.core.data.validation

import app.sparksocial.android.feature.auth.LoginViewModel
import app.sparksocial.android.feature.auth.SignupViewModel
import java.time.LocalDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class AuthValidatorTest {

  private val fixedToday = LocalDate.of(2026, 12, 9)

  @Test
  fun validateEmail_checksBlankInvalidAndValid() {
    assertEquals(
      ValidationResult.Invalid(ValidationReason.EMAIL_REQUIRED),
      AuthValidator.validateEmail("   "),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.EMAIL_INVALID),
      AuthValidator.validateEmail("not-an-email"),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.EMAIL_INVALID),
      AuthValidator.validateEmail("user@domain"),
    )
    assertEquals(ValidationResult.Valid, AuthValidator.validateEmail("alex@sparksocial.app"))
  }

  @Test
  fun validatePasswordAndConfirm_checksLengthAndMatch() {
    assertEquals(
      ValidationResult.Invalid(ValidationReason.PASSWORD_REQUIRED),
      AuthValidator.validatePassword(""),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.PASSWORD_TOO_SHORT),
      AuthValidator.validatePassword("short7"),
    )
    assertEquals(ValidationResult.Valid, AuthValidator.validatePassword("sparkpass8"))

    assertEquals(
      ValidationResult.Invalid(ValidationReason.CONFIRM_PASSWORD_REQUIRED),
      AuthValidator.validateConfirmPassword("sparkpass8", ""),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.PASSWORDS_DO_NOT_MATCH),
      AuthValidator.validateConfirmPassword("sparkpass8", "different"),
    )
    assertEquals(
      ValidationResult.Valid,
      AuthValidator.validateConfirmPassword("sparkpass8", "sparkpass8"),
    )
  }

  @Test
  fun validateUsername_checksLengthAndAllowedCharacters() {
    assertEquals(
      ValidationResult.Invalid(ValidationReason.USERNAME_REQUIRED),
      AuthValidator.validateUsername(""),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.USERNAME_TOO_SHORT),
      AuthValidator.validateUsername("ab"),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.USERNAME_INVALID_CHARS),
      AuthValidator.validateUsername("bad name!"),
    )
    assertEquals(ValidationResult.Valid, AuthValidator.validateUsername("alex_rivera.1"))
  }

  @Test
  fun validateDateOfBirth_checksFormatFutureAndMinimumAge() {
    assertEquals(
      ValidationResult.Invalid(ValidationReason.DOB_REQUIRED),
      AuthValidator.validateDateOfBirth("", fixedToday),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.DOB_INVALID_FORMAT),
      AuthValidator.validateDateOfBirth("2000-02-30", fixedToday),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.DOB_INVALID_FORMAT),
      AuthValidator.validateDateOfBirth("05/14/2000", fixedToday),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.DOB_IN_FUTURE),
      AuthValidator.validateDateOfBirth("2027-01-01", fixedToday),
    )
    assertEquals(
      ValidationResult.Invalid(ValidationReason.DOB_UNDER_MINIMUM_AGE),
      AuthValidator.validateDateOfBirth("2015-01-01", fixedToday),
    )
    assertEquals(
      ValidationResult.Valid,
      AuthValidator.validateDateOfBirth("2013-12-09", fixedToday),
    )
  }

  @Test
  fun validatePolicyAccepted_requiresTrue() {
    assertEquals(
      ValidationResult.Invalid(ValidationReason.POLICY_NOT_ACCEPTED),
      AuthValidator.validatePolicyAccepted(false),
    )
    assertEquals(ValidationResult.Valid, AuthValidator.validatePolicyAccepted(true))
  }

  @Test
  fun loginViewModel_showsNotConnectedNoticeOnlyWhenValid() {
    val vm = LoginViewModel()
    vm.onEmailChange("bad")
    vm.onPasswordChange("123")
    vm.submitLogin()

    assertEquals(ValidationReason.EMAIL_INVALID, vm.uiState.value.emailError)
    assertEquals(ValidationReason.PASSWORD_TOO_SHORT, vm.uiState.value.passwordError)
    assertFalse(vm.uiState.value.showNotConnectedNotice)

    vm.onEmailChange("alex@example.com")
    vm.onPasswordChange("validpass8")
    vm.submitLogin()

    assertNull(vm.uiState.value.emailError)
    assertNull(vm.uiState.value.passwordError)
    assertTrue(vm.uiState.value.showNotConnectedNotice)
  }

  @Test
  fun signupViewModel_gatesStepTwoAndShowsHonestNoticeWhenValid() {
    val vm = SignupViewModel()
    vm.onEmailChange("alex@example.com")
    vm.onPasswordChange("sparkpass8")
    vm.onConfirmPasswordChange("mismatch")
    vm.continueToStepTwo()

    assertEquals(1, vm.uiState.value.step)
    assertEquals(ValidationReason.PASSWORDS_DO_NOT_MATCH, vm.uiState.value.confirmPasswordError)

    vm.onConfirmPasswordChange("sparkpass8")
    vm.continueToStepTwo()
    assertEquals(2, vm.uiState.value.step)

    vm.submitSignup()
    assertFalse(vm.uiState.value.showNotConnectedNotice)
    assertEquals(ValidationReason.USERNAME_REQUIRED, vm.uiState.value.usernameError)

    vm.onUsernameChange("alex_r")
    vm.onDateOfBirthChange("2001-04-10")
    vm.onPolicyAcceptedChange(true)
    vm.submitSignup()

    assertNull(vm.uiState.value.usernameError)
    assertNull(vm.uiState.value.dobError)
    assertNull(vm.uiState.value.policyError)
    assertTrue(vm.uiState.value.showNotConnectedNotice)
  }
}
