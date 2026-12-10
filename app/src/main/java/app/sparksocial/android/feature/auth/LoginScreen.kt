package app.sparksocial.android.feature.auth

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Visibility
import androidx.compose.material.icons.outlined.VisibilityOff
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import app.sparksocial.android.R
import app.sparksocial.android.core.designsystem.SparkAmber
import app.sparksocial.android.core.designsystem.SparkIndigo
import app.sparksocial.android.core.designsystem.SparkSpacing

@Composable
fun LoginScreen(
  onNavigateToSignup: () -> Unit,
  onPreviewApp: () -> Unit,
  modifier: Modifier = Modifier,
  viewModel: LoginViewModel = viewModel(),
) {
  val uiState by viewModel.uiState.collectAsStateWithLifecycle()

  Box(
    modifier =
      modifier
        .fillMaxSize()
        .windowInsetsPadding(WindowInsets.safeDrawing)
        .verticalScroll(rememberScrollState())
        .padding(horizontal = SparkSpacing.lg, vertical = SparkSpacing.xl),
    contentAlignment = Alignment.Center,
  ) {
    Column(
      modifier = Modifier.fillMaxWidth().widthIn(max = 460.dp),
      horizontalAlignment = Alignment.CenterHorizontally,
    ) {
      Surface(
        modifier = Modifier.size(68.dp),
        shape = MaterialTheme.shapes.large,
        color = SparkIndigo,
        tonalElevation = 4.dp,
      ) {
        Box(contentAlignment = Alignment.Center) {
          Canvas(modifier = Modifier.size(36.dp)) {
            val w = size.width
            val h = size.height
            val cx = w / 2f
            val cy = h / 2f
            val inner = w * 0.14f
            val sparkPath =
              Path().apply {
                moveTo(cx, 0f)
                lineTo(cx + inner, cy - inner)
                lineTo(w, cy)
                lineTo(cx + inner, cy + inner)
                lineTo(cx, h)
                lineTo(cx - inner, cy + inner)
                lineTo(0f, cy)
                lineTo(cx - inner, cy - inner)
                close()
              }
            drawPath(path = sparkPath, color = SparkAmber)
          }
        }
      }

      Spacer(modifier = Modifier.height(SparkSpacing.md))

      Text(
        text = stringResource(R.string.auth_welcome_title),
        style = MaterialTheme.typography.headlineMedium,
        color = MaterialTheme.colorScheme.onSurface,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.xxs))

      Text(
        text = stringResource(R.string.auth_welcome_subtitle),
        style = MaterialTheme.typography.bodyMedium,
        color = MaterialTheme.colorScheme.onSurfaceVariant,
        textAlign = TextAlign.Center,
      )

      Spacer(modifier = Modifier.height(SparkSpacing.lg))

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
        modifier = Modifier.fillMaxWidth().testTag("login_email_input"),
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
          IconButton(
            onClick = viewModel::togglePasswordVisibility,
            modifier = Modifier.testTag("login_password_toggle"),
          ) {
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
            imeAction = ImeAction.Done,
          ),
        keyboardActions = KeyboardActions(onDone = { viewModel.submitLogin() }),
        modifier = Modifier.fillMaxWidth().testTag("login_password_input"),
      )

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
              text = stringResource(R.string.auth_signin_not_connected),
              style = MaterialTheme.typography.bodyMedium,
            )
          }
        }
      }

      Button(
        onClick = viewModel::submitLogin,
        modifier = Modifier.fillMaxWidth().testTag("login_submit_button"),
      ) {
        Text(stringResource(R.string.auth_sign_in_button))
      }

      Spacer(modifier = Modifier.height(SparkSpacing.sm))

      TextButton(
        onClick = onNavigateToSignup,
        modifier = Modifier.fillMaxWidth().testTag("login_signup_button"),
      ) {
        Text(stringResource(R.string.auth_go_to_signup))
      }

      Spacer(modifier = Modifier.height(SparkSpacing.md))
      HorizontalDivider(color = MaterialTheme.colorScheme.outlineVariant)
      Spacer(modifier = Modifier.height(SparkSpacing.md))

      FilledTonalButton(
        onClick = onPreviewApp,
        modifier = Modifier.fillMaxWidth().testTag("login_preview_button"),
      ) {
        Text(stringResource(R.string.auth_preview_button))
      }
    }
  }
}
