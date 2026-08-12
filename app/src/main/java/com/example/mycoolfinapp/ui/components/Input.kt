package com.example.mycoolfinapp.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.relocation.BringIntoViewRequester
import androidx.compose.foundation.relocation.bringIntoViewRequester
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.foundation.text.KeyboardActionScope
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.text.input.TextFieldLineLimits
import androidx.compose.foundation.text.input.placeCursorAtEnd
import androidx.compose.foundation.text.input.rememberTextFieldState
import androidx.compose.foundation.text.input.setTextAndPlaceCursorAtEnd
import androidx.compose.foundation.text.selection.LocalTextSelectionColors
import androidx.compose.foundation.text.selection.TextSelectionColors
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.runtime.snapshotFlow
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.focus.onFocusChanged
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.platform.LocalSoftwareKeyboardController
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import com.example.mycoolfinapp.ui.theme.CornerXs
import com.example.mycoolfinapp.ui.theme.ElementDark
import com.example.mycoolfinapp.ui.theme.InactiveGray
import com.example.mycoolfinapp.ui.theme.InputHeight
import com.example.mycoolfinapp.ui.theme.SpaceM
import com.example.mycoolfinapp.ui.theme.SpaceXs
import com.example.mycoolfinapp.ui.theme.TextWhite
import kotlinx.coroutines.flow.collect

@Composable
fun AppInput(
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    modifier: Modifier = Modifier,
    onClick: (() -> Unit)? = null,
    keyboardOptions: KeyboardOptions = KeyboardOptions.Default,
    keyboardActions: KeyboardActions = KeyboardActions.Default,
    balanceMode: Boolean = false,
    placeholder: String = "0",
) {
    val shape = RoundedCornerShape(CornerXs)
    val containerModifier = modifier
        .fillMaxWidth()
        .height(InputHeight)

    CompositionLocalProvider(
        LocalTextSelectionColors provides TextSelectionColors(
            handleColor = InactiveGray,
            backgroundColor = InactiveGray.copy(alpha = 0.4f),
        )
    ) {
        if (onClick != null) {
            Row(
                modifier = containerModifier
                    .clip(shape)
                    .background(ElementDark)
                    .clickable(onClick = onClick)
                    .padding(horizontal = SpaceM),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Text(
                    text = label,
                    style = MaterialTheme.typography.bodyLarge,
                    color = InactiveGray,
                )
                Spacer(Modifier.width(SpaceXs))
                Box(
                    modifier = Modifier.weight(1f).fillMaxHeight(),
                    contentAlignment = Alignment.CenterEnd,
                ) {
                    Text(
                        text = value,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = TextWhite,
                            textAlign = TextAlign.End,
                        ),
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
            }
        } else {
            StateInput(
                containerModifier = containerModifier.background(ElementDark, shape),
                label = label,
                value = value,
                onValueChange = onValueChange,
                keyboardOptions = keyboardOptions,
                keyboardActions = keyboardActions,
                placeholder = if (balanceMode) placeholder else null,
            )
        }
    }
}

@Composable
private fun StateInput(
    containerModifier: Modifier,
    label: String,
    value: String,
    onValueChange: (String) -> Unit,
    keyboardOptions: KeyboardOptions,
    keyboardActions: KeyboardActions,
    placeholder: String?,
) {
    val state = rememberTextFieldState(initialText = value)
    val focusRequester = remember { FocusRequester() }
    val bringIntoViewRequester = remember { BringIntoViewRequester() }
    val keyboardController = LocalSoftwareKeyboardController.current
    var hasFocus by remember { mutableStateOf(false) }

    LaunchedEffect(value) {
        val current = state.text.toString()
        if (value != current) {
            state.setTextAndPlaceCursorAtEnd(value)
        }
    }

    LaunchedEffect(state) {
        snapshotFlow { state.text.toString() }
            .collect { text ->
                if (text != value) {
                    onValueChange(text)
                }
            }
    }

    LaunchedEffect(hasFocus) {
        if (hasFocus) {
            state.edit { placeCursorAtEnd() }
            bringIntoViewRequester.bringIntoView()
        }
    }

    Box(modifier = containerModifier) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = SpaceM),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = label,
                style = MaterialTheme.typography.bodyLarge,
                color = InactiveGray,
            )
            Spacer(Modifier.width(SpaceXs))
            Box(
                modifier = Modifier.weight(1f).fillMaxHeight(),
                contentAlignment = Alignment.CenterEnd,
            ) {
                if (placeholder != null && state.text.isEmpty()) {
                    Text(
                        text = placeholder,
                        style = MaterialTheme.typography.bodyLarge.copy(
                            color = InactiveGray,
                            textAlign = TextAlign.End,
                        ),
                        maxLines = 1,
                        modifier = Modifier.fillMaxWidth(),
                    )
                }
                BasicTextField(
                    state = state,
                    textStyle = MaterialTheme.typography.bodyLarge.copy(
                        color = TextWhite,
                        textAlign = TextAlign.End,
                    ),
                    keyboardOptions = keyboardOptions,
                    onKeyboardAction = { performDefaultAction ->
                        val action = keyboardActions.onDone
                        if (action != null) {
                            action.invoke(object : KeyboardActionScope {
                                override fun defaultKeyboardAction(imeAction: ImeAction) {
                                    performDefaultAction()
                                }
                            })
                        } else {
                            performDefaultAction()
                        }
                    },
                    cursorBrush = SolidColor(InactiveGray),
                    lineLimits = TextFieldLineLimits.SingleLine,
                    modifier = Modifier
                        .fillMaxWidth()
                        .focusRequester(focusRequester)
                        .bringIntoViewRequester(bringIntoViewRequester)
                        .onFocusChanged { hasFocus = it.isFocused },
                )
            }
        }
        Box(
            modifier = Modifier
                .fillMaxSize()
                .clickable(
                    interactionSource = remember { MutableInteractionSource() },
                    indication = null,
                ) {
                    focusRequester.requestFocus()
                    state.edit { placeCursorAtEnd() }
                    keyboardController?.show()
                },
        )
    }
}
