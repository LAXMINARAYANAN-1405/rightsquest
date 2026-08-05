package com.rightsquest.app.ui.auth

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CheckCircle
import androidx.compose.material.icons.filled.Email
import androidx.compose.material.icons.filled.Visibility
import androidx.compose.material.icons.filled.VisibilityOff
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusDirection
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.LocalFocusManager
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.AnnotatedString
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.rightsquest.app.R
import com.rightsquest.app.ui.components.*
import com.rightsquest.app.ui.theme.AuthBackground
import com.rightsquest.app.ui.theme.AuthTextPrimary
import com.rightsquest.app.ui.theme.AuthTextSecondary
import com.rightsquest.app.ui.theme.ErrorRed
import com.rightsquest.app.ui.theme.MutedBlue
import com.rightsquest.app.ui.theme.PrimaryBlue
import com.rightsquest.app.ui.theme.RightsQuestTextStyles
import com.rightsquest.app.ui.theme.RqWhite
import com.rightsquest.app.ui.theme.SuccessGreen

/**
 * Screen 05 — Login Screen
 */
@Composable
fun LoginScreen(
    onLoginSuccess: () -> Unit,
    onNavigateRegister: () -> Unit,
    onNavigateForgotPassword: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.success) {
        if (uiState.success) {
            viewModel.clearState()
            onLoginSuccess()
        }
    }

    AuthScaffold(
        title = stringResource(R.string.login_title),
        subtitle = stringResource(R.string.login_subtitle),
    ) {
        RightsQuestTextField(
            value = email,
            onValueChange = { email = it },
            label = stringResource(R.string.field_email),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Email,
                imeAction = ImeAction.Next
            ),
            keyboardActions = KeyboardActions(onNext = { focusManager.moveFocus(FocusDirection.Down) })
        )

        Spacer(modifier = Modifier.height(16.dp))

        RightsQuestTextField(
            value = password,
            onValueChange = { password = it },
            label = stringResource(R.string.field_password),
            visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
            keyboardOptions = KeyboardOptions(
                keyboardType = KeyboardType.Password,
                imeAction = ImeAction.Done
            ),
            keyboardActions = KeyboardActions(onDone = { focusManager.clearFocus() }),
            trailingIcon = {
                IconButton(onClick = { passwordVisible = !passwordVisible }) {
                    Icon(
                        imageVector = if (passwordVisible) Icons.Default.Visibility else Icons.Default.VisibilityOff,
                        contentDescription = null,
                        tint = MutedBlue
                    )
                }
            }
        )

        Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.CenterEnd) {
            TextButton(onClick = onNavigateForgotPassword) {
                Text(
                    text = stringResource(R.string.login_forgot_password),
                    style = RightsQuestTextStyles.cardSubtitle.copy(
                        color = PrimaryBlue,
                        fontWeight = FontWeight.Medium
                    )
                )
            }
        }

        Spacer(modifier = Modifier.height(12.dp))

        RightsQuestPrimaryButton(
            text = stringResource(R.string.action_login),
            onClick = { viewModel.login(email.trim(), password) },
            isLoading = uiState.isLoading,
            enabled = email.isNotBlank() && password.isNotBlank()
        )

        if (uiState.errorMessage != null) {
            Text(
                text = uiState.errorMessage!!,
                color = ErrorRed,
                modifier = Modifier.padding(top = 8.dp),
                style = RightsQuestTextStyles.cardSubtitle
            )
        }

        Spacer(modifier = Modifier.height(24.dp))

        OrDivider()

        Spacer(modifier = Modifier.height(24.dp))

        RightsQuestOutlinedButton(
            text = stringResource(R.string.login_google),
            onClick = { triggerGoogleSignIn(context, coroutineScope, viewModel) },
            icon = {
                Icon(
                    painter = androidx.compose.ui.res.painterResource(R.drawable.ic_google),
                    contentDescription = null,
                    modifier = Modifier.size(20.dp),
                    tint = Color.Unspecified
                )
            }
        )

        Spacer(modifier = Modifier.height(32.dp))

        AnnotatedClickableText(
            prompt = stringResource(R.string.login_signup_prompt),
            action = stringResource(R.string.login_signup_action),
            onClick = onNavigateRegister
        )
    }
}

/**
 * Screen 06 — Forgot Password Screen
 */
@Composable
fun ForgotPasswordScreen(
    onBack: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var email by remember { mutableStateOf("") }

    AuthScaffold(
        onBack = onBack,
        title = if (uiState.resetEmailSent) "" else stringResource(R.string.forgot_password_title),
        subtitle = if (uiState.resetEmailSent) "" else stringResource(R.string.forgot_password_subtitle),
    ) {
        if (uiState.resetEmailSent) {
            Column(
                modifier = Modifier.fillMaxWidth(),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Icon(
                    imageVector = Icons.Default.CheckCircle,
                    contentDescription = null,
                    tint = SuccessGreen,
                    modifier = Modifier.size(80.dp)
                )
                Spacer(modifier = Modifier.height(24.dp))
                Text(
                    text = stringResource(R.string.forgot_password_success_title),
                    style = RightsQuestTextStyles.onboardingHeading,
                    color = RqWhite
                )
                Spacer(modifier = Modifier.height(12.dp))
                Text(
                    text = stringResource(R.string.forgot_password_success_subtitle, email),
                    style = RightsQuestTextStyles.subheading,
                    color = MutedBlue,
                    textAlign = TextAlign.Center
                )
                Spacer(modifier = Modifier.height(40.dp))
                RightsQuestPrimaryButton(
                    text = stringResource(R.string.forgot_password_back_login),
                    onClick = onBack
                )
            }
        } else {
            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                Icon(
                    imageVector = Icons.Default.Email,
                    contentDescription = null,
                    tint = PrimaryBlue,
                    modifier = Modifier.size(64.dp)
                )
                Spacer(modifier = Modifier.height(32.dp))
                RightsQuestTextField(
                    value = email,
                    onValueChange = { email = it },
                    label = stringResource(R.string.field_email),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Email)
                )
                Spacer(modifier = Modifier.height(24.dp))
                RightsQuestPrimaryButton(
                    text = stringResource(R.string.forgot_password_send),
                    onClick = { viewModel.resetPassword(email.trim()) },
                    isLoading = uiState.isLoading,
                    enabled = email.isNotBlank()
                )
                if (uiState.errorMessage != null) {
                    Text(
                        text = uiState.errorMessage!!,
                        color = ErrorRed,
                        modifier = Modifier.padding(top = 8.dp),
                        style = RightsQuestTextStyles.cardSubtitle
                    )
                }
            }
        }
    }
}

/**
 * Screen 07 — Register Screen (light premium auth UI)
 */
@Composable
fun RegisterScreen(
    onRegisterSuccess: () -> Unit,
    onNavigateLogin: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var name by remember { mutableStateOf("") }
    var email by remember { mutableStateOf("") }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    val focusManager = LocalFocusManager.current
    val scrollState = rememberScrollState()
    val context = LocalContext.current
    val coroutineScope = rememberCoroutineScope()

    LaunchedEffect(uiState.registrationSuccess, uiState.success) {
        if (uiState.registrationSuccess || uiState.success) {
            viewModel.clearState()
            onRegisterSuccess()
        }
    }

    val canSubmit = name.isNotBlank() &&
        email.isNotBlank() &&
        password.length >= 8

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(AuthBackground),
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(scrollState)
                .padding(horizontal = 24.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
        ) {
            Spacer(modifier = Modifier.height(40.dp))

            RightsQuestLogo(
                size = 72.dp,
                emojiSize = 36,
                cornerRadius = 16.dp,
            )

            Spacer(modifier = Modifier.height(28.dp))

            Text(
                text = stringResource(R.string.register_title),
                fontSize = 28.sp,
                fontWeight = FontWeight.Bold,
                color = AuthTextPrimary,
                textAlign = TextAlign.Center,
            )

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.register_subtitle),
                fontSize = 15.sp,
                color = AuthTextSecondary,
                textAlign = TextAlign.Center,
                lineHeight = 22.sp,
                modifier = Modifier.padding(horizontal = 8.dp),
            )

            Spacer(modifier = Modifier.height(32.dp))

            AuthLightTextField(
                value = name,
                onValueChange = { name = it },
                label = stringResource(R.string.field_name),
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            AuthLightTextField(
                value = email,
                onValueChange = { email = it },
                label = stringResource(R.string.field_email),
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Email,
                    imeAction = ImeAction.Next,
                ),
                keyboardActions = KeyboardActions(
                    onNext = { focusManager.moveFocus(FocusDirection.Down) },
                ),
            )

            Spacer(modifier = Modifier.height(16.dp))

            AuthLightTextField(
                value = password,
                onValueChange = { password = it },
                label = stringResource(R.string.field_password),
                visualTransformation = if (passwordVisible) {
                    VisualTransformation.None
                } else {
                    PasswordVisualTransformation()
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Password,
                    imeAction = ImeAction.Done,
                ),
                keyboardActions = KeyboardActions(
                    onDone = { focusManager.clearFocus() },
                ),
                trailingIcon = {
                    IconButton(onClick = { passwordVisible = !passwordVisible }) {
                        Icon(
                            imageVector = if (passwordVisible) {
                                Icons.Default.Visibility
                            } else {
                                Icons.Default.VisibilityOff
                            },
                            contentDescription = if (passwordVisible) {
                                "Hide password"
                            } else {
                                "Show password"
                            },
                            tint = AuthTextSecondary,
                        )
                    }
                },
            )

            if (uiState.errorMessage != null) {
                Text(
                    text = uiState.errorMessage!!,
                    color = ErrorRed,
                    fontSize = 13.sp,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(top = 12.dp),
                )
            }

            Spacer(modifier = Modifier.height(24.dp))

            AuthLightPrimaryButton(
                text = stringResource(R.string.action_create_account),
                onClick = { viewModel.register(name.trim(), email.trim(), password) },
                isLoading = uiState.isLoading,
                enabled = canSubmit,
            )

            Spacer(modifier = Modifier.height(24.dp))

            AuthLightOrDivider()

            Spacer(modifier = Modifier.height(24.dp))

            AuthLightGoogleButton(
                onClick = { triggerGoogleSignIn(context, coroutineScope, viewModel) },
                enabled = !uiState.isLoading,
            )

            AuthLightFooterLink(
                prompt = stringResource(R.string.register_login_prompt),
                action = stringResource(R.string.register_login_action),
                onActionClick = onNavigateLogin,
            )

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

/**
 * Screen 08 — Profile Setup Screen
 */
@Composable
fun ProfileSetupScreen(
    onComplete: () -> Unit,
    viewModel: AuthViewModel = hiltViewModel(),
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    var displayName by remember { mutableStateOf("") }

    // Pre-fill name from registration if available
    LaunchedEffect(uiState.registrationName) {
        if (uiState.registrationName.isNotEmpty()) {
            displayName = uiState.registrationName
        }
    }

    LaunchedEffect(uiState.profileSaved) {
        if (uiState.profileSaved) {
            viewModel.clearState()
            onComplete()
        }
    }

    AuthScaffold(
        title = stringResource(R.string.profile_setup_title),
        subtitle = stringResource(R.string.profile_setup_subtitle),
    ) {
        Column(
            modifier = Modifier.fillMaxWidth(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(96.dp)
                    .background(PrimaryBlue, CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Text(
                    text = if (displayName.isNotEmpty()) displayName.take(2).uppercase() else "RQ",
                    style = RightsQuestTextStyles.display.copy(fontSize = 32.sp, fontWeight = FontWeight.Bold),
                    color = RqWhite
                )
            }
            Spacer(modifier = Modifier.height(40.dp))
            RightsQuestTextField(
                value = displayName,
                onValueChange = { displayName = it },
                label = stringResource(R.string.profile_setup_field_display_name)
            )
            Spacer(modifier = Modifier.height(32.dp))
            RightsQuestPrimaryButton(
                text = stringResource(R.string.profile_setup_action),
                onClick = { viewModel.saveProfile(displayName) },
                isLoading = uiState.isLoading,
                enabled = displayName.isNotBlank()
            )
        }
    }
}

@Composable
private fun AuthScaffold(
    onBack: (() -> Unit)? = null,
    title: String,
    subtitle: String,
    content: @Composable ColumnScope.() -> Unit
) {
    Box(modifier = Modifier.fillMaxSize()) {
        RightsQuestGradientBackground()
        
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 26.dp)
        ) {
            if (onBack != null) {
                IconButton(
                    onClick = onBack,
                    modifier = Modifier.padding(top = 12.dp, start = 0.dp)
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Filled.ArrowBack,
                        contentDescription = "Back",
                        tint = RqWhite
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(60.dp))
            }

            Spacer(modifier = Modifier.height(20.dp))

            if (title.isNotEmpty()) {
                Text(
                    text = title,
                    style = RightsQuestTextStyles.welcomeHeadline.copy(fontSize = 28.sp),
                    color = RqWhite
                )
                Spacer(modifier = Modifier.height(8.dp))
            }
            if (subtitle.isNotEmpty()) {
                Text(
                    text = subtitle,
                    style = RightsQuestTextStyles.welcomeSubheading,
                    color = MutedBlue
                )
                Spacer(modifier = Modifier.height(32.dp))
            }

            content()
            
            Spacer(modifier = Modifier.height(32.dp))
        }
    }
}

@Composable
private fun OrDivider() {
    Row(verticalAlignment = Alignment.CenterVertically) {
        HorizontalDivider(modifier = Modifier.weight(1f), color = RqWhite.copy(alpha = 0.15f))
        Text(
            text = stringResource(R.string.login_or),
            modifier = Modifier.padding(horizontal = 16.dp),
            style = RightsQuestTextStyles.cardSubtitle,
            color = MutedBlue
        )
        HorizontalDivider(modifier = Modifier.weight(1f), color = RqWhite.copy(alpha = 0.15f))
    }
}

@Composable
private fun AnnotatedClickableText(prompt: String, action: String, onClick: () -> Unit) {
    val annotatedString = buildAnnotatedString {
        append(prompt)
        pushStringAnnotation(tag = "action", annotation = "action")
        withStyle(style = SpanStyle(color = PrimaryBlue, fontWeight = FontWeight.Bold)) {
            append(action)
        }
        pop()
    }

    Box(modifier = Modifier.fillMaxWidth(), contentAlignment = Alignment.Center) {
        ClickableText(
            text = annotatedString,
            style = RightsQuestTextStyles.cardSubtitle.copy(color = MutedBlue),
            onClick = { offset ->
                annotatedString.getStringAnnotations(tag = "action", start = offset, end = offset)
                    .firstOrNull()?.let { onClick() }
            }
        )
    }
}
