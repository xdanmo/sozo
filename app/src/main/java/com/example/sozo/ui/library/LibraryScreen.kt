package com.example.sozo.ui.library

import androidx.compose.animation.*
import androidx.compose.animation.core.spring
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.interaction.MutableInteractionSource
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.staggeredgrid.LazyVerticalStaggeredGrid
import androidx.compose.foundation.lazy.staggeredgrid.StaggeredGridCells
import androidx.compose.foundation.lazy.staggeredgrid.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.BasicTextField
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.Text
import androidx.compose.material3.ripple
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.SolidColor
import androidx.compose.ui.text.TextRange
import androidx.compose.ui.text.font.FontStyle
import androidx.compose.ui.text.input.TextFieldValue
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.sozo.data.db.PostEntity
import com.example.sozo.ui.components.pressScale
import kotlinx.coroutines.delay
import com.example.sozo.ui.theme.SquircleShape
import com.example.sozo.ui.theme.Type
import com.example.sozo.ui.theme.Ui
import kotlin.math.abs

// ── Placeholder messages for empty posts ────────────────────────────────

private val placeholders = listOf(
    "Nothing added yet. Tap to jot something down.",
    "No thoughts here yet. Come back when an idea arrives.",
    "Still empty. What are you in the mood for?",
    "Nothing yet, and that's okay. Start whenever you're ready.",
    "A blank canvas. The first idea is the hardest.",
    "Waiting for inspiration to strike…",
)

private fun placeholderFor(id: String) =
    placeholders[abs(id.hashCode()) % placeholders.size]

// ── Library Screen ──────────────────────────────────────────────────────

@Composable
fun LibraryScreen(
    viewModel: LibraryViewModel,
    onPostClick: (String) -> Unit,
    onAddClick: () -> Unit = {},
    onProfileClick: () -> Unit = {},
    modifier: Modifier = Modifier,
) {
    val state by viewModel.uiState.collectAsState()
    var showSearchField by remember { mutableStateOf(false) }

    Box(modifier = modifier.fillMaxSize().background(Ui.Bg)) {
        // Masonry grid
        LazyVerticalStaggeredGrid(
            columns = StaggeredGridCells.Fixed(2),
            verticalItemSpacing = 12.dp,
            horizontalArrangement = Arrangement.spacedBy(12.dp),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 88.dp,
                bottom = 40.dp,
            ),
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
        ) {
            items(state.posts, key = { it.id }) { post ->
                PostCard(
                    post = post,
                    onClick = { onPostClick(post.id) },
                )
            }
        }

        // Empty state
        if (state.posts.isEmpty()) {
            Column(
                modifier = Modifier
                    .fillMaxSize()
                    .statusBarsPadding()
                    .navigationBarsPadding(),
                verticalArrangement = Arrangement.Center,
                horizontalAlignment = Alignment.CenterHorizontally,
            ) {
                Icon(
                    imageVector = Icons.Rounded.Search,
                    contentDescription = null,
                    tint = Ui.Muted.copy(alpha = 0.3f),
                    modifier = Modifier.size(48.dp),
                )
                Spacer(Modifier.height(16.dp))
                Text(
                    text = if (state.isSearchActive) "No ideas match your search" else "No ideas yet",
                    style = Type.SectionHeader,
                    color = Ui.Muted,
                )
                Spacer(Modifier.height(8.dp))
                Text(
                    text = if (state.isSearchActive) "Try a different search term" else "Tap + to start capturing",
                    style = Type.Small,
                    color = Ui.Muted.copy(alpha = 0.6f),
                )
            }
        }

        // Top bar scrim: softly fades cards scrolling behind the top bar
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
                .background(
                    Brush.verticalGradient(
                        colors = listOf(
                            Ui.Bg,
                            Ui.Bg.copy(alpha = 0.92f),
                            Color.Transparent,
                        )
                    )
                )
        )

        // Top bar: Profile (left) | Search bar (middle) | Add (right)
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .statusBarsPadding()
                .padding(horizontal = 16.dp, vertical = 8.dp),
            verticalAlignment = Alignment.CenterVertically,
        ) {
            // Profile icon on the left (slides left and fades out/in)
            AnimatedVisibility(
                visible = !showSearchField,
                enter = slideInHorizontally(
                    initialOffsetX = { -it },
                    animationSpec = spring(stiffness = 600f),
                ) + expandHorizontally(
                    expandFrom = Alignment.End,
                    animationSpec = spring(stiffness = 600f),
                ) + fadeIn(animationSpec = spring(stiffness = 600f)),
                exit = slideOutHorizontally(
                    targetOffsetX = { -it },
                    animationSpec = spring(stiffness = 600f),
                ) + shrinkHorizontally(
                    shrinkTowards = Alignment.Start,
                    animationSpec = spring(stiffness = 600f),
                ) + fadeOut(animationSpec = spring(stiffness = 600f)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Ui.Field)
                            .border(1.dp, Ui.CardBorder, CircleShape)
                            .clickable(onClick = onProfileClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Menu",
                            tint = Ui.TextPrimary,
                            modifier = Modifier.size(20.dp),
                        )
                    }
                    Spacer(Modifier.width(10.dp))
                }
            }

            // Search bar in the middle (fixed 48dp height, crossfade)
            Box(
                modifier = Modifier
                    .weight(1f)
                    .height(48.dp),
            ) {
                Crossfade(
                    targetState = showSearchField,
                    animationSpec = spring(stiffness = 600f),
                    label = "searchBarCrossfade",
                ) { isSearchOpen ->
                    if (isSearchOpen) {
                        SearchBarExpanded(
                            query = state.searchQuery,
                            onQueryChanged = viewModel::onSearchQueryChanged,
                            onClose = {
                                viewModel.clearSearch()
                                showSearchField = false
                            },
                        )
                    } else {
                        SearchBarCollapsed(onClick = { showSearchField = true })
                    }
                }
            }

            // + icon on the right (slides right and fades out/in)
            AnimatedVisibility(
                visible = !showSearchField,
                enter = slideInHorizontally(
                    initialOffsetX = { it },
                    animationSpec = spring(stiffness = 600f),
                ) + expandHorizontally(
                    expandFrom = Alignment.Start,
                    animationSpec = spring(stiffness = 600f),
                ) + fadeIn(animationSpec = spring(stiffness = 600f)),
                exit = slideOutHorizontally(
                    targetOffsetX = { it },
                    animationSpec = spring(stiffness = 600f),
                ) + shrinkHorizontally(
                    shrinkTowards = Alignment.End,
                    animationSpec = spring(stiffness = 600f),
                ) + fadeOut(animationSpec = spring(stiffness = 600f)),
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Spacer(Modifier.width(10.dp))
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(CircleShape)
                            .background(Ui.Field)
                            .border(1.dp, Ui.CardBorder, CircleShape)
                            .clickable(onClick = onAddClick),
                        contentAlignment = Alignment.Center,
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Add,
                            contentDescription = "New Idea",
                            tint = Ui.TextPrimary,
                            modifier = Modifier.size(22.dp),
                        )
                    }
                }
            }
        }
    }
}

// ── Search Bars ─────────────────────────────────────────────────────────

@Composable
private fun SearchBarCollapsed(onClick: () -> Unit) {
    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(Ui.Field)
            .border(1.dp, Ui.CardBorder, shape)
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = "Search",
            tint = Ui.Muted,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        Text("Search", style = Type.Small, color = Ui.Muted)
    }
}

@Composable
private fun SearchBarExpanded(
    query: String,
    onQueryChanged: (String) -> Unit,
    onClose: () -> Unit,
) {
    var textFieldValue by remember {
        mutableStateOf(TextFieldValue(text = query, selection = TextRange(query.length)))
    }
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(query) {
        if (query != textFieldValue.text) {
            textFieldValue = textFieldValue.copy(
                text = query,
                selection = TextRange(query.length),
            )
        }
    }

    LaunchedEffect(Unit) {
        delay(100)
        runCatching { focusRequester.requestFocus() }
    }

    val shape = RoundedCornerShape(50)
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .height(48.dp)
            .clip(shape)
            .background(Ui.Field)
            .border(1.dp, Ui.Accent.copy(alpha = 0.5f), shape)
            .padding(start = 18.dp, end = 6.dp),
        verticalAlignment = Alignment.CenterVertically,
    ) {
        Icon(
            imageVector = Icons.Rounded.Search,
            contentDescription = null,
            tint = Ui.Accent,
            modifier = Modifier.size(20.dp),
        )
        Spacer(Modifier.width(10.dp))
        BasicTextField(
            value = textFieldValue,
            onValueChange = { newValue ->
                textFieldValue = newValue
                if (newValue.text != query) {
                    onQueryChanged(newValue.text)
                }
            },
            singleLine = true,
            textStyle = Type.Small.copy(color = Ui.TextPrimary),
            cursorBrush = SolidColor(Ui.Accent),
            modifier = Modifier
                .weight(1f)
                .focusRequester(focusRequester),
            decorationBox = { inner ->
                Box {
                    if (textFieldValue.text.isEmpty()) {
                        Text("Search", style = Type.Small, color = Ui.Muted)
                    }
                    inner()
                }
            },
        )
        IconButton(onClick = onClose) {
            Icon(
                imageVector = Icons.Rounded.Close,
                contentDescription = "Close search",
                tint = Ui.Muted,
                modifier = Modifier.size(20.dp),
            )
        }
    }
}

// ── Post Card ───────────────────────────────────────────────────────────

@Composable
fun PostCard(
    post: PostEntity,
    onClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val shape = remember { SquircleShape(rx = 36.dp, ry = 32.dp) }
    val source = remember { MutableInteractionSource() }

    Column(
        modifier = modifier
            .fillMaxWidth()
            .heightIn(min = 116.dp)
            .pressScale(source)
            .clip(shape)
            .background(Ui.Card)
            .border(1.dp, Ui.CardBorder, shape)
            .clickable(
                interactionSource = source,
                indication = ripple(),
                onClick = onClick,
            )
            .padding(horizontal = 20.dp, vertical = 16.dp),
    ) {
        Text(
            text = post.title,
            style = Type.CardTitle,
            color = Ui.TextPrimary,
            maxLines = 2,
            overflow = TextOverflow.Ellipsis,
        )
        if (post.description.isNotBlank()) {
            Text(
                text = post.description,
                style = Type.Small,
                color = Ui.Muted,
                maxLines = 4,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        } else {
            Text(
                text = placeholderFor(post.id),
                style = Type.Small.copy(fontStyle = FontStyle.Italic),
                color = Ui.TextSecondary,
                maxLines = 3,
                overflow = TextOverflow.Ellipsis,
                modifier = Modifier.padding(top = 8.dp),
            )
        }
    }
}
