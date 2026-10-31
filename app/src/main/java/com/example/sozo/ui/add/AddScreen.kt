package com.example.sozo.ui.add

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Lightbulb
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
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
            .padding(horizontal = 20.dp),
    ) {
        Spacer(Modifier.height(16.dp))

        // Header
        Row(
            verticalAlignment = Alignment.CenterVertically,
            modifier = Modifier.fillMaxWidth(),
        ) {
            IconButton(
                onClick = onBack,
                modifier = Modifier.size(36.dp),
            ) {
                Icon(
                    Icons.AutoMirrored.Rounded.ArrowBack,
                    contentDescription = "Back",
                    tint = Ui.TextPrimary,
                )
            }
            Spacer(Modifier.width(8.dp))
            Icon(
                Icons.Rounded.Lightbulb,
                contentDescription = null,
                tint = Ui.Accent,
                modifier = Modifier.size(26.dp),
            )
            Spacer(Modifier.width(10.dp))
            Text(
                text = "New Idea",
                style = Type.Title,
                color = Ui.TextPrimary,
            )
        }

        Spacer(Modifier.height(8.dp))
        Text(
            text = "Capture a topic, then branch out with ideas later.",
            style = Type.Small,
            color = Ui.Muted,
        )

        Spacer(Modifier.height(32.dp))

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
                .padding(horizontal = 20.dp, vertical = 16.dp),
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
                .padding(horizontal = 20.dp, vertical = 16.dp),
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
