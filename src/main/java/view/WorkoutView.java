package view;

import interface_adapter.workout.WorkoutState;
import interface_adapter.workout.WorkoutViewModel;

import java.awt.BorderLayout;
import java.awt.FlowLayout;
import javax.swing.BorderFactory;
import javax.swing.BoxLayout;
import javax.swing.JCheckBox;
import javax.swing.JLabel;
import javax.swing.JPanel;
import javax.swing.JScrollPane;
import javax.swing.JTextField;

/** Displays the active session's starting checklist. */
public class WorkoutView extends JPanel {
    private final JLabel title = new JLabel();
    private final JPanel groups = new JPanel();
    private final WorkoutViewModel viewModel;

    public WorkoutView(WorkoutViewModel viewModel) {
        super(new BorderLayout(0, 8));
        this.viewModel = viewModel;
        setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));
        groups.setLayout(new BoxLayout(groups, BoxLayout.Y_AXIS));
        add(title, BorderLayout.NORTH);
        add(new JScrollPane(groups), BorderLayout.CENTER);
        viewModel.addPropertyChangeListener(event -> render(viewModel.getState()));
        render(viewModel.getState());
    }

    public String getViewName() {
        return viewModel.getViewName();
    }

    private void render(WorkoutState state) {
        title.setText(state.getTemplateName());
        groups.removeAll();
        for (WorkoutState.Group group : state.getGroups()) {
            JPanel section = new JPanel();
            section.setLayout(new BoxLayout(section, BoxLayout.Y_AXIS));
            section.setBorder(BorderFactory.createTitledBorder(group.getExerciseName()));
            int setNumber = 1;
            for (WorkoutState.SetRow set : group.getSets()) {
                JPanel row = new JPanel(new FlowLayout(FlowLayout.LEADING));
                JCheckBox checkbox = new JCheckBox("Set " + setNumber, set.isCompleted());
                checkbox.setEnabled(false);
                row.add(checkbox);
                addField(row, group.getFirstLabel(), set.getFirstValue());
                addField(row, group.getSecondLabel(), set.getSecondValue());
                section.add(row);
                setNumber++;
            }
            groups.add(section);
        }
        if (state.getGroups().isEmpty() && !state.getSessionId().isEmpty()) {
            groups.add(new JLabel("This template has no exercises."));
        }
        groups.revalidate();
        groups.repaint();
    }

    private static void addField(JPanel row, String name, String value) {
        JTextField field = new JTextField(value, 6);
        field.setEditable(false);
        JLabel label = new JLabel(name);
        label.setLabelFor(field);
        row.add(label);
        row.add(field);
    }
}
