package com.example.saltpepper.profile.screen

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ColumnScope
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3ExpressiveApi
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.semantics.heading
import androidx.compose.ui.semantics.semantics
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.example.saltpepper.core.common.model.MealSlot
import com.example.saltpepper.core.ui.component.button.PrimaryButton
import com.example.saltpepper.core.ui.theme.SaltPepperTheme
import com.example.saltpepper.profile.components.HouseholdMemberCounter
import com.example.saltpepper.profile.components.MealSchedule
import com.example.saltpepper.profile.components.MultipleSelectionGroup
import com.example.saltpepper.profile.components.SetupOptionChips
import com.example.saltpepper.profile.model.WeekdayCookingTime
import com.example.saltpepper.profile.model.WeeklyBudget
import com.example.saltpepper.profile.viewmodel.HouseholdSetupAfterRegistrationUiState
import com.example.saltpepper.profile.viewmodel.HouseholdSetupAfterRegistrationViewModel
import com.example.saltpepper.profile.viewmodel.SetupGroup
import com.example.saltpepper.profile.viewmodel.SetupOption
import org.jetbrains.compose.resources.stringResource
import saltpepper.core.ui.generated.resources.Res
import saltpepper.core.ui.generated.resources.household_budget
import saltpepper.core.ui.generated.resources.household_budget_amount
import saltpepper.core.ui.generated.resources.household_budget_error
import saltpepper.core.ui.generated.resources.household_budget_weekly
import saltpepper.core.ui.generated.resources.household_cooking_time
import saltpepper.core.ui.generated.resources.household_diet_goals
import saltpepper.core.ui.generated.resources.household_done
import saltpepper.core.ui.generated.resources.household_equipment
import saltpepper.core.ui.generated.resources.household_euros
import saltpepper.core.ui.generated.resources.household_goals
import saltpepper.core.ui.generated.resources.household_members
import saltpepper.core.ui.generated.resources.household_minutes
import saltpepper.core.ui.generated.resources.household_no_budget
import saltpepper.core.ui.generated.resources.household_no_limit
import saltpepper.core.ui.generated.resources.household_other_amount
import saltpepper.core.ui.generated.resources.household_schedule
import saltpepper.core.ui.generated.resources.household_schedule_description
import saltpepper.core.ui.generated.resources.household_setup_counter_adults
import saltpepper.core.ui.generated.resources.household_setup_counter_children
import saltpepper.core.ui.generated.resources.setup_allergies
import saltpepper.core.ui.generated.resources.setup_diets
import saltpepper.core.ui.generated.resources.setup_health
import saltpepper.core.ui.generated.resources.setup_session_notice

@Composable
fun HouseholdEditScreen(
    viewModel: HouseholdSetupAfterRegistrationViewModel,
    onExit: () -> Unit
) {
    val state by viewModel.uiState.collectAsState()
    HouseholdEditContent(
        state = state,
        onExit = onExit,
        onAdultsChange = viewModel::changeAdults,
        onChildrenChange = viewModel::changeChildren,
        onToggle = viewModel::toggle,
        onToggleMeal = viewModel::toggleMealSlot,
        onCookingTimeChange = viewModel::selectCookingTime,
        onBudgetChange = viewModel::selectBudget,
        onCustomBudgetChange = viewModel::changeCustomBudget
    )
}

@OptIn(ExperimentalMaterial3ExpressiveApi::class)
@Composable
private fun HouseholdEditContent(
    state: HouseholdSetupAfterRegistrationUiState,
    onExit: () -> Unit = {},
    onAdultsChange: (Boolean) -> Unit = {},
    onChildrenChange: (Boolean) -> Unit = {},
    onToggle: (SetupOption) -> Unit = {},
    onToggleMeal: (MealSlot) -> Unit = {},
    onCookingTimeChange: (WeekdayCookingTime) -> Unit = {},
    onBudgetChange: (WeeklyBudget) -> Unit = {},
    onCustomBudgetChange: (String) -> Unit = {}
) {
    Column(
        modifier = Modifier.fillMaxSize(),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        Column(
            modifier = Modifier.weight(1f).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(20.dp)
        ) {
            Text(
                text = stringResource(Res.string.setup_session_notice),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            HouseholdSection(
                title = stringResource(Res.string.household_members)
            ) {
                HouseholdMemberCounter(
                    label = stringResource(Res.string.household_setup_counter_adults),
                    count = state.adults,
                    minimum = 1,
                    onChange = onAdultsChange
                )
                HouseholdMemberCounter(
                    label = stringResource(Res.string.household_setup_counter_children),
                    count = state.children,
                    minimum = 0,
                    onChange = onChildrenChange
                )
            }
            HouseholdSection(
                title = stringResource(Res.string.household_schedule)
            ) {
                Text(
                    text = stringResource(Res.string.household_schedule_description),
                    style = MaterialTheme.typography.bodyMedium
                )
                MealSchedule(
                    selected = state.mealSlots,
                    onToggle = onToggleMeal
                )
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = stringResource(Res.string.household_cooking_time),
                    style = MaterialTheme.typography.titleMediumEmphasized
                )
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    WeekdayCookingTime.entries.forEach { time ->
                        FilterChip(
                            selected = state.weekdayCookingTime == time,
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = MaterialTheme.colorScheme.primaryContainer,
                                selectedLabelColor = MaterialTheme.colorScheme.onPrimaryContainer
                            ),
                            onClick = { onCookingTimeChange(time) },
                            label = {
                                Text(
                                    time.minutes?.let { stringResource(Res.string.household_minutes, it) }
                                        ?: stringResource(Res.string.household_no_limit)
                                )
                            }
                        )
                    }
                }
            }
            HouseholdSection(
                title = stringResource(Res.string.setup_diets)
            ) {
                SetupOptionChips(
                    options = listOf(
                        SetupOption.VEGETARIAN, SetupOption.VEGAN, SetupOption.PESCATARIAN,
                        SetupOption.NO_PORK, SetupOption.NO_ALCOHOL
                    ),
                    selections = state.selections,
                    onToggle = onToggle
                )
            }
            HouseholdSection(
                title = stringResource(Res.string.household_diet_goals)
            ) {
                MultipleSelectionGroup(
                    title = stringResource(Res.string.setup_allergies),
                    group = SetupGroup.ALLERGY,
                    state = state,
                    onToggle = onToggle
                )
                MultipleSelectionGroup(
                    title = stringResource(Res.string.setup_health),
                    group = SetupGroup.HEALTH,
                    state = state,
                    onToggle = onToggle
                )
                MultipleSelectionGroup(
                    title = stringResource(Res.string.household_goals),
                    group = SetupGroup.GOAL,
                    state = state,
                    onToggle = onToggle
                )
            }
            HouseholdSection(stringResource(Res.string.household_equipment)) {
                SetupOptionChips(
                    options = SetupOption.entries.filter { it.group == SetupGroup.EQUIPMENT },
                    selections = state.selections,
                    onToggle = onToggle
                )
            }
            HouseholdSection(stringResource(Res.string.household_budget)) {
                Text(stringResource(Res.string.household_budget_weekly))
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    WeeklyBudget.entries.forEach { budget ->
                        FilterChip(
                            selected = state.weeklyBudget == budget,
                            onClick = { onBudgetChange(budget) },
                            label = {
                                Text(
                                    when (budget) {
                                        WeeklyBudget.NO_BUDGET -> stringResource(Res.string.household_no_budget)
                                        WeeklyBudget.OTHER -> stringResource(Res.string.household_other_amount)
                                        else -> stringResource(
                                            Res.string.household_euros,
                                            requireNotNull(budget.euros)
                                        )
                                    }
                                )
                            }
                        )
                    }
                }
                if (state.weeklyBudget == WeeklyBudget.OTHER) {
                    OutlinedTextField(
                        value = state.customBudgetAmount,
                        onValueChange = onCustomBudgetChange,
                        label = { Text(stringResource(Res.string.household_budget_amount)) },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        singleLine = true,
                        isError = !state.isBudgetValid,
                        supportingText = {
                            if (!state.isBudgetValid) {
                                Text(stringResource(Res.string.household_budget_error))
                            }
                        },
                        modifier = Modifier.fillMaxWidth()
                    )
                }
            }
        }
        PrimaryButton(
            text = stringResource(Res.string.household_done),
            onClick = onExit,
            enabled = state.isBudgetValid,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
private fun HouseholdSection(title: String, content: @Composable ColumnScope.() -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surfaceVariant,
            contentColor = MaterialTheme.colorScheme.onSurface
        )
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                modifier = Modifier.semantics { heading() }
            )
            content()
        }
    }
}

@Preview
@Composable
private fun HouseholdEditPreview() {
    SaltPepperTheme {
        HouseholdEditContent(HouseholdSetupAfterRegistrationUiState(adults = 2, children = 1))
    }
}
