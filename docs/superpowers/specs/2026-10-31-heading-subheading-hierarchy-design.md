# Design: Heading & Subheading Hierarchy in Project Idea Detail

## 1. Intent & Context
Inside an added project idea (Topic Detail screen), the user wants a two-level hierarchy of thoughts:
- **Headings (Plans):** Top-level thoughts added from the bottom bar.
- **Subheadings:** Connected, indented thoughts branching off a parent heading.
- **Visual Connection:** Parent and child cards are connected by a vertical branching line.
- **Delete Icon Visibility:** Topic deletion in the top bar is only available in Edit mode.

---

## 2. Requirements & Behavior

### 2.1 Delete Icon
- **Normal viewing mode:** Top bar delete icon is hidden.
- **Edit mode (`isEditing == true`):** Top bar delete icon is visible, allowing the user to delete the topic.

### 2.2 Heading & Subheading Hierarchy
- **Bottom input bar:** Adds a new top-level Heading (`parentId == null`).
- **Long-press on a Heading:** Instantly inserts a connected Subheading beneath it with an inline empty card and focused cursor (Approach 3 selected).
- **Long-press on a Subheading:** Instantly inserts a sibling Subheading under the same parent at the same indentation level (not a 3rd deeper level).
- **Indentation:** Subheadings have a larger left margin (e.g. 28dp connector column) to visually distinguish hierarchy.
- **Branching Line:** A continuous vertical and branching line connects the parent heading to each child subheading card.

### 2.3 Textbox Spacing
- Every textbox (heading, subheading, editable field) maintains equal top and bottom padding (`vertical = 14.dp`, `horizontal = 16.dp`).
- Uniform spacing and card styling across headings and subheadings.

---

## 3. Architecture & Data Model

### 3.1 Database (`IdeaEntity` & `AppDatabase`)
- Add `parentId: String? = null` to `IdeaEntity` with an index on `parentId`.
- Bump Room database version from `1` to `2`.
- Add `MIGRATION_1_2`:
  ```sql
  ALTER TABLE ideas ADD COLUMN parentId TEXT DEFAULT NULL;
  CREATE INDEX IF NOT EXISTS index_ideas_parentId ON ideas(parentId);
  ```

### 3.2 Repository (`PostRepository`)
- `addIdea(postId: String, content: String, parentId: String? = null): IdeaEntity`
- `deleteIdea(idea: IdeaEntity)`: deletes the idea, and if it is a parent heading, cascades to delete child subheadings.

### 3.3 ViewModel (`PostDetailViewModel`)
- `addHeading(content: String)`: creates a top-level idea (`parentId = null`).
- `addSubheading(parentId: String, content: String = "")`: creates a child idea and triggers immediate inline focus.
- `updateIdeaContent(id: String, content: String)`: updates text as user types or completes editing.

### 3.4 UI Components (`PostDetailScreen.kt`)
- **Top Bar:** Render delete icon conditionally: `if (isEditing) { IconButton(...) { Icon(Icons.Rounded.Delete, ...) } }`.
- **Tree Layout:**
  - Group ideas by parent: `headings = ideas.filter { it.parentId == null }`, `subheadings = ideas.filter { it.parentId != null }.groupBy { it.parentId }`.
  - For each heading, render `HeadingCard(onLongClick = { viewModel.addSubheading(heading.id) })`.
  - If it has subheadings, render each with `BranchLineConnector` on the left and `SubheadingCard(onLongClick = { viewModel.addSubheading(heading.id) })`.
- **Branching Line Rendering:** Custom canvas drawing using `Modifier.drawBehind`:
  - Vertical trunk line from top to bottom.
  - Curved / horizontal elbow connecting to the child card center.
  - Final child stops the vertical trunk at the elbow.
- **Inline Editing:** When a new subheading is added with empty content, it renders an active `BasicTextField` with `FocusRequester` so keyboard opens immediately.

---

## 4. Approaches Considered

1. **Modal / Sheet Input Dialog:**
   - *Pros:* Separates editing from tree rendering.
   - *Cons:* Heavyweight, modal popup interrupts visual flow.
2. **Bottom Input Bar Target Mode:**
   - *Pros:* Reuses existing input bar.
   - *Cons:* Distance between long-pressed card and bottom bar confuses users.
3. **Inline Empty Card (Selected by User):**
   - *Pros:* Direct manipulation; subheadings appear exactly where they belong in the tree, cursor is active immediately.
   - *Cons:* Needs clean focus management for newly inserted cards.

---

## 5. Non-Goals
- Infinite nested levels beyond heading and subheading (strictly 2 levels as specified).
- Drag-and-drop reordering between branches (can be added later).
