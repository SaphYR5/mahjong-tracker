package com.example.mahjongtracker.ui.faancalculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.selection.toggleable
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.Card
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.semantics.Role
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahjongtracker.scoring.FaanResult
import com.example.mahjongtracker.scoring.FaanRule
import com.example.mahjongtracker.scoring.KongWin
import com.example.mahjongtracker.scoring.ScoreCalculator
import com.example.mahjongtracker.ui.AppViewModelProvider
import com.example.mahjongtracker.ui.recordwin.RecordValueRow
import com.example.mahjongtracker.ui.recordwin.SelectValueDropdown
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme

const val TILE_PANEL_TAG = "tilePanel"

@Composable
fun FaanCalculatorScreen(
    modifier: Modifier = Modifier,
    viewModel: FaanCalculatorViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val players by viewModel.players.collectAsStateWithLifecycle()
    val session by viewModel.session.collectAsStateWithLifecycle()
    val form = viewModel.form
    val result = remember(form, session) {
        session?.let { form.result(it.dealerSeat, it.prevailingWind) }
    }

    FaanCalculatorLayout(
        form = form,
        playerNames = players.map { it.name },
        result = result,
        onFormChange = viewModel::updateForm,
        modifier = modifier
    )
}

@Composable
fun FaanCalculatorLayout(
    form: FaanForm,
    playerNames: List<String>,
    result: FaanResult?,
    onFormChange: (FaanForm) -> Unit,
    modifier: Modifier = Modifier
) {
    var showTilePicker by rememberSaveable { mutableStateOf(false) }

    if (showTilePicker) {
        TilePickerDialog(
            input = form.tileInput,
            onInputChange = { onFormChange(form.copy(tileInput = it)) },
            onDismiss = { showTilePicker = false }
        )
    }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text(
            text = "Faan Calculator",
            style = MaterialTheme.typography.headlineMedium
        )
        Card(
            onClick = { showTilePicker = true },
            modifier = Modifier
                .fillMaxWidth()
                .testTag(TILE_PANEL_TAG)
        ) {
            PickedTiles(
                input = form.tileInput,
                modifier = Modifier.padding(8.dp)
            )
        }
        WinnerRow(
            winner = form.winner,
            playerNames = playerNames,
            onSelect = { onFormChange(form.copy(winner = it)) }
        )
        CheckboxRow(
            label = "Self-draw",
            checked = form.selfDraw,
            onCheckedChange = { onFormChange(form.copy(selfDraw = it)) }
        )
        CheckboxRow(
            label = "Concealed",
            checked = form.concealed && form.canBeConcealed,
            enabled = form.canBeConcealed,
            onCheckedChange = { onFormChange(form.copy(concealed = it)) }
        )
        CheckboxRow(
            label = "Final tile win",
            checked = form.finalTile,
            onCheckedChange = { onFormChange(form.copy(finalTile = it)) }
        )
        KongWinRow(
            kongWin = form.currentKongWin,
            possibleKongWins = form.possibleKongWins,
            onSelect = { onFormChange(form.copy(kongWin = it)) }
        )
        HorizontalDivider()
        FaanResultList(
            result = result,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = when {
                result != null -> "Total: ${result.total} faan"
                form.winner == null || null in form.tileInput.hand.take(HAND_SIZE) -> ""
                else -> "Invalid hand"
            },
            style = MaterialTheme.typography.titleLarge
        )
    }
}

@Composable
fun WinnerRow(
    winner: Int?,
    playerNames: List<String>,
    onSelect: (seat: Int) -> Unit
) {
    NarrowDropdownRow(
        label = "Winner",
        options = (0 until ScoreCalculator.PLAYER_COUNT).toList(),
        selected = winner,
        optionLabel = { seat -> playerNames.getOrElse(seat) { "Player ${seat + 1}" } },
        onSelect = onSelect
    )
}

@Composable
fun KongWinRow(
    kongWin: KongWin?,
    possibleKongWins: List<KongWin>,
    onSelect: (KongWin?) -> Unit
) {
    val options = listOf(null) + possibleKongWins

    NarrowDropdownRow(
        label = "Kong win",
        options = options.indices.toList(),
        selected = options.indexOf(kongWin),
        optionLabel = { index -> options[index]?.let { FaanRule.valueOf(it.name).label } ?: "None" },
        onSelect = { onSelect(options[it]) }
    )
}

@Composable
fun <T> NarrowDropdownRow(
    label: String,
    options: List<T>,
    selected: T?,
    optionLabel: (T) -> String,
    onSelect: (T) -> Unit
) {
    RecordValueRow(label) {
        Box(
            contentAlignment = Alignment.CenterEnd,
            modifier = Modifier.fillMaxWidth()
        ) {
            SelectValueDropdown(
                options = options,
                selected = selected,
                optionLabel = optionLabel,
                onSelect = onSelect,
                modifier = Modifier.fillMaxWidth(0.7f)
            )
        }
    }
}

@Composable
fun CheckboxRow(
    label: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit,
    modifier: Modifier = Modifier,
    enabled: Boolean = true
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        modifier = modifier
            .fillMaxWidth()
            .height(48.dp)
            .toggleable(
                value = checked,
                enabled = enabled,
                role = Role.Checkbox,
                onValueChange = onCheckedChange
            )
            .alpha(if (enabled) 1f else DISABLED_ALPHA)
    ) {
        Text(
            text = label,
            modifier = Modifier.weight(1f)
        )
        Checkbox(
            checked = checked,
            onCheckedChange = null
        )
    }
}

@Composable
fun FaanResultList(
    result: FaanResult?,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .verticalScroll(rememberScrollState())
    ) {
        result?.rules?.forEach { rule ->
            Row {
                Text(
                    text = rule.label,
                    modifier = Modifier.weight(1f)
                )
                Text(rule.faan.toString())
            }
        }
    }
}

@Preview(showBackground = true)
@Composable
fun FaanCalculatorScreenPreview() {
    MahjongTrackerTheme {
        FaanCalculatorLayout(
            form = FaanForm(winner = 0, selfDraw = true),
            playerNames = listOf("Player 1", "Player 2", "Player 3", "Player 4"),
            result = FaanResult(listOf(FaanRule.HALF_FLUSH, FaanRule.RED_DRAGON, FaanRule.SELF_DRAW)),
            onFormChange = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}
