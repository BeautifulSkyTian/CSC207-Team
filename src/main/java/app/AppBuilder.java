package app;

import data_access.InMemoryActiveWorkoutStore;
import data_access.JsonLogEntryDataAccessObject;
import data_access.JsonTemplateDataAccessObject;
import data_access.SearchExercise.ExternalExerciseApiGateway;
import interface_adapter.ViewManagerModel;
import interface_adapter.cancel_workout.CancelWorkoutController;
import interface_adapter.create_template.TemplateEditorState;
import interface_adapter.create_template.TemplateEditorViewModel;
import interface_adapter.edit_template_draft.EditTemplateDraftController;
import interface_adapter.edit_template_draft.EditTemplateDraftPresenter;
import interface_adapter.edit_workout.EditWorkoutController;
import interface_adapter.edit_workout.EditWorkoutPresenter;
import interface_adapter.export_template.ExportTemplateController;
import interface_adapter.export_template.ExportTemplatePresenter;
import interface_adapter.finish_workout.FinishWorkoutController;
import interface_adapter.home.HomeState;
import interface_adapter.home.HomeViewModel;
import interface_adapter.import_template.ImportTemplateController;
import interface_adapter.import_template.ImportTemplatePresenter;
import interface_adapter.load_templates.LoadTemplatesController;
import interface_adapter.load_templates.LoadTemplatesPresenter;
import interface_adapter.save_template.SaveTemplateController;
import interface_adapter.save_template.SaveTemplatePresenter;
import interface_adapter.search_exercise.SearchExerciseController;
import interface_adapter.search_exercise.SearchExercisePresenter;
import interface_adapter.search_exercise.SearchExerciseViewModel;
import interface_adapter.start_workout.StartWorkoutController;
import interface_adapter.start_workout.StartWorkoutPresenter;
import interface_adapter.view_history.HistoryViewModel;
import interface_adapter.view_history.ViewHistoryController;
import interface_adapter.view_history.ViewHistoryPresenter;
import interface_adapter.workout.EndWorkoutPresenter;
import interface_adapter.workout.WorkoutViewModel;
import use_case.ActiveWorkoutStore;
import use_case.LogEntryDataAccessInterface;
import use_case.TemplateDataAccessInterface;
import use_case.cancel_workout.CancelWorkoutInteractor;
import use_case.edit_template_draft.EditTemplateDraftInteractor;
import use_case.edit_workout.EditWorkoutInteractor;
import use_case.export_template.ExportTemplateInteractor;
import use_case.finish_workout.FinishWorkoutInteractor;
import use_case.import_template.ImportTemplateInteractor;
import use_case.load_templates.LoadTemplatesInteractor;
import use_case.save_template.SaveTemplateInteractor;
import use_case.search_exercise.SearchExerciseInputBoundary;
import use_case.search_exercise.SearchExerciseInteractor;
import use_case.search_exercise.SearchExerciseOutputBoundary;
import use_case.start_workout.StartWorkoutInteractor;
import use_case.view_history.ViewHistoryInteractor;
import view.CreateTemplateView;
import view.HistoryView;
import view.HomeView;
import view.SearchExerciseView;
import view.ViewManager;
import view.WorkoutView;

import java.awt.CardLayout;
import java.awt.Dimension;
import java.time.Clock;
import java.util.List;
import java.util.logging.Level;
import java.util.logging.Logger;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.WindowConstants;

/**
 * Creates and wires every view, view model, controller, presenter, interactor and data access object.
 *
 * <p>Call the add methods in order, then {@link #build()}:
 * <pre>
 * new AppBuilder()
 *         .addHomeView()
 *         .addLoadTemplatesUseCase()
 *         ...
 *         .build();
 * </pre>
 * The use case methods need the home view, so {@link #addHomeView()} must come first.
 */
public class AppBuilder {

    private static final String WINDOW_TITLE = "Workout Tracker";
    private static final int WINDOW_WIDTH = 480;
    private static final int WINDOW_HEIGHT = 600;

    private final CardLayout cardLayout = new CardLayout();
    private final JPanel cardPanel = new JPanel(cardLayout);
    private final ViewManagerModel viewManagerModel = new ViewManagerModel();
    private final TemplateEditorViewModel templateEditorViewModel = new TemplateEditorViewModel();
    private final TemplateDataAccessInterface templates = new JsonTemplateDataAccessObject();
    private final ExternalExerciseApiGateway exerciseGateway = new ExternalExerciseApiGateway();

    private final LogEntryDataAccessInterface history = new JsonLogEntryDataAccessObject();
    private final ActiveWorkoutStore activeWorkout = new InMemoryActiveWorkoutStore();

    private HomeViewModel homeViewModel;
    private HomeView homeView;
    private List<String> bodyParts = List.of();
    private List<String> targetMuscles = List.of();
    private List<String> equipment = List.of();

    /** Creates a builder whose window shows the view named by its view manager model. */
    public AppBuilder() {
        new ViewManager(cardPanel, cardLayout, viewManagerModel);
    }

    /**
     * Adds the home screen.
     *
     * @return this builder
     */
    public AppBuilder addHomeView() {
        homeViewModel = new HomeViewModel();
        homeView = new HomeView(homeViewModel);
        cardPanel.add(homeView, homeView.getViewName());
        return this;
    }

    /**
     * Adds the load templates use case, used to fill the home screen's list.
     *
     * @return this builder
     */
    public AppBuilder addLoadTemplatesUseCase() {
        LoadTemplatesPresenter presenter =
                new LoadTemplatesPresenter(homeViewModel, templateEditorViewModel, viewManagerModel);
        LoadTemplatesInteractor interactor = new LoadTemplatesInteractor(templates, presenter);
        homeView.setLoadTemplatesController(new LoadTemplatesController(interactor));
        return this;
    }

    /** Adds the shared template editor and wires it to the home screen. */
    public AppBuilder addTemplateEditor() {
        EditTemplateDraftPresenter editPresenter = new EditTemplateDraftPresenter(templateEditorViewModel);
        EditTemplateDraftController editController = new EditTemplateDraftController(
                new EditTemplateDraftInteractor(editPresenter), templateEditorViewModel);
        SaveTemplatePresenter savePresenter = new SaveTemplatePresenter(templateEditorViewModel);
        SaveTemplateController saveController = new SaveTemplateController(
                new SaveTemplateInteractor(templates, savePresenter), templateEditorViewModel);
        CreateTemplateView editor = new CreateTemplateView(
                templateEditorViewModel, editController, saveController,
                this::createExerciseSearchView,
                () -> showView(homeView.getViewName()));
        cardPanel.add(editor, editor.getViewName());

        homeView.setAddTemplateAction(() -> {
            templateEditorViewModel.startNewDraft();
            showView(editor.getViewName());
        });
        templateEditorViewModel.addPropertyChangeListener(event -> {
            TemplateEditorState state = (TemplateEditorState) event.getNewValue();
            if (state.getMessage() != null) {
                HomeState homeState = homeViewModel.getState();
                homeState.setSelectedTemplateName(state.getDraft().getTemplateName());
                homeState.setMessage(state.getMessage());
                homeView.loadTemplates();
                showView(homeView.getViewName());
            }
        });
        return this;
    }

    /**
     * Adds the start workout use case, run by the Start Workout button.
     *
     * @return this builder
     */
    public AppBuilder addStartWorkoutUseCase() {
        WorkoutViewModel workoutViewModel = new WorkoutViewModel();
        EditWorkoutPresenter editPresenter = new EditWorkoutPresenter(workoutViewModel);
        EditWorkoutController editController =
                new EditWorkoutController(new EditWorkoutInteractor(activeWorkout, editPresenter));
        WorkoutView workoutView = new WorkoutView(workoutViewModel, editController,
                () -> new ExternalExerciseApiGateway().searchExercises(null, null, null, null));
        EndWorkoutPresenter endPresenter = new EndWorkoutPresenter(workoutViewModel, homeViewModel, viewManagerModel);
        workoutView.setWorkoutActions(
                new FinishWorkoutController(new FinishWorkoutInteractor(
                        activeWorkout, history, endPresenter, Clock.systemDefaultZone())),
                new CancelWorkoutController(new CancelWorkoutInteractor(activeWorkout, endPresenter)));
        cardPanel.add(workoutView, workoutView.getViewName());

        StartWorkoutPresenter presenter =
                new StartWorkoutPresenter(workoutViewModel, homeViewModel, viewManagerModel);
        StartWorkoutInteractor interactor = new StartWorkoutInteractor(templates, activeWorkout, presenter);
        homeView.setStartWorkoutController(new StartWorkoutController(interactor));
        return this;
    }

    /**
     * Adds the view history use case, run by the History button.
     *
     * @return this builder
     */
    public AppBuilder addViewHistoryUseCase() {
        HistoryViewModel historyModel = new HistoryViewModel();
        HistoryView historyView = new HistoryView(historyModel, () -> showView(homeView.getViewName()));
        cardPanel.add(historyView, historyModel.getViewName());
        ViewHistoryPresenter presenter = new ViewHistoryPresenter(historyModel, viewManagerModel);
        homeView.setViewHistoryController(new ViewHistoryController(new ViewHistoryInteractor(history, presenter)));
        return this;
    }

    /**
     * Adds the import template use case, run by the Import button.
     *
     * @return this builder
     */
    public AppBuilder addImportTemplateUseCase() {
        ImportTemplatePresenter presenter = new ImportTemplatePresenter(homeViewModel);
        ImportTemplateInteractor interactor = new ImportTemplateInteractor(templates, presenter);
        homeView.setImportTemplateController(new ImportTemplateController(interactor));
        return this;
    }

    /**
     * Adds the export template use case, run by the Export button.
     *
     * @return this builder
     */
    public AppBuilder addExportTemplateUseCase() {
        ExportTemplatePresenter presenter = new ExportTemplatePresenter(homeViewModel);
        ExportTemplateInteractor interactor = new ExportTemplateInteractor(templates, presenter);
        homeView.setExportTemplateController(new ExportTemplateController(interactor));
        return this;
    }

    /**
     * Builds the main window, opens it on the home screen and loads the saved templates.
     *
     * @return the main window, not yet visible
     */
    public JFrame build() {
        JFrame frame = new JFrame(WINDOW_TITLE);
        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.add(cardPanel);
        frame.setMinimumSize(new Dimension(WINDOW_WIDTH, WINDOW_HEIGHT));
        frame.pack();
        frame.setLocationRelativeTo(null);

        showView(homeView.getViewName());
        homeView.loadTemplates();

        return frame;
    }

    private void showView(String name) {
        viewManagerModel.setState(name);
        viewManagerModel.firePropertyChange();
    }

    /**
     * Adds the search exercise use case and wires its view to the home screen.
     *
     * @return this builder
     */
    public AppBuilder addSearchExerciseUseCase() {
        try {
            bodyParts = exerciseGateway.fetchAllBodyParts();
            targetMuscles = exerciseGateway.fetchAllMuscles();
            equipment = exerciseGateway.fetchAllEquipments();
        } catch (RuntimeException exception) {
            Logger.getLogger(AppBuilder.class.getName()).log(Level.WARNING,
                    "Could not load the ExerciseDB filter options.", exception);
        }

        SearchExerciseView searchView = createExerciseSearchView();
        String searchViewName = "search exercise";
        cardPanel.add(searchView, searchViewName);

        homeView.setSearchExercisesAction(() -> showView(searchViewName));
        searchView.setBackAction("Home", () -> showView(homeView.getViewName()));
        return this;
    }

    private SearchExerciseView createExerciseSearchView() {
        SearchExerciseViewModel searchViewModel = new SearchExerciseViewModel();
        SearchExerciseOutputBoundary presenter = new SearchExercisePresenter(searchViewModel);
        SearchExerciseInputBoundary interactor = new SearchExerciseInteractor(exerciseGateway, presenter);
        SearchExerciseController controller = new SearchExerciseController(interactor);
        return new SearchExerciseView(controller, searchViewModel, bodyParts, targetMuscles, equipment);
    }
}
