# Pass Task 4.1 - Personal Event Planner App

This repository contains a complete Android Studio project for the university assignment **Pass Task 4.1 - Personal Event Planner App**.

## Features

- Create, view, edit, and delete events
- Room database for local device storage
- Single `MainActivity` with Fragment-based navigation
- Bottom navigation for Event List and Add Event screens
- RecyclerView list sorted by upcoming date/time
- DatePickerDialog and TimePickerDialog for selecting event time
- Validation for empty title, missing date/time, and past date/time
- Toast and Snackbar feedback for user actions
- Friendly empty state when no events exist

## Project Structure

```text
Task-4.1p-in-sit305/
app/
  build.gradle
  src/main/
    AndroidManifest.xml
    java/com/example/personaleventplanner/
      MainActivity.java
      adapter/EventAdapter.java
      data/AppDatabase.java
      data/Event.java
      data/EventDao.java
      ui/AddEventFragment.java
      ui/EditEventFragment.java
      ui/EventListFragment.java
    res/
      layout/
      menu/
      navigation/
      values/
      xml/
build.gradle
gradle.properties
settings.gradle
```

## How the App Works

1. `MainActivity` loads the navigation graph and shows the bottom navigation bar.
2. `EventListFragment` observes Room data using `LiveData`, so the list refreshes automatically after add, edit, or delete.
3. `AddEventFragment` lets the user enter event details and save a new event.
4. `EditEventFragment` loads an existing event by ID, pre-fills the form, and lets the user update or delete it.
5. Room stores events locally on the device, so data stays available after app restarts.

## Presentation Walkthrough

1. Open the app and explain that it uses a **single activity** with **fragments**.
2. Show the **bottom navigation bar** and switch between the Event List and Add Event screens.
3. Add a new event using the form, including date and time pickers.
4. Point out the **validation rules**:
   - title cannot be empty
   - date/time must be selected
   - past date/time is not allowed
5. Save the event and show that it appears automatically in the list.
6. Edit the event by tapping the item or pressing the edit button.
7. Delete the event and show the automatic refresh plus user feedback.
8. Mention that Room keeps the data even after the app closes.

## Running the Project

1. Open the project in Android Studio.
2. Let Gradle sync the project dependencies.
3. Run the app on an emulator or Android device.

## Notes

- The project is intentionally beginner-friendly and avoids unnecessary enterprise complexity.
- The code includes comments in important areas to help with class presentation and explanation.
