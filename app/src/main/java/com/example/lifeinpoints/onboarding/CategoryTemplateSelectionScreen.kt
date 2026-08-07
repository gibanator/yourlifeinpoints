package com.example.lifeinpoints.onboarding

import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Check
import androidx.compose.material.icons.filled.Close
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.lifeinpoints.R

private const val MAX_CUSTOM_CATEGORIES = 10

/**
 * Третий шаг онбординга: пользователь выбирает один из базовых шаблонов
 * категорий либо собирает свой собственный набор.
 */
@Composable
fun CategoryTemplateSelectionScreen(
    onTemplateConfirmed: (List<String>) -> Unit,
    isApplying: Boolean = false
) {
    val templates = CategoryTemplates.ALL

    // null — ничего не выбрано, CUSTOM_SELECTION — выбран режим "свой шаблон"
    var selectedId by remember { mutableStateOf<String?>(null) }

    var customCategories by remember { mutableStateOf(listOf<String>()) }
    var customInput by remember { mutableStateOf("") }

    val isCustomSelected = selectedId == CUSTOM_SELECTION

    // Локализованные имена категорий каждого шаблона
    val templateNames: Map<String, List<String>> = templates.associate { template ->
        template.id to template.categoryNameRes.map { stringResource(it) }
    }

    val addCustomCategory: () -> Unit = {
        val name = customInput.trim()
        val isDuplicate = customCategories.any { it.equals(name, ignoreCase = true) }
        if (name.isNotBlank() && !isDuplicate && customCategories.size < MAX_CUSTOM_CATEGORIES) {
            customCategories = customCategories + name
            customInput = ""
            // Начал собирать свой набор — значит выбран именно он
            selectedId = CUSTOM_SELECTION
        }
    }

    val confirmedCategories: List<String> = when (selectedId) {
        null -> emptyList()
        CUSTOM_SELECTION -> customCategories
        else -> templateNames[selectedId].orEmpty()
    }

    val canContinue = selectedId != null &&
            (!isCustomSelected || customCategories.isNotEmpty()) &&
            !isApplying

    Scaffold(
        containerColor = MaterialTheme.colorScheme.background
    ) { paddingValues ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(paddingValues)
                .padding(horizontal = 16.dp)
                .verticalScroll(rememberScrollState()),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Spacer(modifier = Modifier.height(24.dp))

            Text(
                text = stringResource(R.string.category_template_title),
                style = MaterialTheme.typography.headlineMedium,
                fontWeight = FontWeight.Bold,
                textAlign = TextAlign.Center
            )

            Text(
                text = stringResource(R.string.category_template_subtitle),
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Spacer(modifier = Modifier.height(8.dp))

            templates.forEach { template ->
                CategoryTemplateCard(
                    title = stringResource(template.titleRes),
                    description = stringResource(template.descriptionRes),
                    categoryNames = templateNames[template.id].orEmpty(),
                    isSelected = selectedId == template.id,
                    onClick = { selectedId = template.id }
                )
            }

            CategoryTemplateCard(
                title = stringResource(R.string.category_template_custom_title),
                description = stringResource(R.string.category_template_custom_subtitle),
                categoryNames = customCategories,
                isSelected = isCustomSelected,
                onClick = { selectedId = CUSTOM_SELECTION },
                onCategoryRemove = { name ->
                    customCategories = customCategories.filterNot { it == name }
                }
            ) {
                Spacer(modifier = Modifier.height(12.dp))

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedTextField(
                        value = customInput,
                        onValueChange = { customInput = it },
                        modifier = Modifier.weight(1f),
                        label = { Text(stringResource(R.string.category_name_field_title)) },
                        placeholder = { Text(stringResource(R.string.category_name_placeholder_text)) },
                        singleLine = true,
                        enabled = customCategories.size < MAX_CUSTOM_CATEGORIES,
                        keyboardOptions = KeyboardOptions(imeAction = ImeAction.Done),
                        keyboardActions = KeyboardActions(onDone = { addCustomCategory() })
                    )

                    FilledIconButton(
                        onClick = addCustomCategory,
                        enabled = customInput.isNotBlank() &&
                                customCategories.size < MAX_CUSTOM_CATEGORIES
                    ) {
                        Icon(
                            imageVector = Icons.Default.Add,
                            contentDescription = stringResource(R.string.category_template_add_own)
                        )
                    }
                }

                if (customCategories.size >= MAX_CUSTOM_CATEGORIES) {
                    Spacer(modifier = Modifier.height(4.dp))
                    Text(
                        text = stringResource(R.string.category_template_custom_limit),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Text(
                text = stringResource(R.string.category_template_hint),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )

            Button(
                onClick = { onTemplateConfirmed(confirmedCategories) },
                enabled = canContinue,
                modifier = Modifier.fillMaxWidth()
            ) {
                if (isApplying) {
                    CircularProgressIndicator(
                        modifier = Modifier.size(20.dp),
                        strokeWidth = 2.dp,
                        color = MaterialTheme.colorScheme.onPrimary
                    )
                } else {
                    Text(stringResource(R.string.continue_button))
                }
            }

            Spacer(modifier = Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
private fun CategoryTemplateCard(
    title: String,
    description: String,
    categoryNames: List<String>,
    isSelected: Boolean,
    onClick: () -> Unit,
    onCategoryRemove: ((String) -> Unit)? = null,
    content: @Composable ColumnScope.() -> Unit = {}
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onClick() },
        colors = CardDefaults.cardColors(
            containerColor = if (isSelected) {
                MaterialTheme.colorScheme.primaryContainer
            } else {
                MaterialTheme.colorScheme.surfaceVariant
            }
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = 0.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Column(modifier = Modifier.padding(16.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = description,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (isSelected) {
                    Icon(
                        imageVector = Icons.Default.Check,
                        contentDescription = stringResource(R.string.cd_selected),
                        tint = MaterialTheme.colorScheme.primary
                    )
                }
            }

            if (categoryNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(12.dp))
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    categoryNames.forEach { name ->
                        if (onCategoryRemove != null) {
                            InputChip(
                                selected = false,
                                onClick = { onCategoryRemove(name) },
                                label = { Text(name) },
                                trailingIcon = {
                                    Icon(
                                        imageVector = Icons.Default.Close,
                                        contentDescription = stringResource(
                                            R.string.category_template_remove_own
                                        ),
                                        modifier = Modifier.size(InputChipDefaults.AvatarSize)
                                    )
                                }
                            )
                        } else {
                            AssistChip(
                                onClick = onClick,
                                label = { Text(name) }
                            )
                        }
                    }
                }
            }

            content()
        }
    }
}

private const val CUSTOM_SELECTION = "custom"
