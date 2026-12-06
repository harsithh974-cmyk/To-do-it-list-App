# TaskFlow – Smart To-Do List

A complete, production-structured Android productivity application built with **Java**, **XML**, **Material Design 3**, **RecyclerView**, **SQLite**, and **SharedPreferences**. Designed with a modern SaaS aesthetic featuring **Navy Blue**, **Crisp White**, and **Electric Violet** accents (plus a Deep Navy dark mode).

---

## Features Implemented

### Core Requirements
- **RecyclerView Task Feed**: Multi-view-type `TaskAdapter` with `DiffUtil`, stable IDs, collapsible sections, and layout animations.
- **EditText Task Creation**: Quick-add `EditText` bars on both the Daily Dashboard and All Tasks screens, plus full `EditText` title and description inputs on the dedicated Add/Edit Task screens.
- **CheckBox Completion**: Interactive `CheckBox` on every task card with animated strikethrough and instant persistence to SQLite.
- **Swipe-to-Delete**: `ItemTouchHelper.SimpleCallback` (`SwipeToDeleteCallback`) supporting left/right swipe with crimson canvas drawing and a **Snackbar UNDO** action.
- **Live Remaining Counter**: Real-time remaining task counter badge in the top Navy header bar, Dashboard hero card, and All Tasks summary bar.

### Advanced Productivity Features
- **Edit Existing Tasks**: Tap any task card to open `EditTaskActivity` pre-populated from SQLite.
- **Task Descriptions**: Optional multi-line notes displayed on task cards and editable in full.
- **Priority Levels**: `Low` (Emerald), `Medium` (Amber), and `High` (Coral Red) with left color strips and priority badges.
- **Due Dates & Times**: Native `DatePickerDialog`, `TimePickerDialog`, and quick-pick chips (`Today`, `Tomorrow`, `Next Week`, `No Date`).
- **Categories**: `Work`, `Personal`, `Study`, `Health`, `Shopping`, `Finance`, and `General` with interactive Dashboard category cards.
- **Search, Filtering & Sorting**: Real-time search across title, description, and category; filter chips for All, Pending, Overdue, High, Medium, Low, and Category; sort menu (Due Date, Priority, Newest First, Title A–Z).
- **Pending & Completed Sections**: Collapsible `In Progress` and `Completed` sections on the All Tasks screen.
- **Task Progress Percentage**: Overall and today-specific completion percentages with animated `LinearProgressIndicator`s.
- **Local SQLite Database**: `TaskDatabaseHelper` (`SQLiteOpenHelper`) ensuring full persistence across app restarts.
- **Task Reminders**: `AlarmManager` + `ReminderReceiver` + `NotificationChannel` with an inline **Mark Done** notification action and `BootReceiver` reboot rescheduling.
- **Overdue Detection**: Automatic detection (`!completed && dueDate > 0 && dueDate < now`) with red `OVERDUE` pills, a Dashboard warning banner, and an Overdue filter.

---

## The 7 Screens

1. **Daily Dashboard (`DashboardFragment`)**: Time-aware greeting, remaining task counter, Navy-to-Violet progress card, overdue alert banner, quick-add `EditText`, horizontal category cards, and Today & Priority Focus `RecyclerView`.
2. **All Tasks (`AllTasksFragment`)**: Quick-add bar, real-time search, sort menu, filter chips, remaining counter, and collapsible Pending / Completed `RecyclerView` sections with swipe-to-delete.
3. **Add Task (`AddTaskActivity`)**: Dedicated task creation screen with title/description `EditText`s, priority selector cards, category chips, date/time pickers, and reminder switch.
4. **Edit Task (`EditTaskActivity`)**: Dedicated task editing screen pre-loaded by SQLite task ID, supporting field updates, completion toggle, and delete confirmation.
5. **Completed Tasks (`CompletedTasksFragment`)**: Dedicated archive of completed tasks with completion rate banner, swipe-to-delete, uncheck-to-restore, and Clear All Completed action.
6. **Statistics (`StatisticsFragment`)**: Overall & today's completion percentages, 4 KPI cards (`Total`, `Remaining`, `Completed`, `Overdue`), Priority breakdown bars, and a custom Canvas `CategoryChartView`.
7. **Settings (`SettingsFragment`)**: Persisted via `SharedPreferences` (`SettingsManager`) — display name, default priority, default category, default sort order, reminders toggle, show completed on dashboard toggle, Deep Navy Dark Mode toggle, and sample/clear data tools.

---

## Architecture & Package Structure

```text
app/src/main/java/com/taskflow/app/
├── TaskFlowApplication.java           # Theme init & notification channel setup
├── model/
│   ├── Task.java                      # Core task POJO & overdue/due-today helpers
│   ├── Priority.java                  # LOW, MEDIUM, HIGH enum
│   └── Category.java                  # Built-in task categories
├── domain/
│   ├── DateUtils.java                 # Date/time formatting & greeting helpers
│   ├── SortOrder.java                 # Sort order options
│   ├── TaskFilter.java                # Search, status/priority/category filters & sorting
│   ├── TaskStats.java                 # Aggregated KPI snapshot
│   └── TaskStatsCalculator.java       # Pure Java progress & breakdown calculator
├── data/
│   ├── TaskContract.java              # SQLite table & column definitions
│   ├── TaskDatabaseHelper.java        # SQLiteOpenHelper CRUD implementation
│   ├── SettingsManager.java           # SharedPreferences wrapper
│   └── TaskRepository.java            # Singleton repository & listener notifications
├── reminder/
│   ├── ReminderScheduler.java         # AlarmManager scheduling & cancellation
│   ├── ReminderReceiver.java          # High-priority notification builder
│   ├── ReminderActionReceiver.java    # Inline "Mark Done" notification action
│   └── BootReceiver.java              # Reschedules reminders after reboot
└── ui/
    ├── MainActivity.java              # Host activity with BottomNav & FAB
    ├── adapter/
    │   ├── TaskAdapter.java           # DiffUtil multi-view-type RecyclerView adapter
    │   ├── TaskListItem.java          # Section header & task row wrapper
    │   ├── SwipeToDeleteCallback.java # ItemTouchHelper swipe gesture handler
    │   └── CategoryCardAdapter.java   # Horizontal category summary cards
    ├── common/TaskActionHelper.java   # Shared edit launch & undo-delete helper
    ├── dashboard/DashboardFragment.java
    ├── tasks/AllTasksFragment.java
    ├── completed/CompletedTasksFragment.java
    ├── stats/
    │   ├── StatisticsFragment.java
    │   └── CategoryChartView.java     # Custom Canvas grouped bar chart
    ├── settings/SettingsFragment.java
    └── taskform/
        ├── BaseTaskFormActivity.java
        ├── AddTaskActivity.java
        └── EditTaskActivity.java
```

---

## Running Unit Tests

JUnit 4 unit tests are located in `app/src/test/java/com/taskflow/app/`:
- `TaskModelTest.java`
- `TaskFilterTest.java`
- `TaskStatsCalculatorTest.java`

Run all unit tests via Gradle:
```bash
./gradlew testDebugUnitTest
```
(On Windows PowerShell: `.\gradlew.bat testDebugUnitTest` or `gradle testDebugUnitTest`)

---

## Building & Installing the APK

### Option 1: Android Studio
1. Open the project root folder (`to do it`) in **Android Studio**.
2. Wait for Gradle Sync to complete (requires Android SDK Platform 37 / Build Tools 36.0.0 and JDK 17).
3. Select **Build > Build Bundle(s) / APK(s) > Build APK(s)** to generate `app/build/outputs/apk/debug/app-debug.apk`.
4. Connect an Android device (USB debugging enabled) or launch an emulator (API 24+) and click **Run**.

### Option 2: Command Line (Gradle)
Build a debug APK:
```powershell
.\gradlew.bat assembleDebug
```
The generated APK will be at:
```text
app\build\outputs\apk\debug\app-debug.apk
```
Install onto a connected device or emulator via ADB:
```powershell
adb install -r app\build\outputs\apk\debug\app-debug.apk
```
Build a release APK (unsigned or signed via `signingConfigs` in `app/build.gradle`):
```powershell
.\gradlew.bat assembleRelease
```
