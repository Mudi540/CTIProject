package ui;

import models.Task;
import javax.swing.*;
import java.awt.*;

public class TaskCard extends JPanel {
    private Task task;

    public TaskCard(Task task) {
        this.task = task;
        setLayout(new BorderLayout());
        setBorder(BorderFactory.createLineBorder(Color.GRAY, 1, true));
        setBackground(Color.WHITE);

        JLabel title = new JLabel(task.getTitle());
        title.setFont(new Font("Segoe UI", Font.BOLD, 14));
        JLabel assignee = new JLabel("Assigned to: " + (task.getAssignee() == null ? "Unassigned" : task.getAssignee()));
        assignee.setFont(new Font("Segoe UI", Font.PLAIN, 12));

        add(title, BorderLayout.NORTH);
        add(assignee, BorderLayout.SOUTH);
        setPreferredSize(new Dimension(200, 70));
    }

    public long getTaskId() {
        return task.getId();
    }
}
