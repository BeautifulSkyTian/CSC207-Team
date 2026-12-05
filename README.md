# frutiger aero yams OW Workouts

## Presentation Slides
https://docs.google.com/presentation/d/1PfHpY-GdFN4som-JaBkBKmR8bXiEmZqRPvCixIYHyf0/edit?usp=sharing

## Team Information
### Team Members
- Terry Zhu
- William Li
- Tian Qi
- Denise Ma

## Project Description
### Domain: Fitness and Health Technology
A Java Swing desktop app for finding exercises and building workouts. Users search the ExerciseDB catalogue by name, body part, target muscle or equipment, or enter their own custom exercises. They then save workout templates. Each exercise in a template is measured either as weight × reps or as time × distance. Templates can be imported and exported as JSON so they can be shared, and a workout session can be started from a template and logged.

## User Stories
- **As a new gymgoer**, I want to discover new exercises by muscle group or equipment so that I can more easily target the muscle I want to train.
- **As an injured gymgoer**, I want to cross reference my form against a reputable database so that I can safely perform exercises without worsening my injury.
- **As an athlete**, I want to track my working weights over time so I can make sure I'm on the path to reaching sport-specific goals.
- **As a fitness trainer**, I want to easily share a customized workout plan with a client so that I can send updated weekly routines in bulk without spending time manually texting/emailing them.

### Workout templates (Tianqi)
- As a gymgoer, I want to put my exercises and sets into a named workout template so I can reuse my routine at future gym sessions.
- As a gymgoer with a saved routine, I want to adjust its exercises and target measurements before my next workout so I can keep my plan up to date.

## Use Cases

| Use case | Owner | Package(s) | Status |
|---|---|---|---|
| Search exercises (query ExerciseDB) | Terry | `use_case.search_exercise`, `interface_adapter.search_exercise` | Implemented |
| Create / edit a template draft | Tianqi | `use_case.edit_template_draft`, `interface_adapter.edit_template_draft` | Implemented |
| Save a template | Tianqi | `use_case.save_template`, `interface_adapter.save_template` | Implemented |
| Load saved templates | Tianqi | `use_case.load_templates`, `interface_adapter.load_templates` | Implemented |
| Import / export a template as JSON | William | `use_case.import_template`, `use_case.export_template` | Implemented |
| Use a template during a workout & save to log | Denise | `use_case.start_workout`, `use_case.view_history` | In progress: entities done; controllers still `TODO` |

### Create, edit, and save a workout template (Tianqi)
The user prepares a routine from the home screen before starting a workout.

1. Choose **Add Template** to start a new draft, or choose **Edit** beside a saved template to open a draft with its current exercises and sets.
2. Name the template and choose **Add Exercise**. Search by name or filter, open an exercise to see its preview and instructions, then choose **Add to Template**. Use **Add Custom Exercise** to enter your own exercise name.
3. Choose **Weight and reps** or **Time and distance** for each exercise. Use **Add Set** to enter the target values. Remove exercises or sets as needed.
4. Choose **Save Template**. The app validates the draft, saves it locally and returns to the refreshed template list. An edited template keeps its ID, even if it is renamed.

If the draft has no name, no exercises, invalid measurement input, or a name used by a different template, the editor shows an error and keeps the draft open. **Cancel** returns home without saving the draft.

![New Template editor showing two weight-and-rep sets for Dumbbell Squat and one time-and-distance set for Treadmill Run](docs/images/template-editor.png)

### Import / export a template (William)
On the home screen, **Export** writes the selected template to a `.json` file the user chooses, and **Import** reads one back in. An imported template must pass the same name and exercise checks as a saved one (see [Template validation](#template-validation-specification-pattern)), Import also refuses a template whose ID or name is already saved.

## MVP

| Team Member | MVP Use Case |
|---|---|
| Terry | Database |
| Denise | Use exercise template during workout & save to log |
| Tianqi | Create, edit, and save workout templates from the home screen |
| William | Import/export template as JSON |

---
## Entities
### Exercise
An immutable exercise, created with `Exercise.ExerciseBuilder`. It is either an exercise from the ExerciseDB catalogue or a custom exercise entered in the editor. Catalogue exercises can include target muscles, equipment, body parts, a video/GIF URL and instructions. Custom exercises have only a name and an ID of the form `custom-<UUID>`.

### MeasurementType
Either `WEIGHT_REPS` or `TIME_DISTANCE`, chosen per exercise group. Calling a set operation that belongs to the other type throws an exception.

### ExerciseSetGroup
One exercise occurrence within a template, with a `MeasurementType`. Each set has either a weight (double) and rep count (int), or a time (int) and distance (double). Sets can be added, removed or edited with the matching methods. The two lists of the active type always have the same length, and the other two lists stay empty. The copy constructor copies the type and all set values, so changing a copy does not affect the original.

### Template
A reusable workout plan with a stable string `templateId`, an editable name and an ordered list of `ExerciseSetGroup`s. New templates get a UUID, and loading an existing template keeps its ID. Renaming a template does not change its ID.

### OngoingWorkout
A workout session started from a `Template`. It records a session ID, the template's ID and name, and a start time. It keeps its own copy of each template group as a `SessionExerciseGroup`, so the saved template is never changed. Sets can be marked complete or incomplete until `markFinished()` is called. After that the session is read-only. `getCompletedExercises()` returns `LogExerciseSet`s for the completed sets only, and groups with no completed sets are left out.

### SessionExerciseGroup
One exercise group inside an `OngoingWorkout`. It holds the prescribed sets plus a completion flag for each set (all incomplete at first), and turns the completed sets into a `LogExerciseSet` for either measurement type.

### LogEntry
An immutable record of a finished workout: the template name, the date and time (`LocalDateTime`), and a list of `LogExerciseSet`s.

### LogExerciseSet
An immutable record of the sets performed for one exercise: the exercise ID and name, the `MeasurementType`, and the weights/reps or times/distances. The constructor rejects lists of mismatched length and values for the wrong type. The older three-argument constructor still creates weight/rep records.

### FilterCriteria
The optional exercise search filters: name, body part, target muscle and equipment. Null or empty filters are not sent to ExerciseDB.

### Template editor draft data (use-case layer)
Template creation uses the same `entities.Template`, `entities.ExerciseSetGroup` and `entities.Exercise` as import/export. The data-access interface still looks templates up by name, and their IDs are preserved.

The editor stores unfinished input in `WorkoutTemplateDraft`, `DraftExerciseGroup` and `DraftSet`. Each row keeps its measurement type and the text the user enters for its sets. Every row has its own ID, so adding the same exercise twice still lets the user edit each row separately. Each edit creates a new draft and keeps the saved template's ID.

`EditTemplateDraftController` passes each editor action to `EditTemplateDraftInteractor`. The presenter updates `TemplateEditorViewModel`, and the view refreshes.

`SaveTemplateInteractor` first checks the draft against `TemplateSpecifications.READY_TO_SAVE`. It then parses the values for each set's measurement type and converts the draft into a `Template`. Before writing through `TemplateDataAccessInterface`, it refuses a name already used by a different template. Success is reported only after the JSON file has been written.

### Template validation (Specification pattern)
`use_case.template_validation` holds the template rules shared by the save and import use cases.

- `TemplateSpecification.getError(name, exerciseCount)` returns an error message when a rule fails, or `null` when it passes.
- `HasName` and `HasExercise` implement `TemplateSpecification`. `AndSpecification` also implements it and runs the second rule only when the first passes.
- `TemplateSpecifications.READY_TO_SAVE` uses `AndSpecification` to check for a name first and then for at least one exercise.

### Persistence
Templates are stored in `userdata/templates.json` and workout logs in `userdata/logs.json`. Files are replaced atomically on write. Template JSON stores `templateId`, `measurementType` and all four measurement lists. Older files without IDs or measurement types load as weight/rep templates, with fallback IDs derived from their unique names. The new fields are written the next time the template is saved, and loading alone never rewrites the file. Saving a renamed template uses its ID to remove the entry under its old name. Older log records without a measurement type load as `WEIGHT_REPS`.

---
## API Usage
**ExerciseDB V1** (open-source edition)

**Base URL:** `https://oss.exercisedb.dev/api/v1` (no API key required)

**How it is used in the program:** `data_access.SearchExercise.ExternalExerciseApiGateway` calls the API with Java's `HttpClient` and maps the JSON responses to `Exercise` entities with Jackson. It implements both `SearchExerciseDataAccessInterface` and `ExerciseFilterOptionsDataAccessInterface`.

| Endpoint | Used for |
|---|---|
| `GET /exercises?limit=50&name=…&bodyParts=…&targetMuscles=…&equipments=…&after=…` | Filtered exercise search from the home screen and template picker. The API applies the filters, and the gateway follows `nextCursor` pages until it has about 50 results |
| `GET /exercises/{id}` | Loading an exercise's full details (returns `null` on 404) |
| `GET /bodyparts`, `GET /muscles`, `GET /equipments` | Filling the search filter dropdowns |

Requests time out after 10 s (connect) / 15 s (request) and run off the Swing event dispatch thread. Failed requests raise errors instead of silently returning empty results.

---
## Design Diagrams
### UML Class Diagram

```plantuml
@startuml

class Template
Template : String templateId
Template : String templateName
Template : List<ExerciseSetGroup> groups
Template : getTemplateId() String

class ExerciseSetGroup
ExerciseSetGroup : Exercise exercise
ExerciseSetGroup : MeasurementType measurementType
ExerciseSetGroup : int setCount
ExerciseSetGroup : List<Double> weights
ExerciseSetGroup : List<Integer> reps
ExerciseSetGroup : List<Integer> times
ExerciseSetGroup : List<Double> distances
ExerciseSetGroup : ExerciseSetGroup(Exercise, MeasurementType)
ExerciseSetGroup : ExerciseSetGroup(ExerciseSetGroup)
ExerciseSetGroup : addWeightRepSet(double, int) void
ExerciseSetGroup : addTimeDistanceSet(int, double) void
ExerciseSetGroup : removeSet(int) void
ExerciseSetGroup : setWeight(int, double) void
ExerciseSetGroup : setReps(int, int) void
ExerciseSetGroup : setTime(int, int) void
ExerciseSetGroup : setDistance(int, double) void
ExerciseSetGroup : getMeasurementType() MeasurementType
ExerciseSetGroup : getTimes() List<Integer>
ExerciseSetGroup : getDistances() List<Double>

enum MeasurementType {
  WEIGHT_REPS
  TIME_DISTANCE
}

class Exercise
Exercise : -String id
Exercise : -String name
Exercise : -List<String> targetMuscles
Exercise : -List<String> equipments
Exercise : -List<String> bodyParts
Exercise : -String videoUrl
Exercise : -List<String> instructions
Exercise : -Exercise(Builder builder)
Exercise : +getId() String
Exercise : +getName() String
Exercise : +getTargetMuscles() List<String>
Exercise : +getEquipments() List<String>
Exercise : +getBodyParts() List<String>
Exercise : +getVideoUrl() String
Exercise : +getInstructions() List<String>

class ExerciseBuilder
ExerciseBuilder : +id(String id) Builder
ExerciseBuilder : +name(String name) Builder
ExerciseBuilder : +targetMuscles(List<String> targetMuscles) Builder
ExerciseBuilder : +equipments(List<String> equipments) Builder
ExerciseBuilder : +bodyParts(List<String> bodyParts) Builder
ExerciseBuilder : +videoUrl(String videoUrl) Builder
ExerciseBuilder : +instructions(List<String> instructions) Builder
ExerciseBuilder : +build() Exercise

class OngoingWorkout
OngoingWorkout : -String sessionId
OngoingWorkout : -String templateId
OngoingWorkout : -String templateName
OngoingWorkout : -LocalDateTime startTime
OngoingWorkout : -List<SessionExerciseGroup> groups
OngoingWorkout : -boolean finished
OngoingWorkout : +OngoingWorkout(String, Template)
OngoingWorkout : +getGroup(int) SessionExerciseGroup
OngoingWorkout : +setCompleted(int, int, boolean) void
OngoingWorkout : +isCompleted(int, int) boolean
OngoingWorkout : +getCompletedSetCount() int
OngoingWorkout : +getCompletedExercises() List<LogExerciseSet>
OngoingWorkout : +markFinished() void

class SessionExerciseGroup
SessionExerciseGroup : -ExerciseSetGroup prescribedGroup
SessionExerciseGroup : -List<Boolean> completedSets
SessionExerciseGroup : +setCompleted(int, boolean) void
SessionExerciseGroup : +isCompleted(int) boolean
SessionExerciseGroup : +getCompletedSetCount() int
SessionExerciseGroup : +getCompletedLogExercise() LogExerciseSet

class LogEntry
LogEntry : String templateName
LogEntry : LocalDateTime time
LogEntry : List<LogExerciseSet> exercises

class LogExerciseSet
LogExerciseSet : String exerciseId
LogExerciseSet : String exerciseName
LogExerciseSet : MeasurementType measurementType
LogExerciseSet : List<Double> weights
LogExerciseSet : List<Integer> reps
LogExerciseSet : List<Integer> times
LogExerciseSet : List<Double> distances

class FilterCriteria
FilterCriteria : String nameQuery
FilterCriteria : String bodyPart
FilterCriteria : String targetMuscle
FilterCriteria : String equipment

interface TemplateSpecification
TemplateSpecification : +getError(String name, int exerciseCount) String

class TemplateSpecifications <<final>>
TemplateSpecifications : +READY_TO_SAVE TemplateSpecification
class "TemplateSpecifications.HasName" as HasName
class "TemplateSpecifications.HasExercise" as HasExercise
class "TemplateSpecifications.AndSpecification" as AndSpecification

interface TemplateDataAccessInterface
class JsonTemplateDataAccessObject
interface LogEntryDataAccessInterface
interface SearchExerciseDataAccessInterface
interface ExerciseFilterOptionsDataAccessInterface

Exercise +-- ExerciseBuilder
ExerciseBuilder ..> Exercise : builds
Template "1" *-- "0..*" ExerciseSetGroup
ExerciseSetGroup --> Exercise
ExerciseSetGroup --> MeasurementType
OngoingWorkout ..> Template : created from
OngoingWorkout --* SessionExerciseGroup
SessionExerciseGroup --> ExerciseSetGroup : copy of
SessionExerciseGroup ..> LogExerciseSet : creates
LogEntry --* LogExerciseSet
LogExerciseSet --> MeasurementType
TemplateSpecifications ..> AndSpecification : creates
HasName ..|> TemplateSpecification
HasExercise ..|> TemplateSpecification
AndSpecification ..|> TemplateSpecification
AndSpecification --> "2" TemplateSpecification : combines
JsonTemplateDataAccessObject ..|> TemplateDataAccessInterface
TemplateDataAccessInterface ..> Template : saves and loads

@enduml
```

#### Template editor draft model
The diagram shows the editor state and the draft classes used while a template is being prepared. `Template`, `ExerciseSetGroup`, `Exercise` and `MeasurementType` are the shared types shown above.

```mermaid
classDiagram
    direction TB
    class TemplateEditorViewModel {
        +startNewDraft()
        +startEditing(Template template)
        +updateState(TemplateEditorState state)
    }
    class TemplateEditorState {
        -WorkoutTemplateDraft draft
        -String message
        -String error
    }
    class WorkoutTemplateDraft {
        -String templateId
        -String templateName
        -List~DraftExerciseGroup~ groups
        +fromTemplate(Template template) WorkoutTemplateDraft$
    }
    class DraftExerciseGroup {
        -UUID rowId
        -Exercise exercise
        -MeasurementType measurementType
        -List~DraftSet~ sets
    }
    class DraftSet {
        -String weightText
        -String repsText
        -String timeText
        -String distanceText
    }
    TemplateEditorViewModel --> TemplateEditorState : holds
    TemplateEditorState --> WorkoutTemplateDraft : holds
    WorkoutTemplateDraft --> "0..*" DraftExerciseGroup : contains
    DraftExerciseGroup --> "0..*" DraftSet : contains
    WorkoutTemplateDraft ..> Template : initializes from
    DraftExerciseGroup ..> ExerciseSetGroup : initializes from
    DraftExerciseGroup --> Exercise : references
    DraftExerciseGroup --> MeasurementType : uses
```

### Sequence Diagrams
#### Save a new or existing workout template
The sequence diagram follows one Save request in call order. The controller and interactor depend only on the input, output and data-access interfaces, and `AppBuilder` wires in the concrete classes.

```mermaid
sequenceDiagram
    participant C as SaveTemplateController
    participant I as SaveTemplateInteractor
    participant S as TemplateSpecifications
    participant D as JsonTemplateDataAccessObject
    participant P as SaveTemplatePresenter
    participant V as TemplateEditorViewModel

    Note over C: CreateTemplateView calls execute when the user clicks Save Template
    C->>V: Read the current editor draft
    V-->>C: WorkoutTemplateDraft
    C->>I: execute(SaveTemplateInputData)
    I->>S: READY_TO_SAVE.getError(name, exerciseCount)
    S-->>I: Error message or null
    alt Name or exercises missing
        I->>P: presentFailure(message)
        P->>V: Publish the current draft and error
    else Passes rules
        I->>I: Parse set values and build Template
        alt Set values are invalid
            I->>P: presentFailure(message)
            P->>V: Publish the current draft and error
        else Template built
            I->>D: get(templateName)
            D-->>I: Existing template or null
            alt Name belongs to another template
                I->>P: presentFailure(message)
                P->>V: Publish the current draft and error
            else Name is available or belongs to this template
                I->>D: save(template)
                alt Write succeeds
                    D-->>I: Save completes
                    I->>P: presentSuccess(SaveTemplateOutputData)
                    P->>V: Publish the saved ID, name and success message
                    Note over V: The app refreshes the home list and returns to it
                else Write fails
                    D-->>I: UncheckedIOException
                    I->>P: presentFailure(message)
                    P->>V: Publish the current draft and error
                end
            end
        end
    end
```

---
## How to Run
**Requirements:** JDK 11 or newer (`pom.xml` targets 11; built and tested with JDK 17), Maven, and an internet connection (needed for ExerciseDB).

1. Open the repository in IntelliJ IDEA and load `pom.xml` as a Maven project. Maven downloads the dependencies (`org.json`, Jackson, JUnit 5).
2. Run `app.Main` from `src/main/java/app/Main.java`. Use the repository root as the working directory so the app can find `userdata/templates.json`.
3. The window opens on the home screen, where you can:
   - **Add Template**: name the template, add catalogue or custom exercises, choose weight/reps or time/distance for each, and add sets.
   - **Edit / Delete** a saved template.
   - **Import / Export** a template as a `.json` file.
   - **Start Workout / History**: buttons are present; their use cases are still being implemented.

`app.test` is a temporary launcher for trying the standalone exercise search view.

**Tests:** `mvn test` runs the JUnit tests in `src/test/java`. Checkstyle (Google style) runs during Maven's `validate` phase.

---
## Notes
See [specification.md](specification.md) for the package layout.
