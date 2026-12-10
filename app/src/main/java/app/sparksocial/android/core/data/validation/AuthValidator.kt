package app.sparksocial.android.core.data.validation

import java.time.LocalDate
import java.time.Period
import java.time.format.DateTimeFormatter
import java.time.format.ResolverStyle

sealed interface ValidationResult {
  data object Valid : ValidationResult
  data class Invalid(val reason: ValidationReason) : ValidationResult

  val isValid: Boolean
    get() = this is Valid
}

enum class ValidationReason {
  EMAIL_REQUIRED,
  EMAIL_INVALID,
  PASSWORD_REQUIRED,
  PASSWORD_TOO_SHORT,
  CONFIRM_PASSWORD_REQUIRED,
  PASSWORDS_DO_NOT_MATCH,
  USERNAME_REQUIRED,
  USERNAME_TOO_SHORT,
  USERNAME_INVALID_CHARS,
  DOB_REQUIRED,
  DOB_INVALID_FORMAT,
  DOB_IN_FUTURE,
  DOB_UNDER_MINIMUM_AGE,
  POLICY_NOT_ACCEPTED,
}

object AuthValidator {
  private val EMAIL_REGEX =
    Regex("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$")
  private val USERNAME_REGEX = Regex("^[A-Za-z0-9._]+$")
  private val STRICT_DATE_FORMATTER: DateTimeFormatter =
    DateTimeFormatter.ofPattern("uuuu-MM-dd").withResolverStyle(ResolverStyle.STRICT)

  const val MIN_PASSWORD_LENGTH = 8
  const val MIN_USERNAME_LENGTH = 3
  const val MIN_AGE_YEARS = 13

  fun validateEmail(email: String): ValidationResult {
    val trimmed = email.trim()
    return when {
      trimmed.isEmpty() -> ValidationResult.Invalid(ValidationReason.EMAIL_REQUIRED)
      !EMAIL_REGEX.matches(trimmed) -> ValidationResult.Invalid(ValidationReason.EMAIL_INVALID)
      else -> ValidationResult.Valid
    }
  }

  fun validatePassword(password: String): ValidationResult {
    return when {
      password.isEmpty() -> ValidationResult.Invalid(ValidationReason.PASSWORD_REQUIRED)
      password.length < MIN_PASSWORD_LENGTH ->
        ValidationResult.Invalid(ValidationReason.PASSWORD_TOO_SHORT)
      else -> ValidationResult.Valid
    }
  }

  fun validateConfirmPassword(password: String, confirmPassword: String): ValidationResult {
    return when {
      confirmPassword.isEmpty() ->
        ValidationResult.Invalid(ValidationReason.CONFIRM_PASSWORD_REQUIRED)
      password != confirmPassword ->
        ValidationResult.Invalid(ValidationReason.PASSWORDS_DO_NOT_MATCH)
      else -> ValidationResult.Valid
    }
  }

  fun validateUsername(username: String): ValidationResult {
    val trimmed = username.trim()
    return when {
      trimmed.isEmpty() -> ValidationResult.Invalid(ValidationReason.USERNAME_REQUIRED)
      trimmed.length < MIN_USERNAME_LENGTH ->
        ValidationResult.Invalid(ValidationReason.USERNAME_TOO_SHORT)
      !USERNAME_REGEX.matches(trimmed) ->
        ValidationResult.Invalid(ValidationReason.USERNAME_INVALID_CHARS)
      else -> ValidationResult.Valid
    }
  }

  fun validateDateOfBirth(
    dob: String,
    today: LocalDate = LocalDate.now(),
  ): ValidationResult {
    val trimmed = dob.trim()
    if (trimmed.isEmpty()) {
      return ValidationResult.Invalid(ValidationReason.DOB_REQUIRED)
    }
    val parsed =
      try {
        LocalDate.parse(trimmed, STRICT_DATE_FORMATTER)
      } catch (_: Exception) {
        return ValidationResult.Invalid(ValidationReason.DOB_INVALID_FORMAT)
      }
    if (parsed.isAfter(today)) {
      return ValidationResult.Invalid(ValidationReason.DOB_IN_FUTURE)
    }
    val age = Period.between(parsed, today).years
    if (age < MIN_AGE_YEARS) {
      return ValidationResult.Invalid(ValidationReason.DOB_UNDER_MINIMUM_AGE)
    }
    return ValidationResult.Valid
  }

  fun validatePolicyAccepted(accepted: Boolean): ValidationResult {
    return if (accepted) {
      ValidationResult.Valid
    } else {
      ValidationResult.Invalid(ValidationReason.POLICY_NOT_ACCEPTED)
    }
  }
}
