package com.example.sozo.ui.add

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.unit.dp
import com.example.sozo.ui.theme.SquircleShape
import com.example.sozo.ui.theme.Type
import com.example.sozo.ui.theme.Ui

/**
 * Add screen — a simple, focused form for creating a new topic.
 * Just a title and an optional description. That's it.
 */
@Composable
fun AddScreen(
    viewModel: AddViewModel,
    onSaved: (String) -> Unit,
    onBack: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    val saveEnabled = state.title.isNotBlank()
    val buttonShape = RoundedCornerShape(50)
    val fieldShape = remember { SquircleShape(rx = 34.dp, ry = 34.dp) }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        kotlinx.coroutines.delay(150)
        runCatching { focusRequester.requestFocus() }
    }

    val buttonBg by animateColorAsState(
        targetValue = if (saveEnabled) Ui.Accent else Ui.CardBorder,
        animationSpec = spring(stiffness = 600f),
        label = "buttonBg",
    )
    val buttonTextColor by animateColorAsState(
        targetValue = if (saveEnabled) Ui.OnAccent else Ui.Muted,
        animationSpec = spring(stiffness = 600f),
        label = "buttonText",
    )

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(Ui.Bg)
            .statusBarsPadding()
            .navigationBarsPadding()
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(14.dp))

        // Top bar: "Create" title on left, Close button on right
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .height(48.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            Text(
                text = "Create",
                style = Type.Title,
                color = Ui.TextPrimary,
            )
            Spacer(Modifier.weight(1f))
            Box(
                modifier = Modifier
                    .size(40.dp)
                    .clip(CircleShape)
                    .background(Ui.Field)
                    .border(1.dp, Ui.CardBorder, CircleShape)
                    .clickable(onClick = onBack),
                contentAlignment = Alignment.Center,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Close,
                    contentDescription = "Close",
                    tint = Ui.TextPrimary,
                    modifier = Modifier.size(20.dp),
                )
            }
        }

        Spacer(Modifier.height(28.dp))

        // Title field
        Text("Title", style = Type.Label, color = Ui.Muted, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        BasicTextField(
            value = state.title,
            onValueChange = viewModel::onTitleChanged,
            singleLine = true,
            textStyle = Type.CardTitle.copy(color = Ui.TextPrimary),
            cursorBrush = SolidColor(Ui.Accent),
            modifier = Modifier
                .fillMaxWidth()
                .clip(fieldShape)
                .background(Ui.Field)
                .border(1.dp, Ui.CardBorder, fieldShape)
                .focusRequester(focusRequester)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            decorationBox = { inner ->
                Box {
                    if (state.title.isEmpty()) {
                        Text(
                            "What's on your mind?",
                            style = Type.CardTitle,
                            color = Ui.Muted.copy(alpha = 0.5f),
                        )
                    }
                    inner()
                }
            },
        )

        Spacer(Modifier.height(20.dp))

        // Description field
        Text("Description", style = Type.Label, color = Ui.Muted, modifier = Modifier.padding(bottom = 8.dp, start = 4.dp))
        BasicTextField(
            value = state.description,
            onValueChange = viewModel::onDescriptionChanged,
            textStyle = Type.Small.copy(color = Ui.TextPrimary),
            cursorBrush = SolidColor(Ui.Accent),
            modifier = Modifier
                .fillMaxWidth()
                .heightIn(min = 120.dp)
                .clip(fieldShape)
                .background(Ui.Field)
                .border(1.dp, Ui.CardBorder, fieldShape)
                .padding(horizontal = 20.dp, vertical = 20.dp),
            decorationBox = { inner ->
                Box(Modifier.fillMaxWidth(), contentAlignment = Alignment.TopStart) {
                    if (state.description.isEmpty()) {
                        Text(
                            "A quick note about this topic (optional)",
                            style = Type.Small,
                            color = Ui.Muted.copy(alpha = 0.5f),
                        )
                    }
                    inner()
                }
            },
        )

        Spacer(Modifier.weight(1f))

        // Save button
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(bottom = 24.dp)
                .height(56.dp)
                .clip(buttonShape)
                .background(buttonBg)
                .then(
                    if (saveEnabled) {
                        Modifier.clickable { viewModel.save(onSaved) }
                    } else {
                        Modifier
                    }
                ),
            contentAlignment = Alignment.Center,
        ) {
            Text(
                text = "Capture",
                style = Type.CardTitle,
                color = buttonTextColor,
            )
        }
    }
}
