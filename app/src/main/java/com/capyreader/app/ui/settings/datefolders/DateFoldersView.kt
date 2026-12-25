package com.capyreader.app.ui.settings.datefolders

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.ListItem
import androidx.compose.material3.ListItemDefaults
import androidx.compose.material3.MaterialTheme.typography
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import com.capyreader.app.R
import com.capyreader.app.ui.theme.CapyTheme
import com.jocmp.capy.DateRange
import com.jocmp.capy.DateRangeUnit
import com.jocmp.capy.DateSearchFolder

@Composable
fun DateFoldersView(
    showToday: Boolean,
    folders: List<DateSearchFolder>,
    onToggleToday: (Boolean) -> Unit,
    onToggleFolder: (id: String, enabled: Boolean) -> Unit,
    onAddFolder: (name: String, range: DateRange) -> Unit,
    onRemoveFolder: (id: String) -> Unit,
) {
    val containerColor = CardDefaults.cardColors().containerColor

    var nameText by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("7") }
    var selectedUnit by remember { mutableStateOf(DateRangeUnit.DAYS) }
    var unitMenuExpanded by remember { mutableStateOf(false) }

    val parsedAmount = amountText.toIntOrNull()
    val canAdd = parsedAmount != null && parsedAmount > 0
    val defaultFolderName = parsedAmount?.takeIf { it > 0 }?.let { formatLastRange(it, selectedUnit) }.orEmpty()

    val addFolder = {
        val amount = amountText.toIntOrNull()
        if (amount != null && amount > 0) {
            val finalName = nameText.trim().ifEmpty { defaultFolderName }
            onAddFolder(finalName, DateRange.Last(amount, selectedUnit))
            nameText = ""
            amountText = ""
        }
    }

    Column(
        Modifier
            .background(containerColor)
            .heightIn(max = 520.dp)
            .imePadding()
    ) {
        Text(
            stringResource(R.string.date_folders_title),
            style = typography.headlineSmall,
            modifier = Modifier
                .padding(top = 24.dp, bottom = 8.dp)
                .padding(horizontal = 16.dp)
        )
        Column(
            Modifier
                .verticalScroll(rememberScrollState())
                .heightIn(min = 200.dp)
                .weight(0.1f)
        ) {
            ListItem(
                colors = ListItemDefaults.colors(containerColor = containerColor),
                headlineContent = { Text(stringResource(R.string.filter_today)) },
                supportingContent = { Text(stringResource(R.string.date_folders_today_subtitle)) },
                trailingContent = {
                    Switch(
                        checked = showToday,
                        onCheckedChange = onToggleToday,
                    )
                }
            )
            folders.forEach { folder ->
                ListItem(
                    colors = ListItemDefaults.colors(containerColor = containerColor),
                    headlineContent = { Text(folder.name) },
                    supportingContent = { Text(dateRangeSubtitle(folder.range)) },
                    trailingContent = {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                        ) {
                            Switch(
                                checked = folder.enabled,
                                onCheckedChange = { enabled ->
                                    onToggleFolder(folder.id, enabled)
                                }
                            )
                            IconButton(
                                onClick = { onRemoveFolder(folder.id) }
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = stringResource(R.string.date_folders_remove)
                                )
                            }
                        }
                    }
                )
            }
        }
        HorizontalDivider()
        Column(
            verticalArrangement = Arrangement.spacedBy(8.dp),
            modifier = Modifier.padding(top = 12.dp, bottom = 16.dp, start = 16.dp, end = 8.dp)
        ) {
            OutlinedTextField(
                value = nameText,
                singleLine = true,
                onValueChange = { nameText = it },
                placeholder = { Text(stringResource(R.string.date_folders_name_placeholder)) },
                keyboardOptions = KeyboardOptions(
                    autoCorrectEnabled = false,
                    imeAction = ImeAction.Next,
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp)
            )
            Row(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically,
                modifier = Modifier.fillMaxWidth()
            ) {
                OutlinedTextField(
                    value = amountText,
                    singleLine = true,
                    onValueChange = { value ->
                        if (value.all { it.isDigit() }) {
                            amountText = value
                        }
                    },
                    placeholder = { Text(stringResource(R.string.date_folders_amount_placeholder)) },
                    keyboardOptions = KeyboardOptions(
                        keyboardType = KeyboardType.Number,
                        imeAction = ImeAction.Done,
                    ),
                    modifier = Modifier.weight(1f)
                )
                Box {
                    OutlinedButton(onClick = { unitMenuExpanded = true }) {
                        Text(unitLabel(selectedUnit))
                    }
                    DropdownMenu(
                        expanded = unitMenuExpanded,
                        onDismissRequest = { unitMenuExpanded = false }
                    ) {
                        DateRangeUnit.entries.forEach { unit ->
                            DropdownMenuItem(
                                text = { Text(unitLabel(unit)) },
                                onClick = {
                                    selectedUnit = unit
                                    unitMenuExpanded = false
                                }
                            )
                        }
                    }
                }
                IconButton(
                    enabled = canAdd,
                    onClick = addFolder,
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = stringResource(R.string.date_folders_add)
                    )
                }
            }
        }
    }
}

@Composable
private fun dateRangeSubtitle(range: DateRange): String {
    return when (range) {
        is DateRange.Last -> formatLastRange(range.amount, range.unit)
        DateRange.PreviousMonth -> stringResource(R.string.date_folders_previous_month_subtitle)
    }
}

@Composable
private fun formatLastRange(amount: Int, unit: DateRangeUnit): String {
    val unitName = when (unit) {
        DateRangeUnit.HOURS -> if (amount == 1) stringResource(R.string.date_unit_hour) else stringResource(R.string.date_unit_hours)
        DateRangeUnit.DAYS -> if (amount == 1) stringResource(R.string.date_unit_day) else stringResource(R.string.date_unit_days)
        DateRangeUnit.WEEKS -> if (amount == 1) stringResource(R.string.date_unit_week) else stringResource(R.string.date_unit_weeks)
        DateRangeUnit.MONTHS -> if (amount == 1) stringResource(R.string.date_unit_month) else stringResource(R.string.date_unit_months)
    }
    return stringResource(R.string.date_folders_last_range_format, amount, unitName.lowercase())
}

@Composable
private fun unitLabel(unit: DateRangeUnit): String {
    return when (unit) {
        DateRangeUnit.HOURS -> stringResource(R.string.date_unit_hours)
        DateRangeUnit.DAYS -> stringResource(R.string.date_unit_days)
        DateRangeUnit.WEEKS -> stringResource(R.string.date_unit_weeks)
        DateRangeUnit.MONTHS -> stringResource(R.string.date_unit_months)
    }
}

@Preview
@Composable
fun DateFoldersViewPreview() {
    CapyTheme {
        DateFoldersView(
            showToday = true,
            folders = DateSearchFolder.defaults,
            onToggleToday = {},
            onToggleFolder = { _, _ -> },
            onAddFolder = { _, _ -> },
            onRemoveFolder = {},
        )
    }
}
