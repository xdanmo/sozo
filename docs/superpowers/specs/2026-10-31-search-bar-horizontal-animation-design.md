# Design: Horizontal Search Bar Expansion & Symmetrical Icon Animation

## Intent
Provide a smooth, purely horizontal expansion when clicking the search bar in `LibraryScreen`, causing the Profile icon on the left to slide out to the left and disappear, and the `+` icon on the right to slide out to the right and disappear. When search is dismissed, the animation inverts seamlessly with zero vertical movement.

## Goals
- Symmetrical horizontal slide & fade for side icons (Profile slides left, `+` slides right).
- Smooth horizontal expansion of the search bar to fill the full width of the row.
- Zero vertical movement: eliminate all vertical slides, dynamic padding shifts, and height jitter.
- Smooth inverse animation when search is canceled.

## Non-Goals
- Changing search query logic or backend persistence.
- Modifying other screens or top bars.

## Approaches Considered
1. **Approach 1 (Selected): Symmetrical Horizontal Slide + Width Expansion + Crossfade**
   - Profile icon: `AnimatedVisibility` with `slideInHorizontally { -it } + expandHorizontally() + fadeIn()` entering, and `slideOutHorizontally { -it } + shrinkHorizontally() + fadeOut()` exiting.
   - `+` icon: `AnimatedVisibility` with `slideInHorizontally { it } + expandHorizontally() + fadeIn()` entering, and `slideOutHorizontally { it } + shrinkHorizontally() + fadeOut()` exiting.
   - Search bar: Takes `Modifier.weight(1f)` with fixed `52.dp` height. As side slots expand/shrink, the center bar automatically animates width. Content transitions via `Crossfade`.
   - Grid padding: Locked at constant `116.dp` top padding.
2. **Approach 2: Manual Translation Offset**
   - Translate icons off-screen with `graphicsLayer`. Dropped because it requires manual pixel calculations and can clip or cause touch target artifacts.

## Detailed Plan
1. In `LibraryScreen.kt`:
   - Lock `LazyVerticalStaggeredGrid` top padding to constant `116.dp`.
   - Wrap Profile icon slot in `AnimatedVisibility` with horizontal slide/shrink towards the left.
   - Wrap `+` icon slot in `AnimatedVisibility` with horizontal slide/shrink towards the right.
   - Replace vertical slide in search bar transition with `Crossfade` or pure `fadeIn`/`fadeOut`.
   - Lock search bar and row container to fixed `52.dp` height.
2. Build and verify via Gradle.
