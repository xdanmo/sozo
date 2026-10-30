package com.example.sozo.ui.components

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesomeMosaic
import androidx.compose.material.icons.rounded.Person
import androidx.compose.material3.Icon
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.unit.dp
import com.example.sozo.ui.theme.Ui
import com.example.sozo.ui.theme.Type

enum class BottomTab(val label: String, val icon: ImageVector) {
    Library("Library", Icons.Rounded.AutoAwesomeMosaic),
    Add("Add", Icons.Rounded.Add),
    Profile("Profile", Icons.Rounded.Person),
}

/**
 * Frosted-glass capsule bottom bar. 72dp tall with 4dp internal padding.
 * The selected tab becomes a smaller capsule inside with the accent color.
 * Selected tab width grows to ~1.7× the others.
 */
@Composable
fun GlassBottomBar(
    selectedTab: BottomTab,
    onTabSelected: (BottomTab) -> Unit,
    modifier: Modifier = Modifier,
) {
    val barShape = RoundedCornerShape(50)

    Box(
        modifier = modifier
            .padding(horizontal = 24.dp, vertical = 16.dp)
            .fillMaxWidth()
            .height(72.dp)
            .clip(barShape)
            .background(Ui.Card.copy(alpha = 0.85f)),
        contentAlignment = Alignment.Center,
    ) {
        Row(
            modifier = Modifier
                .fillMaxSize()
                .padding(4.dp),
            horizontalArrangement = Arrangement.SpaceEvenly,
            verticalAlignment = Alignment.CenterVertically,
        ) {
            BottomTab.entries.forEach { tab ->
                val selected = tab == selectedTab
                val tabShape = RoundedCornerShape(50)
                val bgColor by animateColorAsState(
                    targetValue = if (selected) Ui.Accent else Color.Transparent,
                    animationSpec = spring(stiffness = 600f),
                    label = "tabBg",
                )
                val contentColor by animateColorAsState(
                    targetValue = if (selected) Ui.OnAccent else Ui.Muted,
                    animationSpec = spring(stiffness = 600f),
                    label = "tabContent",
                )

                Row(
                    modifier = Modifier
                        .weight(if (selected) 1.7f else 1f)
                        .fillMaxHeight()
                        .clip(tabShape)
                        .background(bgColor)
                        .clickable(
                            interactionSource = remember { MutableInteractionSource() },
                            indication = null,
                        ) { onTabSelected(tab) },
                    horizontalArrangement = Arrangement.Center,
                    verticalAlignment = Alignment.CenterVertically,
                ) {
                    Icon(
                        imageVector = tab.icon,
                        contentDescription = tab.label,
                        tint = contentColor,
                        modifier = Modifier.size(24.dp),
                    )
                    if (selected) {
                        Spacer(Modifier.width(8.dp))
                        Text(
                            text = tab.label,
                            style = Type.Label,
                            color = contentColor,
                        )
                    }
                }
            }
        }
    }
}
