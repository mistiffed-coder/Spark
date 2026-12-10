package app.sparksocial.android.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.defaultMinSize
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sparksocial.android.R
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun SignupScreen(
  onBackToLogin: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: SignupViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .verticalScroll(rememberScrollState())
        .padding(horizontal = SparkSpacing.lg, vertical = SparkSpacing.md),
    contentAlignment = Alignment.TopCenter,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 480.dp),
    ) {
      Text(
        text = stringResource(R.string.auth_step_indicator, uiState.step, 2),
        style = MaterialTheme.typography.labelLarge,
        color = MaterialTheme.colorScheme.primary,
      )
      Spacer(modifier = Modifier.height(SparkSpacing.xs))
      LinearProgressIndicator(
        progress = { if (uiState.step == 1) 0.5f else 1f },
        modifier = Modifier.fillMaxWidth(),
      )

      Spacer(modifier = Modifier.height(SparkSpacing.lg))

      if (uiState.step == 1) {
        OutlinedTextField(
          value = uiState.email,
          onValueChange = viewModel::onEmailChange,
          label = { Text(stringResource(R.string.auth_email_label)) },
          placeholder = { Text(stringResource(R.string.auth_email_placeholder)) },
          isError = uiState.emailError != null,
          supportingText =
            uiState.emailError?.let { reason ->
              { Text(stringResource(reason.toErrorRes())) }
            },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Email,
              imeAction = ImeAction.Next,
            ),
          modifier = Modifier.fillMaxWidth().testTag("signup_email_input"),
        )

        Spacer(modifier = Modifier.height(SparkSpacing.sm))

        OutlinedTextField(
          value = uiState.password,
          onValueChange = viewModel::onPasswordChange,
          label = { Text(stringResource(R.string.auth_password_label)) },
          isError = uiState.passwordError != null,
          supportingText =
            uiState.passwordError?.let { reason ->
              { Text(stringResource(reason.toErrorRes())) }
            },
          singleLine = true,
          visualTransformation =
            if (uiState.passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
          trailingIcon = {
            IconButton(onClick = viewModel::togglePasswordVisibility) {
              Icon(
                imageVector =
                  if (uiState.passwordVisible) {
                    Icons.Outlined.VisibilityOff
                  } else {
                    Icons.Outlined.Visibility
                  },
                contentDescription =
                  stringResource(
                    if (uiState.passwordVisible) R.string.auth_hide_password else R.string.auth_show_password,
                  ),
              )
            }
          },
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Next,
            ),
          modifier = Modifier.fillMaxWidth().testTag("signup_password_input"),
        )

        Spacer(modifier = Modifier.height(SparkSpacing.sm))

        OutlinedTextField(
          value = uiState.confirmPassword,
          onValueChange = viewModel::onConfirmPasswordChange,
          label = { Text(stringResource(R.string.auth_confirm_password_label)) },
          isError = uiState.confirmPasswordError != null,
          supportingText =
            uiState.confirmPasswordError?.let { reason ->
              { Text(stringResource(reason.toErrorRes())) }
            },
          singleLine = true,
          visualTransformation =
            if (uiState.confirmPasswordVisible) {
              VisualTransformation.None
            } else {
              PasswordVisualTransformation()
            },
          trailingIcon = {
            IconButton(onClick = viewModel::toggleConfirmPasswordVisibility) {
              Icon(
                imageVector =
                  if (uiState.confirmPasswordVisible) {
                    Icons.Outlined.VisibilityOff
                  } else {
                    Icons.Outlined.Visibility
                  },
                contentDescription =
                  stringResource(
                    if (uiState.confirmPasswordVisible) R.string.auth_hide_password else R.string.auth_show_password,
                  ),
              )
            }
          },
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Password,
              imeAction = ImeAction.Done,
            ),
          modifier = Modifier.fillMaxWidth().testTag("signup_confirm_input"),
        )

        Spacer(modifier = Modifier.height(SparkSpacing.lg))

        Button(
          onClick = viewModel::continueToStepTwo,
          modifier = Modifier.fillMaxWidth().testTag("signup_continue_button"),
        ) {
          Text(stringResource(R.string.auth_continue_button))
        }
      } else {
        OutlinedTextField(
          value = uiState.username,
          onValueChange = viewModel::onUsernameChange,
          label = { Text(stringResource(R.string.auth_username_label)) },
          isError = uiState.usernameError != null,
          supportingText = {
            Text(
              stringResource(
                uiState.usernameError?.toErrorRes() ?: R.string.auth_username_helper,
              ),
            )
          },
          singleLine = true,
          keyboardOptions = KeyboardOptions(imeAction = ImeAction.Next),
          modifier = Modifier.fillMaxWidth().testTag("signup_username_input"),
        )

        Spacer(modifier = Modifier.height(SparkSpacing.sm))

        OutlinedTextField(
          value = uiState.dateOfBirth,
          onValueChange = viewModel::onDateOfBirthChange,
          label = { Text(stringResource(R.string.auth_dob_label)) },
          placeholder = { Text("2000-01-15") },
          isError = uiState.dobError != null,
          supportingText = {
            Text(
              stringResource(
                uiState.dobError?.toErrorRes() ?: R.string.auth_dob_helper,
              ),
            )
          },
          singleLine = true,
          keyboardOptions =
            KeyboardOptions(
              keyboardType = KeyboardType.Number,
              imeAction = ImeAction.Done,
            ),
          modifier = Modifier.fillMaxWidth().testTag("signup_dob_input"),
        )

        Spacer(modifier = Modifier.height(SparkSpacing.sm))

        Row(
          modifier =
            Modifier
              .fillMaxWidth()
              .defaultMinSize(minHeight = 48.dp)
              .toggleable(
                value = uiState.policyAccepted,
                onValueChange = viewModel::onPolicyAcceptedChange,
                role = Role.Checkbox,
              )
              .padding(vertical = SparkSpacing.xs),
          verticalAlignment = Alignment.CenterVertically,
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
        ) {
          Checkbox(
            checked = uiState.policyAccepted,
            onCheckedChange = null,
          )
          Text(
            text = stringResource(R.string.auth_policy_agree),
            style = MaterialTheme.typography.bodyMedium,
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.weight(1f),
          )
        }

        if (uiState.policyError != null) {
          Text(
            text = stringResource(uiState.policyError!!.toErrorRes()),
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.error,
            modifier = Modifier.padding(horizontal = SparkSpacing.xs),
          )
        }

        Spacer(modifier = Modifier.height(SparkSpacing.md))

        AnimatedVisibility(visible = uiState.showNotConnectedNotice) {
          Card(
            modifier = Modifier.fillMaxWidth().padding(bottom = SparkSpacing.md),
            colors =
              CardDefaults.cardColors(
                containerColor = MaterialTheme.colorScheme.secondaryContainer,
                contentColor = MaterialTheme.colorScheme.onSecondaryContainer,
              ),
          ) {
            Row(
              modifier = Modifier.padding(SparkSpacing.md),
              horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
              verticalAlignment = Alignment.CenterVertically,
            ) {
              Icon(imageVector = Icons.Outlined.Info, contentDescription = null)
              Text(
                text = stringResource(R.string.auth_signup_not_connected),
                style = MaterialTheme.typography.bodyMedium,
              )
            }
          }
        }

        Row(
          modifier = Modifier.fillMaxWidth(),
          horizontalArrangement = Arrangement.spacedBy(SparkSpacing.sm),
        ) {
          OutlinedButton(
            onClick = viewModel::backToStepOne,
            modifier = Modifier.weight(1f),
          ) {
            Text(stringResource(R.string.auth_back_step_button))
          }
          Button(
            onClick = viewModel::submitSignup,
            modifier = Modifier.weight(1f).testTag("signup_submit_button"),
          ) {
            Text(stringResource(R.string.auth_create_account_button))
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.md))

      TextButton(
        onClick = onBackToLogin,
        modifier = Modifier.fillMaxWidth(),
      ) {
        Text(stringResource(R.string.auth_back_to_login))
      }
    }
  }
}
