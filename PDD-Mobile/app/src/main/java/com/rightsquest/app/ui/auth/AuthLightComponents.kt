package com.rightsquest.app.ui.auth

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.text.ClickableText
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.SpanStyle
import androidx.compose.ui.text.buildAnnotatedString
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.withStyle
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.rightsquest.app.R
import com.rightsquest.app.ui.theme.AuthFieldBorder
import com.rightsquest.app.ui.theme.AuthFieldBorderFocused
import com.rightsquest.app.ui.theme.AuthPrimaryBlue
import com.rightsquest.app.ui.theme.AuthSurfaceWhite
import com.rightsquest.app.ui.theme.AuthTextPrimary
import com.rightsquest.app.ui.theme.AuthTextSecondary
import com.rightsquest.app.ui.theme.ErrorRed

private val FieldShape = RoundedCornerShape(14.dp)
private val ButtonShape = RoundedCornerShape(14.dp)

@Composable
fun AuthLightTextField(
    value: String,
    onValueChange: (String) -> Unit,
    label: String,
    modifier: Modifier = Modifier,
    visualTransformation: VisualTransformation = VisualTransformation.None,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    trailingIcon: @Composable (() -> Unit)? = null,
    singleLine: Boolean = true,
    error: String? = null,
) {
    Column(modifier = modifier.fillMaxWidth()) {
        OutlinedTextField(
            value = value,
            onValueChange = onValueChange,
            modifier = Modifier
                .fillMaxWidth()
                .height(56.dp),
            label = {
                Text(text = label, color = AuthTextSecondary)
            },
            visualTransformation = visualTransformation,
            keyboardOptions = keyboardOptions,
            keyboardActions = keyboardActions,
            trailingIcon = trailingIcon,
            singleLine = singleLine,
            shape = FieldShape,
            isError = error != null,
            colors = OutlinedTextFieldDefaults.colors(
                focusedTextColor = Color.Black,
                unfocusedTextColor = Color.Black,
                disabledTextColor = Color.Black.copy(alpha = 0.6f),
                errorTextColor = Color.Black,
                focusedContainerColor = Color.White,
                unfocusedContainerColor = Color.White,
                disabledContainerColor = Color.White,
                errorContainerColor = Color.White,
                focusedBorderColor = AuthFieldBorderFocused,
                unfocusedBorderColor = AuthFieldBorder,
                disabledBorderColor = AuthFieldBorder,
                errorBorderColor = ErrorRed,
                focusedLabelColor = AuthPrimaryBlue,
                unfocusedLabelColor = AuthTextSecondary,
                errorLabelColor = ErrorRed,
                cursorColor = AuthPrimaryBlue,
                focusedPlaceholderColor = AuthTextSecondary,
                unfocusedPlaceholderColor = AuthTextSecondary,
            ),
        )
        if (error != null) {
            Text(
                text = error,
                color = ErrorRed,
                fontSize = 12.sp,
                modifier = Modifier.padding(top = 4.dp, start = 4.dp),
            )
        }
    }
}

@Composable
fun AuthLightPrimaryButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
    isLoading: Boolean = false,
) {
    Button(
        onClick = onClick,
        enabled = enabled && !isLoading,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = ButtonShape,
        colors = ButtonDefaults.buttonColors(
            containerColor = AuthPrimaryBlue,
            contentColor = Color.White,
            disabledContainerColor = AuthPrimaryBlue.copy(alpha = 0.4f),
            disabledContentColor = Color.White.copy(alpha = 0.7f),
        ),
        elevation = ButtonDefaults.buttonElevation(
            defaultElevation = 0.dp,
            pressedElevation = 0.dp,
        ),
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(22.dp),
                color = Color.White,
                strokeWidth = 2.dp,
            )
        } else {
            Text(
                text = text,
                fontSize = 16.sp,
                fontWeight = FontWeight.SemiBold,
            )
        }
    }
}

@Composable
fun AuthLightGoogleButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true,
) {
    OutlinedButton(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
            .fillMaxWidth()
            .height(54.dp),
        shape = ButtonShape,
        border = BorderStroke(1.dp, AuthFieldBorder),
        colors = ButtonDefaults.outlinedButtonColors(
            containerColor = AuthSurfaceWhite,
            contentColor = AuthTextPrimary,
        ),
    ) {
        Row(
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.Center,
        ) {
            Icon(
                painter = painterResource(R.drawable.ic_google),
                contentDescription = null,
                modifier = Modifier.size(24.dp),
                tint = Color.Unspecified,
            )
            Spacer(modifier = Modifier.width(12.dp))
            Text(
                text = stringResource(R.string.login_google),
                fontSize = 15.sp,
                fontWeight = FontWeight.Medium,
                color = AuthTextPrimary,
            )
        }
    }
}

@Composable
fun AuthLightOrDivider(modifier: Modifier = Modifier) {
    Row(
        modifier = modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = AuthFieldBorder,
            thickness = 1.dp,
        )
        Text(
            text = stringResource(R.string.login_or).uppercase(),
            modifier = Modifier.padding(horizontal = 16.dp),
            fontSize = 12.sp,
            fontWeight = FontWeight.Medium,
            color = AuthTextSecondary,
            letterSpacing = 1.sp,
        )
        HorizontalDivider(
            modifier = Modifier.weight(1f),
            color = AuthFieldBorder,
            thickness = 1.dp,
        )
    }
}

@Composable
fun AuthLightFooterLink(
    prompt: String,
    action: String,
    onActionClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val annotated = buildAnnotatedString {
        append(prompt)
        pushStringAnnotation(tag = "action", annotation = "login")
        withStyle(SpanStyle(color = AuthPrimaryBlue, fontWeight = FontWeight.SemiBold)) {
            append(action)
        }
        pop()
    }

    ClickableText(
        text = annotated,
        style = androidx.compose.ui.text.TextStyle(
            fontSize = 14.sp,
            color = AuthTextSecondary,
            textAlign = TextAlign.Center,
        ),
        modifier = modifier
            .fillMaxWidth()
            .padding(vertical = 16.dp),
        onClick = { offset ->
            annotated.getStringAnnotations(tag = "action", start = offset, end = offset)
                .firstOrNull()
                ?.let { onActionClick() }
        },
    )
}
