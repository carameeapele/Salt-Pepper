package com.example.saltpepper.core.ui.component.stepper

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Remove
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.household_setup_counter_decrease
import saltpepper.core.ui.generated.resources.household_setup_counter_increase

@Composable
fun Stepper(
    value: Int,
    minimum: Int,
    maximum: Int,
    containerColor: Color = MaterialTheme.colorScheme.background,
    contentColor: Color = MaterialTheme.colorScheme.onBackground,
    onChange: (Boolean) -> Unit,
    valueLabel: String = value.toString()
) {
    val stepperShape = RoundedCornerShape(8.dp)

    Row(
        modifier = Modifier
            .widthIn(min = 133.dp)
            .height(32.dp)
            .background(color = containerColor, shape = stepperShape)
            .border(width = 1.dp, color = containerColor, shape = stepperShape),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .width(48.dp)
                .fillMaxHeight()
                .clickable(
                    enabled = value > minimum,
                    role = Role.Button,
                    onClick = { onChange(false) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Remove,
                contentDescription = stringResource(Res.string.household_setup_counter_decrease),
                modifier = Modifier.size(20.dp),
                tint = Color.Black.copy(alpha = if (value > minimum) 1f else 0.38f)
            )
        }

        Box(
            modifier = Modifier
                .width(1.5.dp)
                .fillMaxHeight()
                .background(containerColor)
        )

        Box(
            modifier = Modifier
                .widthIn(min = 34.dp)
                .fillMaxHeight()
                .padding(horizontal = 4.dp),
            contentAlignment = Alignment.Center
        ) {
            Text(
                text = valueLabel,
                style = MaterialTheme.typography.bodyMedium,
                color = Color.Black
            )
        }

        Box(
            modifier = Modifier
                .width(1.5.dp)
                .fillMaxHeight()
                .background(containerColor)
        )

        Box(
            modifier = Modifier
                .width(48.dp)
                .fillMaxHeight()
                .clickable(
                    enabled = value < maximum,
                    role = Role.Button,
                    onClick = { onChange(true) }
                ),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = Icons.Default.Add,
                contentDescription = stringResource(Res.string.household_setup_counter_increase),
                modifier = Modifier.size(20.dp),
                tint = Color.Black.copy(alpha = if (value < maximum) 1f else 0.38f)
            )
        }
    }

}

@Preview
@Composable
private fun StepperPreview() {
    SaltPepperTheme {
        Stepper(
            value = 2,
            minimum = 1,
            maximum = 5,
            onChange = {}
        )
    }
}