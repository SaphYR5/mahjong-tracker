package com.example.mahjongtracker.ui.recordwin

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.material3.Button
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuAnchorType
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahjongtracker.scoring.ScoreCalculator
import com.example.mahjongtracker.scoring.WinType
import com.example.mahjongtracker.ui.AppViewModelProvider
import com.example.mahjongtracker.ui.common.formatPreview
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme
import kotlinx.coroutines.launch

@Composable
fun RecordWinScreen(
    onSaved: () -> Unit,
    onCalculateFaanClick: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: RecordWinViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val players by viewModel.players.collectAsStateWithLifecycle()
    val coroutineScope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) }

    RecordWinLayout(
        form = viewModel.form,
        playerNames = players.map { it.name },
        onFormChange = viewModel::updateForm,
        onConfirmClick = {
            if (!saving) {
                saving = true
                coroutineScope.launch {
                    viewModel.save()
                    onSaved()
                }
            }
        },
        onCalculateFaanClick = onCalculateFaanClick,
        modifier = modifier
    )
}

val OPTION_SPACING: Dp = 24.dp
val OPTION_ROW_HEIGHT: Dp = 56.dp
val PREVIEW_HEIGHT: Dp = 48.dp
val OPTIONS_AREA_HEIGHT: Dp = OPTION_ROW_HEIGHT * 3 + OPTION_SPACING * 2

@Composable
fun RecordWinLayout(
    form: RecordWinForm,
    playerNames: List<String>,
    onFormChange: (RecordWinForm) -> Unit,
    onConfirmClick: () -> Unit,
    onCalculateFaanClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val seats = (0 until ScoreCalculator.PLAYER_COUNT).toList()
    val seatName = { seat: Int -> playerNames.getOrElse(seat) { "Player ${seat + 1}" } }

    Column(
        verticalArrangement = Arrangement.spacedBy(OPTION_SPACING, Alignment.CenterVertically),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.windowInsetsPadding(WindowInsets.safeDrawing)
    ) {
        Text(
            text = "Record Win",
            style = MaterialTheme.typography.headlineMedium
        )
        RecordValueRow("Type") {
            SelectValueDropdown(
                options = WinType.entries,
                selected = form.type,
                optionLabel = { it.label },
                onSelect = { onFormChange(form.copy(type = it)) }
            )
        }

        Column(
            verticalArrangement = Arrangement.spacedBy(OPTION_SPACING),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = OPTIONS_AREA_HEIGHT)
        ) {
            if (form.type.needsWinner) {
                RecordValueRow("Winner") {
                    SelectValueDropdown(
                        options = seats,
                        selected = form.winner,
                        optionLabel = seatName,
                        onSelect = { onFormChange(form.copy(winner = it)) }
                    )
                }
            }
            if (form.type.needsLoser) {
                RecordValueRow("Loser") {
                    SelectValueDropdown(
                        options = seats,
                        selected = form.loser,
                        optionLabel = seatName,
                        onSelect = { onFormChange(form.copy(loser = it)) }
                    )
                }
            }
            if (form.type.needsFaan) {
                RecordValueRow("Faan") {
                    SelectValueDropdown(
                        options = ScoreCalculator.faanOptions.toList(),
                        selected = form.faan,
                        optionLabel = { if (it == ScoreCalculator.MAX_FAAN) "$it (Max)" else "$it" },
                        onSelect = { onFormChange(form.copy(faan = it)) }
                    )
                }
            }
        }

        Box(
            contentAlignment = Alignment.Center,
            modifier = Modifier.height(PREVIEW_HEIGHT)
        ) {
            Text(form.preview()?.let { formatPreview(it, playerNames) } ?: "")
        }
        ConfirmButton(
            enabled = form.isValid(),
            onClick = onConfirmClick,
            modifier = Modifier.fillMaxWidth()
        )
        TextButton(onClick = onCalculateFaanClick) {
            Text("Calculate faan")
        }
    }
}

@Composable
fun ConfirmButton(
    enabled: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Button(
        onClick = onClick,
        enabled = enabled,
        modifier = modifier
    ) {
        Text("Confirm")
    }
}

@Composable
fun RecordValueRow(
    valueName: String,
    modifier: Modifier = Modifier,
    dropdown: @Composable () -> Unit
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = OPTION_ROW_HEIGHT)
            .testTag(valueName)
    ) {
        Text(
            text = valueName,
            modifier = Modifier.width(72.dp)
        )
        dropdown()
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun <T> SelectValueDropdown(
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit,
    modifier: Modifier = Modifier
) {
    var expanded by remember { mutableStateOf(false) }

    ExposedDropdownMenuBox(
        expanded = expanded,
        onExpandedChange = { expanded = it },
        modifier = modifier
    ) {
        TextField(
            value = selected?.let(optionLabel) ?: "Select",
            onValueChange = {},
            readOnly = true,
            singleLine = true,
            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded) },
            modifier = Modifier
                .fillMaxWidth()
                .menuAnchor(ExposedDropdownMenuAnchorType.PrimaryNotEditable)
        )
        ExposedDropdownMenu(
            expanded = expanded,
            onDismissRequest = { expanded = false }
        ) {
            options.forEach { option ->
                DropdownMenuItem(
                    text = { Text(optionLabel(option)) },
                    onClick = {
                        onSelect(option)
                        expanded = false
                    },
                    contentPadding = ExposedDropdownMenuDefaults.ItemContentPadding
                )
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun RecordWinScreenPreview() {
    MahjongTrackerTheme {
        RecordWinLayout(
            form = RecordWinForm(type = WinType.THROW, winner = 0, loser = 1, faan = 5),
            playerNames = listOf("Player 1", "Player 2", "Player 3", "Player 4"),
            onFormChange = {},
            onConfirmClick = {},
            onCalculateFaanClick = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}
