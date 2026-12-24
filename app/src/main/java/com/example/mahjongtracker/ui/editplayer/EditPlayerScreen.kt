package com.example.mahjongtracker.ui.editplayer

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Button
import androidx.compose.material3.Text
import androidx.compose.material3.TextField
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.mahjongtracker.ui.AppViewModelProvider
import com.example.mahjongtracker.ui.theme.MahjongTrackerTheme
import kotlinx.coroutines.launch

@Composable
fun EditPlayerScreen(
    onSaved: () -> Unit,
    modifier: Modifier = Modifier,
    viewModel: EditPlayerViewModel = viewModel(factory = AppViewModelProvider.Factory)
) {
    val coroutineScope = rememberCoroutineScope()
    var saving by remember { mutableStateOf(false) } // stops a double tap saving twice

    EditPlayerLayout(
        name = viewModel.name,
        onNameChanged = viewModel::updateName,
        onChangeClick = {
            if (!saving) {
                saving = true
                coroutineScope.launch {
                    viewModel.save()
                    onSaved()
                }
            }
        },
        modifier = modifier
    )
}

@Composable
fun EditPlayerLayout(
    name: String,
    onNameChanged: (String) -> Unit,
    onChangeClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        verticalArrangement = Arrangement.SpaceEvenly,
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier
    ) {
        Text("Edit Player Details")
        EditNameField(
            name = name,
            onNameChanged = onNameChanged
        )
        ChangeButton(
            enabled = isValidName(name),
            onClick = onChangeClick,
            modifier = Modifier.fillMaxWidth()
        )
    }
}

@Composable
fun EditNameField(
    name: String,
    onNameChanged: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    TextField(
        value = name,
        onValueChange = onNameChanged,
        label = { Text("Name (max $MAX_NAME_LENGTH characters)") },
        singleLine = true,
        modifier = modifier
    )
}

@Composable
fun ChangeButton(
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

@Preview(showBackground = true)
@Composable
fun EditPlayerScreenPreview() {
    MahjongTrackerTheme {
        EditPlayerLayout(
            name = "Player 1",
            onNameChanged = {},
            onChangeClick = {},
            modifier = Modifier
                .fillMaxSize()
                .padding(8.dp)
        )
    }
}
