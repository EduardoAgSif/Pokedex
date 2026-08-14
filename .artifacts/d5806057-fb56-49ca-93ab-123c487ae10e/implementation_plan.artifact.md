# Pokedex App Update and Search Features

Update the project dependencies to resolve potential compatibility issues and implement a navigation drawer with search options.

## User Review Required

> [!IMPORTANT]
> The "Search by Class" feature is implemented as a filter by Pokemon Type (e.g., Fire, Water, Grass) since "Class" is typically synonymous with Type in the Pokemon domain.

> [!NOTE]
> Dependency updates (AGP and Kotlin) are proposed to address the compatibility issues reported by the IDE.

## Proposed Changes

### Build Configuration

#### [MODIFY] [libs.versions.toml](file:///C:/Users/eduar/AndroidStudioProjects/Pokedex/gradle/libs.versions.toml)
- Update `agp` from `9.2.1` to `9.3.1`.
- Update `kotlin` from `2.2.10` to `2.4.10`.

---

### UI - Pokemon List Screen

#### [MODIFY] [PokemonListScreen.kt](file:///C:/Users/eduar/AndroidStudioProjects/Pokedex/app/src/main/java/com/example/pokedex/ui/screens/list/PokemonListScreen.kt)
- Wrap the `Scaffold` with `ModalNavigationDrawer`.
- Implement `ModalDrawerSheet` with two main navigation items:
    - **Search by Name**: Triggers the existing search bar in the TopAppBar.
    - **Search by Class**: Opens a type selection dialog to filter Pokemon by their elemental type.
- Add `selectedType` state to handle filtering by class/type.
- Update the filtering logic to combine name search and type filtering.
- Connect the menu icon in the `TopAppBar` to open the drawer.

---

### UI - Components (New)

#### [NEW] [TypeFilterDialog.kt](file:///C:/Users/eduar/AndroidStudioProjects/Pokedex/app/src/main/java/com/example/pokedex/ui/components/TypeFilterDialog.kt)
- Create a new composable for selecting a Pokemon type from a grid/list of available types.

## Verification Plan

### Automated Tests
- Run `./gradlew test` to ensure basic logic remains intact.
- Run `./gradlew assembleDebug` to verify the build completes successfully with new dependency versions.

### Manual Verification
1. **Open the Drawer**: Tap the menu icon (three horizontal lines) and verify the drawer opens.
2. **Search by Name**: Tap "Search by Name" in the drawer and verify the search bar appears in the TopAppBar.
3. **Search by Class**:
    - Tap "Search by Class" in the drawer.
    - Select a type (e.g., "Fire") from the dialog.
    - Verify the list only shows Fire-type Pokemon.
4. **Combined Filtering**: Search for a name while a type filter is active and verify the results match both criteria.
5. **Clear Filters**: Verify there's a way to clear the type filter (e.g., an "All Types" option or a clear button).
