package com.example.saltpepper.shopping.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.Checkbox
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.compose.LifecycleEventEffect
import com.example.saltpepper.core.ui.component.button.ButtonVariant
import com.example.saltpepper.core.ui.component.button.CustomTextButton
import com.example.saltpepper.core.ui.component.screen.LoadingScreen
import com.example.saltpepper.core.ui.component.state.EmptyView
import com.example.saltpepper.core.ui.component.state.ErrorView
import com.example.saltpepper.core.ui.icon.SaltPepperIcons
import com.example.saltpepper.data.menu.model.ShoppingItem
import com.example.saltpepper.data.menu.model.ShoppingList
import com.example.saltpepper.shopping.viewmodel.ShoppingUiState
import com.example.saltpepper.shopping.viewmodel.ShoppingViewModel
import org.jetbrains.compose.resources.stringResource
import org.koin.compose.viewmodel.koinViewModel
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.error_dialog_title
import saltpepper.core.ui.generated.resources.retry_action
import saltpepper.core.ui.generated.resources.shopping_empty_message
import saltpepper.core.ui.generated.resources.shopping_have_action
import saltpepper.core.ui.generated.resources.shopping_send_action
import saltpepper.core.ui.generated.resources.shopping_send_success
import saltpepper.core.ui.generated.resources.shopping_tab

@Composable
fun ShoppingScreen(
    modifier: Modifier = Modifier,
    viewModel: ShoppingViewModel = koinViewModel()
) {
    val state by viewModel.uiState.collectAsState()

    LifecycleEventEffect(Lifecycle.Event.ON_RESUME) {
        viewModel.refresh()
    }

    Column(
        modifier = modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Text(
            text = stringResource(Res.string.shopping_tab),
            style = MaterialTheme.typography.headlineMedium,
            modifier = Modifier.semantics { heading() }
        )
        when (val current = state) {
            ShoppingUiState.Loading -> LoadingScreen(Modifier.weight(1f))

            is ShoppingUiState.Error -> {
                val previous = current.previousList
                if (previous == null) {
                    ErrorView(
                        title = stringResource(Res.string.error_dialog_title),
                        message = current.message,
                        isFullSize = true,
                        textButton = stringResource(Res.string.retry_action),
                        buttonAction = viewModel::refresh
                    )
                } else {
                    ShoppingListContent(
                        modifier = Modifier.weight(1f),
                        list = previous,
                        message = current.message,
                        onRetry = viewModel::refresh,
                        onToggleChecked = {},
                        onToggleHave = {},
                        onSend = {}
                    )
                }
            }

            is ShoppingUiState.Success -> {
                if (current.list.items.isEmpty()) {
                    EmptyView(
                        title = stringResource(Res.string.shopping_empty_message),
                        imageId = SaltPepperIcons.Calories,
                        isFullSize = true,
                        message = null
                    )
                } else {
                    ShoppingListContent(
                        modifier = Modifier.weight(1f),
                        list = current.list,
                        isSending = current.isSending,
                        message = current.message,
                        sent = current.sent,
                        onToggleChecked = viewModel::toggleChecked,
                        onToggleHave = viewModel::toggleHave,
                        onSend = viewModel::send
                    )
                }
            }
        }
    }
}

@Composable
private fun ShoppingListContent(
    modifier: Modifier = Modifier,
    list: ShoppingList,
    isSending: Boolean = false,
    sent: Boolean = false,
    message: String? = null,
    onRetry: (() -> Unit)? = null,
    onToggleChecked: (ShoppingItem) -> Unit,
    onToggleHave: (ShoppingItem) -> Unit,
    onSend: () -> Unit
) {
    LazyColumn(
        modifier = modifier,
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        message?.let {
            item {
                Text(text = it, color = MaterialTheme.colorScheme.error)
                onRetry?.let { retry ->
                    CustomTextButton(
                        text = stringResource(Res.string.retry_action),
                        buttonVariant = ButtonVariant.MEDIUM,
                        onClick = retry
                    )
                }
            }
        }
        list.items.groupBy { it.aisle }.forEach { (aisle, aisleItems) ->
            if (aisle.isNotBlank()) {
                item(key = "aisle_$aisle") {
                    Text(
                        text = aisle,
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.semantics { heading() }
                    )
                }
            }
            items(aisleItems, key = { it.key }) { item ->
                ShoppingItemRow(
                    item = item,
                    onToggleChecked = { onToggleChecked(item) },
                    onToggleHave = { onToggleHave(item) },
                    enabled = onRetry == null
                )
            }
        }
        item {
            CustomTextButton(
                text = stringResource(Res.string.shopping_send_action),
                buttonVariant = ButtonVariant.MEDIUM,
                onClick = onSend,
                enabled = !isSending && onRetry == null
            )
            if (sent) Text(text = stringResource(Res.string.shopping_send_success))
        }
    }
}

@Composable
private fun ShoppingItemRow(
    item: ShoppingItem,
    enabled: Boolean,
    onToggleChecked: () -> Unit,
    onToggleHave: () -> Unit
) {
    Row(
        modifier = Modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        Checkbox(checked = item.checked, onCheckedChange = { onToggleChecked() }, enabled = enabled)
        Column(Modifier.weight(1f)) {
            Text(
                text = item.name,
                textDecoration = if (item.checked || item.have) TextDecoration.LineThrough else null
            )
            val quantity = listOfNotNull(item.quantity?.formatQuantity(), item.unit).joinToString(" ")
            if (quantity.isNotBlank()) {
                Text(text = quantity, style = MaterialTheme.typography.bodySmall)
            }
        }
        CustomTextButton(
            text = stringResource(Res.string.shopping_have_action),
            buttonVariant = ButtonVariant.MEDIUM,
            onClick = onToggleHave,
            enabled = enabled && !item.have
        )
    }
}

private fun Double.formatQuantity(): String =
    if (this % 1.0 == 0.0) toLong().toString() else ((this * 100).toLong() / 100.0).toString()
