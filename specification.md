# Specification

## Package layout

The code follows Clean Architecture. Each package belongs to one layer, and dependencies only point inward:

| Package | Layer |
|---|---|
| `entities` | Entities |
| `use_case` | Use cases (interactors, boundaries, input/output data, data access interfaces, shared validation rules) |
| `interface_adapter` | Interface adapters (controllers, presenters, view models) |
| `view`, `data_access`, `app` | Frameworks & drivers |

Entries marked `(stub)` exist but have no behaviour yet: an empty class, or methods whose bodies are still `TODO`. A folder marked `(stub)` means every file in it is a stub.

```
src/main/java/
├── app/
│   ├── Main.java                                 starts the app
│   ├── AppBuilder.java                           creates and wires every class below
│   └── test.java                                 temporary launcher for the standalone SearchExerciseView
│
├── view/
│   ├── ViewManager.java                          shows the active view's card in a CardLayout
│   ├── HomeView.java                             template list (Edit, Delete), Add Template, Start Workout, History, Import, Export
│   ├── CreateTemplateView.java                   shared editor for a new or existing template
│   ├── ExercisePicker.java                       choose a catalogue exercise or enter a custom exercise name
│   ├── SearchExerciseView.java                   exercise search with filters and GIF previews (only launched from app.test)
│   ├── TextChangeListener.java                   runs one action for every change to a text field
│   ├── VerticalScrollPanel.java                  keeps a scrolling form within the viewport's width
│   └── WrappingText.java                         read-only label-style text that wraps to the available width
│
├── interface_adapter/
│   ├── ViewModel.java                            base class: state + PropertyChangeSupport
│   ├── ViewManagerModel.java                     name of the active view
│   ├── home/
│   │   ├── HomeViewModel.java
│   │   └── HomeState.java
│   ├── create_template/
│   │   ├── TemplateEditorViewModel.java          shares the current draft between the edit and save use cases
│   │   └── TemplateEditorState.java              current draft plus the message or error to display
│   ├── edit_template_draft/
│   │   ├── EditTemplateDraftController.java
│   │   └── EditTemplateDraftPresenter.java
│   ├── save_template/
│   │   ├── SaveTemplateController.java
│   │   └── SaveTemplatePresenter.java
│   ├── load_templates/
│   │   ├── LoadTemplatesController.java          loads the home list; also deletes a template
│   │   └── LoadTemplatesPresenter.java
│   ├── import_template/
│   │   ├── ImportTemplateController.java
│   │   └── ImportTemplatePresenter.java
│   ├── export_template/
│   │   ├── ExportTemplateController.java
│   │   └── ExportTemplatePresenter.java
│   ├── search_exercise/
│   │   ├── SearchExerciseController.java
│   │   ├── SearchExercisePresenter.java
│   │   └── SearchExerciseViewModel.java
│   ├── workout/                                  (stub)
│   │   ├── WorkoutViewModel.java
│   │   └── WorkoutState.java                     the ongoing workout as plain values, no entities
│   ├── start_workout/                            (stub)
│   │   ├── StartWorkoutController.java
│   │   └── StartWorkoutPresenter.java
│   └── view_history/                             (stub)
│       ├── ViewHistoryController.java
│       └── ViewHistoryPresenter.java
│
├── use_case/
│   ├── TemplateDataAccessInterface.java          save, get, existsByName, getAll, delete, readFromFile, writeToFile
│   ├── LogEntryDataAccessInterface.java          save, getAll, getBetween, getByExerciseName, delete
│   ├── template_validation/
│   │   ├── TemplateSpecification.java            Specification pattern: defines the check each rule provides
│   │   └── TemplateSpecifications.java           implements and combines the rules for READY_TO_SAVE
│   ├── edit_template_draft/
│   │   ├── EditTemplateDraftInputBoundary.java
│   │   ├── EditTemplateDraftInteractor.java      returns a new draft snapshot after each edit
│   │   ├── EditTemplateDraftOutputBoundary.java
│   │   ├── WorkoutTemplateDraft.java             name, optional existing template ID, ordered draft groups
│   │   ├── DraftExerciseGroup.java               row UUID, shared Exercise, MeasurementType, ordered sets
│   │   └── DraftSet.java                         unfinished weight, reps, time, distance as text
│   ├── save_template/
│   │   ├── SaveTemplateInputBoundary.java
│   │   ├── SaveTemplateInputData.java
│   │   ├── SaveTemplateInteractor.java           validates a draft, builds a Template and saves it
│   │   ├── SaveTemplateOutputBoundary.java
│   │   └── SaveTemplateOutputData.java
│   ├── load_templates/
│   │   ├── LoadTemplatesInputBoundary.java
│   │   ├── LoadTemplatesInteractor.java
│   │   ├── LoadTemplatesOutputBoundary.java
│   │   └── LoadTemplatesOutputData.java
│   ├── import_template/
│   │   ├── ImportTemplateInputBoundary.java
│   │   ├── ImportTemplateInputData.java
│   │   ├── ImportTemplateInteractor.java         reads a JSON file, applies READY_TO_SAVE, rejects duplicate IDs/names
│   │   ├── ImportTemplateOutputBoundary.java
│   │   └── ImportTemplateOutputData.java
│   ├── export_template/
│   │   ├── ExportTemplateInputBoundary.java
│   │   ├── ExportTemplateInputData.java
│   │   ├── ExportTemplateInteractor.java
│   │   ├── ExportTemplateOutputBoundary.java
│   │   └── ExportTemplateOutputData.java
│   ├── search_exercise/
│   │   ├── SearchExerciseDataAccessInterface.java        filtered search and getExerciseById
│   │   ├── ExerciseFilterOptionsDataAccessInterface.java body part, muscle and equipment lists for the filters
│   │   ├── SearchExerciseInputBoundary.java
│   │   ├── SearchExerciseInputData.java
│   │   ├── SearchExerciseInteractor.java
│   │   ├── SearchExerciseOutputBoundary.java
│   │   └── SearchExerciseOutputData.java
│   ├── start_workout/                            (stub)
│   │   ├── StartWorkoutInputBoundary.java
│   │   ├── StartWorkoutInputData.java
│   │   ├── StartWorkoutInteractor.java
│   │   ├── StartWorkoutOutputBoundary.java
│   │   └── StartWorkoutOutputData.java
│   └── view_history/                             (stub)
│       ├── ViewHistoryInputBoundary.java
│       ├── ViewHistoryInteractor.java
│       ├── ViewHistoryOutputBoundary.java
│       └── ViewHistoryOutputData.java
│
├── data_access/
│   ├── JsonFiles.java                            shared atomic file-writing helper for the JSON DAOs
│   ├── JsonTemplateDataAccessObject.java         implements TemplateDataAccessInterface (userdata/templates.json)
│   ├── JsonLogEntryDataAccessObject.java         implements LogEntryDataAccessInterface (userdata/logs.json)
│   └── SearchExercise/
│       └── ExternalExerciseApiGateway.java       ExerciseDB V1 client; implements both search_exercise interfaces
│
└── entities/
    ├── Exercise.java                             immutable, built with Exercise.ExerciseBuilder
    ├── ExerciseSetGroup.java
    ├── MeasurementType.java                      WEIGHT_REPS or TIME_DISTANCE
    ├── Template.java
    ├── OngoingWorkout.java                       a workout session started from a Template
    ├── SessionExerciseGroup.java                 one group in a session, with per-set completion flags
    ├── LogEntry.java
    ├── LogExerciseSet.java
    └── FilterCriteria.java

src/test/java/
├── data_access/
│   ├── JsonTemplateDataAccessObjectTest.java
│   └── JsonLogEntryDataAccessObjectTest.java
├── entities/
│   ├── TemplateTest.java
│   └── ExerciseSetGroupTest.java
├── interface_adapter/create_template/
│   └── TemplateEditorFlowTest.java
└── use_case/
    ├── edit_template_draft/
    │   ├── DraftModelsTest.java
    │   └── EditTemplateDraftInteractorTest.java
    ├── import_template/
    │   └── ImportTemplateInteractorTest.java
    └── save_template/
        └── SaveTemplateInteractorTest.java
```

Not covered yet: the start workout and view history use cases, the workout and History views, and tests for search exercise, `OngoingWorkout` and `SessionExerciseGroup`.

## Templates

Template creation and import/export use the same `entities.Template` and
`entities.ExerciseSetGroup`; there is no separate template-creation model.
Templates have stable string IDs, and each group selects `WEIGHT_REPS` or
`TIME_DISTANCE`. Times are integers and distances are doubles. The two lists of
the active type have the same length, and the other two lists are empty. Each
group has one type, and operations for the other type fail. The one-argument
group constructor and `addSet` remain weight/rep aliases.

Exercises come from the ExerciseDB catalogue or are custom exercises typed in the
editor. A custom exercise has only a name and an ID of the form `custom-<UUID>`.

## Template drafts

Draft snapshots are use-case data that keep unfinished text for both measurement
pairs and record the group's type. New drafts have no template ID, and snapshots
of existing plans keep their ID. A draft row UUID identifies one exercise
occurrence within an editing session. Snapshotting copies set values and keeps
group order, so later changes to saved groups do not change the draft. Replacement
snapshots should keep an existing ID by using the three-argument
`WorkoutTemplateDraft` constructor.

## Validation

`use_case.template_validation` applies the Specification pattern. Each
`TemplateSpecification` returns an error message or `null` if the rule passes.
`HasName` and `HasExercise` implement the individual checks. `AndSpecification`
implements the same interface and checks both rules in order.
`TemplateSpecifications.READY_TO_SAVE` combines the two rules so save and import
can check them before writing the template.

`SaveTemplateInteractor` then parses each set's values and rejects a name used by
a different template. `ImportTemplateInteractor` rejects a file it cannot read or
parse, and a template whose ID or name is already saved.

## Persistence

Template JSON includes IDs and measurement types. Older weight/rep files remain
readable. Missing IDs are derived from their unique names until the next save
writes the ID explicitly. The DAO keeps its name-based lookup API and uses IDs to
replace the old name entry when a plan is renamed. Log records store exercise IDs,
measurement types, times and distances. Older records without a measurement type
load as `WEIGHT_REPS`.

## Workout sessions

`OngoingWorkout` copies each template group into a `SessionExerciseGroup`, so the
saved template is never changed. Sets can be marked complete or incomplete until
`markFinished()` is called. `getCompletedExercises()` returns `LogExerciseSet`s for
the completed sets only. The use case, presenter and view that will drive a session
are still stubs.
