package com.example.mahjongtracker.ui.faancalculator

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.mahjongtracker.scoring.Suit
import com.example.mahjongtracker.scoring.Tile
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme

const val TILE_KEYBOARD_TAG = "tileKeyboard"

private const val KEYBOARD_COLUMNS = 9

private val keyboardRows = listOf(
    listOf(Suit.DOTS),
    listOf(Suit.BAMBOO),
    listOf(Suit.CHARACTERS),
    listOf(Suit.WINDS, Suit.DRAGONS),
    listOf(Suit.FLOWERS, Suit.SEASONS)
).map { suits ->
    suits.flatMap { suit -> (1..suit.size).map { Tile(suit, it) } }
}

@Composable
fun TilePickerDialog(
    input: TileInput,
    onInputChange: (TileInput) -> Unit,
    onDismiss: () -> Unit
) {
    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            shape = MaterialTheme.shapes.large,
            modifier = Modifier
                .fillMaxWidth()
                .padding(8.dp)
        ) {
            TilePicker(
                input = input,
                onInputChange = onInputChange,
                onDoneClick = onDismiss,
                modifier = Modifier.padding(12.dp)
            )
        }
    }
}

@Composable
fun TilePicker(
    input: TileInput,
    onInputChange: (TileInput) -> Unit,
    onDoneClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.spacedBy(8.dp),
        modifier = modifier
    ) {
        PickedTiles(
            input = input,
            onTileSelect = { onInputChange(input.copy(selected = it)) }
        )
        HorizontalDivider()
        Column(
            verticalArrangement = Arrangement.spacedBy(4.dp),
            modifier = Modifier.testTag(TILE_KEYBOARD_TAG)
        ) {
            keyboardRows.forEach { row ->
                TileRow(
                    tiles = row,
                    columns = KEYBOARD_COLUMNS,
                    fontSize = 14.sp,
                    isDimmed = { it != null && input.isUsedUp(it) },
                    onTileClick = { onInputChange(input.press(row[it])) }
                )
            }
        }
        Row {
            TextButton(onClick = { onInputChange(input.delete()) }) {
                Text("Delete")
            }
            Spacer(modifier = Modifier.weight(1f))
            TextButton(onClick = onDoneClick) {
                Text("Done")
            }
        }
    }
}

// The hand in one row and the flowers in the next, clickable only if onTileSelect is set
@Composable
fun PickedTiles(
    input: TileInput,
    modifier: Modifier = Modifier,
    onTileSelect: ((SelectedTile) -> Unit)? = null
) {
    val selected = input.selected.takeIf { onTileSelect != null }

    Column(
        verticalArrangement = Arrangement.spacedBy(4.dp),
        modifier = modifier
    ) {
        TileRow(
            tiles = input.hand,
            columns = input.hand.size,
            fontSize = 10.sp,
            selectedIndex = selected?.takeIf { !it.isFlower }?.index,
            onTileClick = onTileSelect?.let { select ->
                { index: Int -> select(SelectedTile(isFlower = false, index = index)) }
            }
        )
        TileRow(
            tiles = input.flowers,
            columns = input.hand.size,
            fontSize = 10.sp,
            selectedIndex = selected?.takeIf { it.isFlower }?.index,
            onTileClick = onTileSelect?.let { select ->
                { index: Int -> select(SelectedTile(isFlower = true, index = index)) }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun TilePickerPreview() {
    MahjongTrackerTheme {
        TilePicker(
            input = TileInput().press(Tile(Suit.DOTS, 1)).press(Tile(Suit.WINDS, 1)).press(Tile(Suit.FLOWERS, 1)),
            onInputChange = {},
            onDoneClick = {},
            modifier = Modifier.padding(12.dp)
        )
    }
}
