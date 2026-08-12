package com.example.mycoolfinapp.ui.components

import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import compose.icons.TablerIcons
import compose.icons.tablericons.Minus
import compose.icons.tablericons.Plus
import com.example.mycoolfinapp.ui.theme.CornerXs
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.IconButtonSize
import com.example.mycoolfinapp.ui.theme.IconSize
import com.example.mycoolfinapp.ui.theme.InputHeight
import com.example.mycoolfinapp.ui.theme.TextWhite

@Composable
fun AppButton(
    text: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(InputHeight),
        shape = RoundedCornerShape(CornerXs),
        color = ElementDark,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = text,
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
            )
        }
    }
}

@Composable
fun CancelButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.height(InputHeight),
        shape = RoundedCornerShape(CornerXs),
        color = ElementDark,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Text(
                text = "CANCEL",
                style = MaterialTheme.typography.bodyLarge,
                color = TextWhite,
            )
        }
    }
}

@Composable
fun FABAddButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(IconButtonSize),
        shape = RoundedCornerShape(CornerXs),
        color = ElementDark,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = TablerIcons.Plus,
                contentDescription = "Add",
                tint = TextWhite,
                modifier = Modifier.size(IconSize),
            )
        }
    }
}

@Composable
fun FABSubtractButton(
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(IconButtonSize),
        shape = RoundedCornerShape(CornerXs),
        color = ElementDark,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = TablerIcons.Minus,
                contentDescription = "Subtract",
                tint = TextWhite,
                modifier = Modifier.size(IconSize),
            )
        }
    }
}

@Composable
fun CategoryIconButton(
    icon: ImageVector,
    color: Color,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    Surface(
        onClick = onClick,
        modifier = modifier.size(IconButtonSize),
        shape = RoundedCornerShape(CornerXs),
        color = ElementDark,
    ) {
        Box(contentAlignment = Alignment.Center) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = color,
                modifier = Modifier.size(IconSize),
            )
        }
    }
}
