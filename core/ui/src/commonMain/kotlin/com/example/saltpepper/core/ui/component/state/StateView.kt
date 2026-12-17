package com.example.saltpepper.core.ui.component.state

import androidx.compose.foundation.Image
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.component.button.PrimaryButton
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import org.jetbrains.compose.resources.DrawableResource
import org.jetbrains.compose.resources.painterResource
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.error_dialog_title
import saltpepper.core.ui.generated.resources.retry_action
import saltpepper.core.ui.generated.resources.session_restore_error

@Composable
fun StateView(
    modifier: Modifier = Modifier,
    title: String,
    imageId: DrawableResource? = null,
    isFullSize: Boolean = true,
    message: String? = null,
    textButton: String? = null,
    buttonAction: () -> Unit = {}
) {
    Column(
        modifier = modifier.then(
            if (isFullSize) {
                Modifier
                    .fillMaxSize()
                    .padding(horizontal = 32.dp, vertical = 24.dp)
                    .imePadding()
                    .verticalScroll(rememberScrollState())
            } else {
                Modifier.padding(horizontal = 16.dp, vertical = 24.dp)
            }
        ),
        verticalArrangement = Arrangement.Center,
        horizontalAlignment = Alignment.CenterHorizontally,
    ) {
        imageId?.let {
            Image(
                modifier = Modifier.size(180.dp),
                painter = painterResource(it),
                contentDescription = null,
            )
            Spacer(modifier = Modifier.height(16.dp))
        }
        Text(
            modifier = Modifier.semantics { heading() },
            text = title,
            color = MaterialTheme.colorScheme.onSurface,
            style = MaterialTheme.typography.headlineSmall,
            textAlign = TextAlign.Center,
        )
        message?.let {
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = message,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                style = MaterialTheme.typography.bodyLarge,
                textAlign = TextAlign.Center,
            )
        }
        Spacer(modifier = Modifier.height(20.dp))
        textButton?.let {
            PrimaryButton(
                text = textButton,
                onClick = { buttonAction() }
            )
        }
    }
}

@Preview
@Composable
private fun WithoutRetryPreview() {
    SaltPepperTheme {
        StateView(
            title = stringResource(Res.string.error_dialog_title),
            message = stringResource(Res.string.session_restore_error),
            imageId = SaltPepperIcons.Logomark
        )
    }
}

@Preview
@Composable
private fun WithRetryPreview() {
    SaltPepperTheme {
        StateView(
            title = stringResource(Res.string.error_dialog_title),
            message = stringResource(Res.string.session_restore_error),
            imageId = SaltPepperIcons.Logomark,
            textButton = stringResource(Res.string.retry_action),
            buttonAction = {}
        )
    }
}