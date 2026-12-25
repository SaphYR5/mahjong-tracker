package com.example.mahjongtracker.ui.faancalculator

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.aspectRatio
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.selection.selectable
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.TextUnit
import androidx.compose.ui.unit.dp
import com.example.mahjongtracker.data.session.Wind
import com.example.mahjongtracker.scoring.Suit
import com.example.mahjongtracker.scoring.Tile

const val DISABLED_ALPHA = 0.38f
private const val TILE_RATIO = 0.75f

val Tile.label: String
    get() = when (suit) {
        Suit.DOTS -> "$number\n筒"
        Suit.BAMBOO -> "$number\n索"
        Suit.CHARACTERS -> "$number\n萬"
        Suit.WINDS -> Wind.entries[number - 1].symbol
        Suit.DRAGONS -> listOf("中", "發", "白")[number - 1]
        Suit.FLOWERS -> "$number\n" + listOf("梅", "蘭", "菊", "竹")[number - 1]
        Suit.SEASONS -> "$number\n" + listOf("春", "夏", "秋", "冬")[number - 1]
    }

// Shows tiles in a row, leaving space for any columns that are not used
@Composable
fun TileRow(
    tiles: List<Tile?>,
    columns: Int,
    fontSize: TextUnit,
    modifier: Modifier = Modifier,
    selectedIndex: Int? = null,
    isDimmed: (Tile?) -> Boolean = { false },
    onTileClick: ((index: Int) -> Unit)? = null
) {
    Row(
        horizontalArrangement = Arrangement.spacedBy(2.dp),
        modifier = modifier.fillMaxWidth()
    ) {
        tiles.forEachIndexed { index, tile ->
            TileBox(
                tile = tile,
                fontSize = fontSize,
                selected = index == selectedIndex,
                dimmed = isDimmed(tile),
                onClick = onTileClick?.let { { it(index) } },
                modifier = Modifier.weight(1f)
            )
        }
        repeat(columns - tiles.size) {
            Spacer(
                modifier = Modifier
                    .weight(1f)
                    .aspectRatio(TILE_RATIO)
            )
        }
    }
}

@Composable
fun TileBox(
    tile: Tile?,
    fontSize: TextUnit,
    selected: Boolean,
    dimmed: Boolean,
    onClick: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    val colors = MaterialTheme.colorScheme
    val shape = RoundedCornerShape(4.dp)
    val clickModifier = if (onClick != null) {
        Modifier.selectable(selected = selected, onClick = onClick)
    } else {
        Modifier
    }

    Box(
        contentAlignment = Alignment.Center,
        modifier = modifier
            .aspectRatio(TILE_RATIO)
            .alpha(if (dimmed) DISABLED_ALPHA else 1f)
            .background(if (selected) colors.primaryContainer else colors.surface, shape)
            .border(if (selected) 2.dp else 1.dp, if (selected) colors.primary else colors.outline, shape)
            .then(clickModifier)
    ) {
        if (tile != null) {
            Text(
                text = tile.label,
                color = if (selected) colors.onPrimaryContainer else colors.onSurface,
                fontSize = fontSize,
                lineHeight = fontSize * 1.1f,
                textAlign = TextAlign.Center
            )
        }
    }
}
