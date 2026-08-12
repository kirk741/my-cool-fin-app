package com.example.mycoolfinapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.windowInsetsTopHeight
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import com.example.mycoolfinapp.ui.theme.BackgroundDark
import com.example.mycoolfinapp.ui.theme.InvalidRed
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXs
import com.example.mycoolfinapp.ui.theme.TextWhite

@Composable
fun FormScaffold(
    title: String,
    onCancel: () -> Unit,
    onSave: () -> Unit,
    modifier: Modifier = Modifier,
    showCancel: Boolean = true,
    onDelete: (() -> Unit)? = null,
    scrollContent: Boolean = true,
    content: @Composable () -> Unit,
) {
    Column(
        modifier = modifier
            .fillMaxSize()
            .background(BackgroundDark)
            .padding(horizontal = SpaceM),
    ) {
        Column(
            modifier = Modifier
                .weight(1f)
                .fillMaxWidth()
                .then(
                    if (scrollContent) Modifier.verticalScroll(rememberScrollState())
                    else Modifier
                ),
        ) {
            Spacer(Modifier.windowInsetsTopHeight(WindowInsets.statusBars))
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                if (title.isNotEmpty()) {
                    Text(
                        text = title,
                        style = MaterialTheme.typography.bodyLarge,
                        color = TextWhite,
                        modifier = Modifier.weight(1f),
                    )
                } else {
                    Spacer(Modifier.weight(1f))
                }
                if (onDelete != null) {
                    TextButton(
                        onClick = onDelete,
                        contentPadding = PaddingValues(0.dp),
                    ) {
                        Text(
                            text = "DELETE",
                            style = MaterialTheme.typography.bodyLarge,
                            color = InvalidRed,
                        )
                    }
                }
            }
            Spacer(Modifier.height(SpaceM))
            content()
        }
        Spacer(Modifier.height(SpaceM))
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .imePadding()
                .padding(bottom = SpaceM),
            horizontalArrangement = Arrangement.spacedBy(SpaceXs),
        ) {
            if (showCancel) {
                CancelButton(onClick = onCancel, modifier = Modifier.weight(1f))
            }
            AppButton(text = "SAVE", onClick = onSave, modifier = Modifier.weight(1f))
        }
    }
}
