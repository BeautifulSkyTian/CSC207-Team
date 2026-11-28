# Team Project

Please keep this up-to-date with information about your project throughout the term.

The readme should include information such as:
- a summary of what your application is all about
- a list of the user stories, along with who is responsible for each one
- information about the API(s) that your project uses 
- screenshots or animations demonstrating current functionality

By keeping this README up-to-date,
your team will find it easier to prepare for the final presentation
at the end of the term.

# frutiger aero yams OW Workouts

## Team Information
### Team Members
- Terry Zhu
- William Li
- Tian Qi
- Denise Ma

## Project Description
### Domain: Fitness and Health Technology
An app that allows a user to search for exercises and create workouts.

## User Stories
### As a new gymgoer, I want to discover new exercises by muscle group or equipment so that I can more easily target the muscle I want to train.
### As an injured gymgoer, I want to cross reference my form against a reputable database so that I can safely perform exercises without worsening my injury.
### As an athlete, I want to track my working weights over time so I can make sure I’m on the path to reaching sport-specific goals.
### As a fitness trainer, I want to easily share a customized workout plan with a client so that I can send updated weekly routines in bulk without spending time manually texting/emailing them.

### Workout templates (Tianqi)

- As a gymgoer, I want to put my exercises and sets into a named workout template so I can reuse my routine at future gym sessions.
- As a gymgoer with a saved routine, I want to adjust its exercises and target measurements before my next workout so I can keep my plan up to date.

## Use Cases
### Query database for exercises
### Import / export exercise template
### Use exercise template during a workout
### Log exercises completed during a workout

### Create, edit, and save a workout template (Tianqi)

The user prepares a routine from the home screen before starting a workout.

1. Choose **Add Template** to start a new draft, or choose **Edit** beside a saved template to open a draft with its current exercises and sets.
2. Name the template and add exercises from the exercise picker or enter custom exercise names.
3. Choose **Weight and reps** or **Time and distance** for each exercise. Use **Add Set** to enter the target values. Remove exercises or sets as needed.
4. Choose **Save Template**. The app validates the draft, saves it locally, and returns to the refreshed template list. An edited template keeps its ID, including when it is renamed.

If the draft has a missing name, no exercises, invalid measurement input, or a name used by a different template, the editor shows an error and keeps the draft open. **Cancel** returns home without saving the draft.

![New Template editor showing two weight-and-rep sets for Dumbbell Squat and one time-and-distance set for Treadmill Run](docs/images/template-editor.png)

## MVP

| Team Member | MVP Use Case|
|---------------------|---------------------|
| Terry | Database |
| Denise | Use exercise template during workout & save to log |
| Tianqi | Create, edit, and save workout templates from the home screen |
| William | Import/export template as JSON |

---
## Entities
### Exercise
An immutable exercise from the ExerciseDB catalog or a custom exercise entered in the editor. Catalog exercises can include target muscles, equipment, body parts, a video URL, and instructions. Custom exercises have an ID and name.

### ExerciseSetGroup
One exercise occurrence within a template, with a `MeasurementType` of `WEIGHT_REPS` or `TIME_DISTANCE`. Each set has either a weight and rep count, or an integer time and double distance. Sets can be added, removed or edited through the matching methods. The active measurement lists remain aligned; unused lists are empty. The copy constructor copies both the type and set values so changes to a copied group do not affect the original.

### Template
A reusable workout plan with a stable string `templateId`, an editable name, and an ordered list of `ExerciseSetGroup`s. New templates receive UUID strings; loading an existing template preserves its ID. Renaming a template does not change its identity.

### MeasurementType
The shared enumeration `WEIGHT_REPS` or `TIME_DISTANCE`, chosen per exercise group. Operations for the wrong measurement type are rejected. Measurement units and numeric ranges still need team agreement.

### OngoingWorkout (Planned for removal)
A workout in progress, started from a `Template` at a recorded start time. It works on copies of the template's groups and tracks whether each set is completed. Sets can be added, removed or updated mid-workout. `toLogEntry()` turns the workout into a `LogEntry` that keeps only the completed sets.

### LogEntry
An immutable record of a finished workout: the template name, the date and time (`LocalDateTime`), and a list of `LogExerciseSet`s.

### LogExerciseSet
An immutable record of the sets actually performed for one exercise: the exercise name and matching lists of weights and reps.

### FilterCriteria
Carries the optional exercise search filters for name, body part, target muscle and equipment. Empty criteria are skipped when querying ExerciseDB.

### Editor
(TBD)

### Template editor draft data (use-case layer)
Template creation shares `entities.Template`, `entities.ExerciseSetGroup`, and `entities.Exercise` with import/export. The current data-access interface continues to look templates up by name while preserving their stable IDs.

The editor keeps unfinished input in immutable `WorkoutTemplateDraft`, `DraftExerciseGroup`, and `DraftSet` snapshots under `use_case.edit_template_draft`. Each draft group records its measurement type, and draft sets hold weight, reps, time, and distance as text. Each exercise occurrence has a temporary row UUID so repeated exercises can be edited independently. `EditTemplateDraftInteractor` creates a new snapshot after each edit and preserves the template ID when editing an existing plan.

`EditTemplateDraftController` passes each editor action to `EditTemplateDraftInteractor`. Its presenter publishes the replacement draft through `TemplateEditorViewModel`, which the editor listens to for updates.

`SaveTemplateInteractor` checks the name and exercise list, parses the selected measurement pair for each set, and converts the draft into a shared `Template`. It checks for name collisions before writing through `TemplateDataAccessInterface`. The editor and JSON import/export share the `Template` model and local JSON DAO.

Template JSON preserves `templateId`, `measurementType`, and all four measurement lists. Older files without IDs or measurement types load as weight/rep templates with stable fallback IDs derived from their unique names; saving writes the new fields. Loading alone does not rewrite the file. Saving a renamed template removes its previous name entry using its ID.
---
## API Usage
**ExerciseDB**
**Documentation:** Link
**How it is used in the program:**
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
ExerciseBuilder : -String id
ExerciseBuilder : -String name
ExerciseBuilder : -List<String> targetMuscles
ExerciseBuilder : -List<String> equipments
ExerciseBuilder : -List<String> bodyParts
ExerciseBuilder : -String videoUrl
ExerciseBuilder : -List<String> instructions
ExerciseBuilder : +id(String id) Builder
ExerciseBuilder : +name(String name) Builder
ExerciseBuilder : +targetMuscles(List<String> targetMuscles) Builder
ExerciseBuilder : +equipments(List<String> equipments) Builder
ExerciseBuilder : +bodyParts(List<String> bodyParts) Builder
ExerciseBuilder : +videoUrl(String videoUrl) Builder
ExerciseBuilder : +instructions(List<String> instructions) Builder
ExerciseBuilder : +build() Exercise

Exercise +-- ExerciseBuilder
ExerciseBuilder ..> Exercise


Template "1" *-- "0..*" ExerciseSetGroup
ExerciseSetGroup --> Exercise
ExerciseSetGroup --> MeasurementType
OngoingWorkout --* ExerciseSetGroup
OngoingWorkout ..> LogEntry : creates
LogEntry --* LogExerciseSet

class Editor

class OngoingWorkout <<planned removal>>
OngoingWorkout : String templateName
OngoingWorkout : LocalDateTime startTime
OngoingWorkout : List<ExerciseSetGroup> groups
OngoingWorkout : List<List<Boolean>> setCompleted
note right of OngoingWorkout : Planned removal: the workout\nwill live in WorkoutState instead.

class LogEntry
LogEntry : String templateName
LogEntry : LocalDateTime time
LogEntry : List<LogExerciseSet> exercises

class LogExerciseSet
LogExerciseSet : String exerciseName
LogExerciseSet : List<Double> weights
LogExerciseSet : List<Integer> reps

class FilterCriteria
FilterCriteria : String nameQuery
FilterCriteria : String bodyPart
FilterCriteria : String targetMuscle
FilterCriteria : String equipment


interface TemplateDataAccessInterface
class JsonTemplateDataAccessObject
JsonTemplateDataAccessObject ..|> TemplateDataAccessInterface
TemplateDataAccessInterface ..> Template : saves and loads
interface ExerciseAccess
interface LogEntryDataAccessInterface


@enduml
```

#### Template editor draft model

The diagram shows the editor state and the draft classes used while a template is being prepared. `Template`, `ExerciseSetGroup`, `Exercise`, and `MeasurementType` are the shared types shown above.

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
    TemplateEditorViewModel --> TemplateEditorState : publishes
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

The sequence diagram follows one Save request in call order. The controller and interactor use the input, output, and data-access interfaces. `AppBuilder` wires their concrete implementations.

```mermaid
sequenceDiagram
    participant C as SaveTemplateController
    participant I as SaveTemplateInteractor
    participant D as JsonTemplateDataAccessObject
    participant P as SaveTemplatePresenter
    participant V as TemplateEditorViewModel

    Note over C: CreateTemplateView calls execute when the user clicks Save Template
    C->>V: Read the current editor draft
    V-->>C: WorkoutTemplateDraft
    C->>I: execute(SaveTemplateInputData)
    I->>I: Validate draft and build Template
    alt Draft is invalid
        I->>P: presentFailure(message)
        P->>V: Publish the current draft and error
    else Draft is valid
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
                P->>V: Publish the saved ID, name, and success message
                Note over V: The app refreshes the home list and returns to it
            else Write fails
                D-->>I: UncheckedIOException
                I->>P: presentFailure(message)
                P->>V: Publish the current draft and error
            end
        end
    end
```
---
## How to Run

1. Open the repository in IntelliJ IDEA and load `pom.xml` as a Maven project. The app has been built and tested with JDK 17.
2. Run `app.Main` from `src/main/java/app/Main.java`. Use the repository root as the working directory so the app can find `userdata/templates.json`.
3. On the home screen, choose **Add Template** to create a routine or choose **Edit** beside a saved routine.
---
## Notes
See [specification.md](specification.md) for the package layout.
