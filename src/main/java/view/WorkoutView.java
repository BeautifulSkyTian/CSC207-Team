package view;

import entities.Exercise;
import entities.MeasurementType;
import interface_adapter.cancel_workout.CancelWorkoutController;
import interface_adapter.edit_workout.EditWorkoutController;
import interface_adapter.finish_workout.FinishWorkoutController;
import interface_adapter.workout.WorkoutState;
import interface_adapter.workout.WorkoutViewModel;

import java.awt.BasicStroke;
import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Component;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.Graphics;
import java.awt.Graphics2D;
import java.awt.GridLayout;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;
import javax.swing.BorderFactory;
import javax.swing.Box;
import javax.swing.BoxLayout;
import javax.swing.DefaultListCellRenderer;
import javax.swing.Icon;
import javax.swing.JButton;
import javax.swing.JCheckBox;
import javax.swing.JComboBox;
import javax.swing.JComponent;
import javax.swing.JLabel;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Shows and edits the active workout through the workout controller. */
public class WorkoutView extends JPanel {
    private static final Color CHECKBOX_OUTLINE = new Color(65, 65, 65);
    private static final Color INELIGIBLE_CHECKBOX_OUTLINE = new Color(155, 155, 155);

    private final JLabel title = new JLabel();

    private final WrappingText feedback = new WrappingText("");
    private final JPanel groups = new JPanel();
    private final WorkoutViewModel viewModel;
    private final EditWorkoutController controller;
    private final ExercisePicker exercisePicker;
    private final Map<List<Integer>, List<String>> drafts = new HashMap<>();
    private final JButton cancelWorkout = new JButton("Cancel Workout");
    private final JButton finishWorkout = new JButton("Finish Workout");
    private final JButton addExercise = new JButton("Add Exercise");
    private String displayedSession = "";
    private boolean updatingText;

    /** Creates a view that displays the checklist without editing controls. */
    public WorkoutView(WorkoutViewModel viewModel) {
        this(viewModel, null, (ExercisePicker) null);
    }

    private WorkoutView(WorkoutViewModel viewModel, EditWorkoutController controller,
                ExercisePicker exercisePicker) {
        super(new BorderLayout(0, 8));
        this.viewModel = viewModel;
        this.controller = controller;
        this.exercisePicker = exercisePicker;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        groups.setLayout(new BoxLayout(groups, BoxLayout.Y_AXIS));
        title.setFont(title.getFont().deriveFont(Font.BOLD, 18f));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(new VerticalScrollPanel(groups),
                JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED, JScrollPane.HORIZONTAL_SCROLLBAR_NEVER),
                BorderLayout.CENTER);
        JPanel footer = new JPanel(new BorderLayout(8, 0));
        footer.add(feedback, BorderLayout.NORTH);
        if (controller != null) {
            JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING, 6, 0));
            actions.add(addExercise);
            actions.add(cancelWorkout);
            actions.add(finishWorkout);
            cancelWorkout.setVisible(false);
            finishWorkout.setVisible(false);
            footer.add(actions, BorderLayout.CENTER);
            addExercise.addActionListener(event -> chooseExercise());
        }
        feedback.setForeground(new Color(176, 0, 32));
        feedback.getAccessibleContext().setAccessibleName("Workout editor status");
        add(footer, BorderLayout.SOUTH);
        viewModel.addPropertyChangeListener(event -> render(viewModel.getState()));
        render(viewModel.getState());
    }

    public WorkoutView(WorkoutViewModel viewModel, EditWorkoutController controller,
                       Supplier<List<Exercise>> loadCatalog) {
        this(viewModel, controller, new ExercisePicker(loadCatalog));
    }

    /** Connects the two ways to leave an active workout. */
    public void setWorkoutActions(FinishWorkoutController finish, CancelWorkoutController cancel) {
        finishWorkout.addActionListener(event -> finish.execute(viewModel.getState().getSessionId()));
        cancelWorkout.addActionListener(event -> {
            String sessionId = viewModel.getState().getSessionId();
            int choice = JOptionPane.showConfirmDialog(this,
                    "Discard this workout? Your progress won’t be saved.", "Cancel Workout",
                    JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
            if (choice == JOptionPane.YES_OPTION) {
                cancel.execute(sessionId);
            }
        });
        finishWorkout.setVisible(true);
        cancelWorkout.setVisible(true);
    }

    public String getViewName() {
        return viewModel.getViewName();
    }

    private void render(WorkoutState state) {
        String sessionId = state.getSessionId();
        if (!displayedSession.equals(sessionId)) {
            drafts.clear();
            displayedSession = sessionId;
        }
        feedback.setText(viewModel.getError() == null ? "" : viewModel.getError());
        if (updatingText) {
            return;
        }
        title.setText(state.getTemplateName());
        addExercise.setEnabled(!sessionId.isEmpty());
        finishWorkout.setEnabled(!sessionId.isEmpty());
        cancelWorkout.setEnabled(!sessionId.isEmpty());
        groups.removeAll();

        for (int index = 0; index < state.getGroups().size(); index++) {
            int groupIndex = index;
            WorkoutState.Group group = state.getGroups().get(index);
            JPanel section = new JPanel();
            section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
            section.setBorder(BorderFactory.createCompoundBorder(
                    BorderFactory.createEtchedBorder(), BorderFactory.createEmptyBorder(8, 10, 8, 10)));
            WrappingText exerciseName = new WrappingText(group.getExerciseName());
            exerciseName.setFont(exerciseName.getFont().deriveFont(Font.BOLD));
            section.add(exerciseName);
            if (controller != null) {
                section.add(exerciseControls(sessionId, groupIndex, group.getMeasurementType()));
            }
            for (int setIndex = 0; setIndex < group.getSets().size(); setIndex++) {
                section.add(setRow(sessionId, group, groupIndex, setIndex));
            }
            if (controller != null) {
                JButton addSet = new JButton("Add Set");
                addSet.addActionListener(event -> controller.addSet(sessionId, groupIndex));
                JPanel actions = new JPanel(new FlowLayout(FlowLayout.LEADING));
                actions.add(addSet);
                section.add(actions);
            }
            groups.add(section);
            groups.add(Box.createVerticalStrut(8));
        }
        if (state.getGroups().isEmpty() && !sessionId.isEmpty()) {
            groups.add(new JLabel("This workout has no exercises yet."));
        }
        groups.revalidate();
        groups.repaint();
    }

    private JPanel exerciseControls(String sessionId, int groupIndex, MeasurementType currentType) {
        JComboBox<MeasurementType> measurement = new JComboBox<>(MeasurementType.values());
        DefaultListCellRenderer renderer = new DefaultListCellRenderer();
        measurement.setRenderer((list, value, index, selected, focused) ->
                renderer.getListCellRendererComponent(list,
                        value == MeasurementType.WEIGHT_REPS ? "Weight and reps" : "Time and distance",
                        index, selected, focused));
        measurement.setSelectedItem(currentType);
        measurement.addActionListener(event -> controller.changeMeasurementType(
                sessionId, groupIndex, (MeasurementType) measurement.getSelectedItem()));

        JButton removeExercise = new JButton("Remove Exercise");
        removeExercise.addActionListener(event -> {
            reindexDraftsAfterRemoval(groupIndex, -1);
            controller.removeExercise(sessionId, groupIndex);
        });
        JPanel controls = new JPanel(new BorderLayout(8, 0));
        controls.setBorder(BorderFactory.createEmptyBorder(6, 0, 4, 0));
        controls.add(labeledField("Measurements", measurement), BorderLayout.CENTER);
        JPanel action = new JPanel(new BorderLayout());
        action.add(removeExercise, BorderLayout.SOUTH);
        controls.add(action, BorderLayout.EAST);
        return controls;
    }

    private JPanel setRow(String sessionId, WorkoutState.Group group, int groupIndex, int setIndex) {
        WorkoutState.SetRow set = group.getSets().get(setIndex);
        List<Integer> key = List.of(groupIndex, setIndex, group.getMeasurementType().ordinal());
        List<String> values = drafts.getOrDefault(key, List.of(set.getFirstValue(), set.getSecondValue()));
        JTextField first = new JTextField(values.get(0), 5);
        JTextField second = new JTextField(values.get(1), 5);
        JCheckBox checkbox = new JCheckBox();
        checkbox.setOpaque(false);
        checkbox.setContentAreaFilled(false);
        checkbox.setBorderPainted(false);
        checkbox.setFocusPainted(false);
        checkbox.getAccessibleContext().setAccessibleName("Complete set " + (setIndex + 1));
        syncCheckbox(checkbox, set);

        JPanel fields = new JPanel(new GridLayout(1, 2, 8, 0));
        fields.add(labeledField(group.getFirstLabel(), first));
        fields.add(labeledField(group.getSecondLabel(), second));
        JPanel row = new JPanel(new BorderLayout(8, 0));
        row.setBorder(BorderFactory.createEmptyBorder(4, 0, 4, 0));
        row.add(new JLabel("Set " + (setIndex + 1)), BorderLayout.WEST);
        row.add(fields, BorderLayout.CENTER);
        first.setEditable(controller != null);
        second.setEditable(controller != null);
        checkbox.setEnabled(controller != null);

        JPanel actions = new JPanel(new BorderLayout(5, 0));
        if (controller != null) {
            JButton remove = new JButton("Remove");
            remove.getAccessibleContext().setAccessibleName("Remove set " + (setIndex + 1));
            remove.addActionListener(event -> {
                reindexDraftsAfterRemoval(groupIndex, setIndex);
                controller.removeSet(sessionId, groupIndex, setIndex);
            });
            actions.add(remove, BorderLayout.CENTER);
            TextChangeListener edit = new TextChangeListener(() -> updateText(() -> {
                String firstText = first.getText();
                String secondText = second.getText();
                drafts.put(key, List.of(firstText, secondText));
                controller.editSet(sessionId, groupIndex, setIndex, firstText, secondText);
                syncCheckbox(checkbox, currentSet(groupIndex, setIndex));
            }));
            first.getDocument().addDocumentListener(edit);
            second.getDocument().addDocumentListener(edit);
            checkbox.addActionListener(event -> {
                boolean requested = checkbox.isSelected();
                WorkoutState.SetRow current = currentSet(groupIndex, setIndex);
                checkbox.setSelected(current.isCompleted());
                updateText(() -> {
                    controller.setCompleted(sessionId, groupIndex, setIndex, requested);
                    syncCheckbox(checkbox, currentSet(groupIndex, setIndex));
                });
            });
        }
        JPanel checkboxHolder = new JPanel(new FlowLayout(FlowLayout.CENTER, 2, 0));
        checkboxHolder.add(checkbox);
        actions.add(checkboxHolder, BorderLayout.EAST);
        // The blank label reserves the same height as the measurement labels.
        row.add(labeledField(" ", actions), BorderLayout.EAST);
        return row;
    }

    private WorkoutState.SetRow currentSet(int groupIndex, int setIndex) {
        return viewModel.getState().getGroups().get(groupIndex).getSets().get(setIndex);
    }

    private void updateText(Runnable action) {
        if (updatingText) {
            return;
        }
        updatingText = true;
        try {
            action.run();
        } finally {
            updatingText = false;
        }
    }

    private void reindexDraftsAfterRemoval(int groupIndex, int setIndex) {
        Map<List<Integer>, List<String>> remaining = new HashMap<>();
        drafts.forEach((key, value) -> {
            int group = key.get(0);
            int set = key.get(1);
            boolean removingGroup = setIndex < 0;
            if (group == groupIndex && (removingGroup || set == setIndex)) {
                return;
            }
            if (removingGroup && group > groupIndex) {
                group--;
            } else if (group == groupIndex && set > setIndex) {
                set--;
            }
            remaining.put(List.of(group, set, key.get(2)), value);
        });
        drafts.clear();
        drafts.putAll(remaining);
    }

    private void chooseExercise() {
        String sessionId = viewModel.getState().getSessionId();
        Exercise exercise = exercisePicker.choose(this);
        if (exercise != null) {
            controller.addExercise(sessionId, exercise, MeasurementType.WEIGHT_REPS);
        }
    }

    private static JPanel labeledField(String name, JComponent field) {
        JLabel label = new JLabel(name);
        label.setLabelFor(field);
        JPanel panel = new JPanel(new BorderLayout(0, 2));
        panel.add(label, BorderLayout.NORTH);
        panel.add(field, BorderLayout.CENTER);
        return panel;
    }

    private static void syncCheckbox(JCheckBox checkbox, WorkoutState.SetRow set) {
        boolean eligible = set.canComplete();
        Color color = eligible ? CHECKBOX_OUTLINE : INELIGIBLE_CHECKBOX_OUTLINE;
        Icon unchecked = new BoxIcon(color, false);
        Icon checked = new BoxIcon(color, true);
        checkbox.setSelected(set.isCompleted());
        checkbox.setIcon(unchecked);
        checkbox.setSelectedIcon(checked);
        checkbox.setPressedIcon(set.isCompleted() ? checked : unchecked);
        checkbox.setToolTipText(eligible ? null : "Fill in both valid measurements to complete this set.");
    }

    private static final class BoxIcon implements Icon {
        private final Color color;
        private final boolean checked;

        private BoxIcon(Color color, boolean checked) {
            this.color = color;
            this.checked = checked;
        }

        @Override
        public void paintIcon(Component component, Graphics graphics, int x, int y) {
            Graphics2D copy = (Graphics2D) graphics.create();
            copy.setStroke(new BasicStroke(2f));
            copy.setColor(color);
            copy.drawRoundRect(x + 2, y + 2, 20, 20, 4, 4);
            if (component.hasFocus()) {
                copy.setStroke(new BasicStroke(1f, BasicStroke.CAP_BUTT, BasicStroke.JOIN_MITER,
                        1f, new float[]{2f, 2f}, 0f));
                copy.drawRect(x, y, 24, 24);
                copy.setStroke(new BasicStroke(2f));
            }
            if (checked) {
                copy.drawLine(x + 6, y + 12, x + 10, y + 16);
                copy.drawLine(x + 10, y + 16, x + 18, y + 8);
            }
            copy.dispose();
        }

        @Override
        public int getIconWidth() {
            return 25;
        }

        @Override
        public int getIconHeight() {
            return 25;
        }
    }
}
