# Heading & Subheading Hierarchy Implementation Plan

> **For agentic workers:** REQUIRED SUB-SKILL: Use superpowers:subagent-driven-development (recommended) or superpowers:executing-plans to implement this plan task-by-task. Steps use checkbox (`- [ ]`) syntax for tracking.

**Goal:** Implement a 2-level heading/subheading tree structure with vertical branching connectors, long-press inline creation, equal textbox spacing, and conditional delete icon visibility in project idea detail.

---

### Task 1: Database & Data Layer Schema Update
**Files:**
- Modify: `app/src/main/java/com/example/sozo/data/db/IdeaEntity.kt`
- Modify: `app/src/main/java/com/example/sozo/data/db/PostDao.kt`
- Modify: `app/src/main/java/com/example/sozo/data/db/AppDatabase.kt`
- Modify: `app/src/main/java/com/example/sozo/data/repo/PostRepository.kt`

- [ ] Add `val parentId: String? = null` and index to `IdeaEntity`.
- [ ] Add `deleteSubheadings(parentId: String)` query to `PostDao`.
- [ ] Add `MIGRATION_1_2` and bump Room database version to 2 in `AppDatabase.kt`.
- [ ] Update `PostRepository.addIdea` to accept optional `parentId` and `deleteIdea` to cascade delete child subheadings.
- [ ] Compile and verify with `./gradlew assembleDebug`.

---

### Task 2: ViewModel Support for Headings and Subheadings
**Files:**
- Modify: `app/src/main/java/com/example/sozo/ui/library/PostDetailViewModel.kt`

- [ ] Add `addHeading(content: String)` to `PostDetailViewModel`.
- [ ] Add `addSubheading(parentId: String, content: String = ""): String` returning the created ID and tracking `newlyCreatedIdeaId` for immediate focus.
- [ ] Add `updateIdeaContent(id: String, content: String)` for inline editing.
- [ ] Compile and verify with `./gradlew assembleDebug`.

---

### Task 3: Top Bar Delete Icon Visibility (Edit Mode Only)
**Files:**
- Modify: `app/src/main/java/com/example/sozo/ui/library/PostDetailScreen.kt`

- [ ] Wrap the top bar delete icon in `if (isEditing) { ... }` so it is hidden in normal viewing mode.
- [ ] Compile and verify with `./gradlew assembleDebug`.

---

### Task 4: Visual Tree Hierarchy, Vertical Branching Lines, and Inline Creation
**Files:**
- Modify: `app/src/main/java/com/example/sozo/ui/library/PostDetailScreen.kt`

- [ ] Split idea list into headings (`parentId == null`) and grouped subheadings (`parentId != null`).
- [ ] Implement `HeadingCard` and `SubheadingCard` with equal top/bottom padding (`14.dp`) inside every textbox.
- [ ] Implement vertical branching line connector using `Modifier.drawBehind` connecting parent heading to each child subheading.
- [ ] Implement long-press behavior:
  - Long-press on heading creates connected subheading beneath it.
  - Long-press on subheading creates sibling subheading under the same parent.
  - Newly created subheading renders inline editable `BasicTextField` with active `FocusRequester` and keyboard.
- [ ] Wire bottom bar to add top-level headings with placeholder `"Add a plan / heading…"`.
- [ ] Compile and verify with `./gradlew assembleDebug`.
