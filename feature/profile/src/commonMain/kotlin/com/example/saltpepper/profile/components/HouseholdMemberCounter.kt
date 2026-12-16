package com.example.saltpepper.profile.components

import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import com.example.saltpepper.core.ui.component.stepper.Stepper
import com.example.saltpepper.core.ui.theme.SaltPepperTheme

@Composable
fun HouseholdMemberCounter(
    modifier: Modifier = Modifier,
    label: String,
    count: Int,
    minimum: Int = 1,
    onChange: (Boolean) -> Unit
) {
    Row(
        modifier.fillMaxWidth(),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = label,
            modifier = modifier.weight(1f),
            style = MaterialTheme.typography.titleMedium
        )
        Stepper(
            value = count,
            minimum = minimum,
            maximum = 10,
            onChange = onChange
        )
    }
}

@Preview
@Composable
private fun HouseholdMemberCounterPreview() {
    SaltPepperTheme {
        HouseholdMemberCounter(
            label = "Adults",
            count = 1,
            minimum = 1,
            onChange = { }
        )
    }
}