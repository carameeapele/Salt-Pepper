package com.example.saltpepper.core.ui.component.button

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.CircularProgressIndicator
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.login_button_text

@Composable
fun PrimaryButton(
    modifier: Modifier = Modifier,
    buttonVariant: ButtonVariant = ButtonVariant.MEDIUM,
    onClick: () -> Unit,
    text: String,
    containerColor: Color = MaterialTheme.colorScheme.primary,
    contentColor: Color = MaterialTheme.colorScheme.onPrimary,
    leftIcon: DrawableResource? = null,
    rightIcon: DrawableResource? = null,
    enabled: Boolean = true,
    isLoading: Boolean = false
) {
    Button(
        modifier = modifier,
        onClick = onClick,
        shape = RoundedCornerShape(buttonVariant.cornerRadius),
        colors = ButtonDefaults.buttonColors(
            containerColor = containerColor,
            contentColor = contentColor
        ),
        contentPadding = PaddingValues(
            horizontal = buttonVariant.horizontalPadding,
            vertical = buttonVariant.verticalPadding
        ),
        enabled = enabled
    ) {
        if (isLoading) {
            CircularProgressIndicator(
                modifier = Modifier.size(buttonVariant.iconSize),
                color = contentColor,
                strokeWidth = 2.dp
            )
        } else {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.Center
            ) {
                if (leftIcon != null) {
                    Icon(
                        painter = painterResource(leftIcon),
                        contentDescription = null,
                        modifier = Modifier.size(buttonVariant.iconSize)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                }
                Text(
                    text = text,
                    fontSize = buttonVariant.textSize,
                    fontWeight = FontWeight.SemiBold
                )
                if (rightIcon != null) {
                    Spacer(modifier = Modifier.width(8.dp))
                    Icon(
                        painter = painterResource(rightIcon),
                        contentDescription = null,
                        modifier = Modifier.size(buttonVariant.iconSize)
                    )
                }
            }

        }
    }
}

@Preview
@Composable
private fun GiantPrimaryButtonPreview() {
    SaltPepperTheme {
        PrimaryButton(
            onClick = { },
            text = stringResource(Res.string.login_button_text),
            buttonVariant = ButtonVariant.GIANT
        )
    }
}

@Preview
@Composable
private fun SmallPrimaryButtonPreview() {
    SaltPepperTheme {
        PrimaryButton(
            onClick = { },
            text = stringResource(Res.string.login_button_text),
            buttonVariant = ButtonVariant.SMALL
        )
    }
}