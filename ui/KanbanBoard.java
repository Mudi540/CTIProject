package ui;

import models.Task;
import db.DatabaseHelper;

import javax.swing.*;
import java.awt.*;
import java.sql.*;

public class KanbanBoard extends JFrame {
    private final JPanel todoPanel = new JPanel();
    private final JPanel inProgressPanel = new JPanel();
    private final JPanel donePanel = new JPanel();

    public KanbanBoard() {
        setTitle("CTI Team Collaboration Tool");
        setSize(1000, 600);
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setLayout(new BorderLayout(10, 10));
        setLocationRelativeTo(null);

        // --- Top bar with Add Task button ---
        JButton addTaskButton = new JButton("+ Add Task");
        addTaskButton.setFont(new Font("Segoe UI", Font.BOLD, 14));
        addTaskButton.addActionListener(e -> addNewTask());

        JPanel topPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        topPanel.add(addTaskButton);
        add(topPanel, BorderLayout.NORTH);

        // --- Create task columns ---
        JPanel columnsPanel = new JPanel(new GridLayout(1, 3, 10, 10));
        columnsPanel.add(new JScrollPane(createTaskColumn(todoPanel, "To Do", new Color(255, 250, 240))));
        columnsPanel.add(new JScrollPane(createTaskColumn(inProgressPanel, "In Progress", new Color(240, 248, 255))));
        columnsPanel.add(new JScrollPane(createTaskColumn(donePanel, "Done", new Color(245, 255, 245))));
        add(columnsPanel, BorderLayout.CENTER);

        // --- Load tasks from database ---
        loadTasks();

        setVisible(true);
    }

    private JPanel createTaskColumn(JPanel panel, String title, Color bg) {
        panel.setLayout(new BoxLayout(panel, BoxLayout.Y_AXIS));
        panel.setBackground(bg);
        panel.setBorder(BorderFactory.createTitledBorder(
                BorderFactory.createLineBorder(Color.GRAY, 1, true),
                title,
                0, 0,
                new Font("Segoe UI", Font.BOLD, 16),
                Color.DARK_GRAY
        ));
        return panel;
    }

    private void loadTasks() {
        boolean hasTasks = false;

        try (Connection conn = DatabaseHelper.getConnection()) {
            if (conn == null) {
                JOptionPane.showMessageDialog(this, "Database connection failed.");
                return;
            }

            String sql = """
                    SELECT t.TaskId, t.Title, u.FullName AS Assignee, t.Status
                    FROM Tasks t
                    LEFT JOIN Users u ON t.AssigneeId = u.UserId
                    """;

            PreparedStatement ps = conn.prepareStatement(sql);
            ResultSet rs = ps.executeQuery();

            while (rs.next()) {
                hasTasks = true;

                Task task = new Task(
                        rs.getLong("TaskId"),
                        rs.getString("Title"),
                        rs.getString("Assignee"),
                        rs.getInt("Status")
                );

                TaskCard card = new TaskCard(task);

                switch (task.getStatus()) {
                    case 0 -> todoPanel.add(card);
                    case 1 -> inProgressPanel.add(card);
                    case 2 -> donePanel.add(card);
                    default -> todoPanel.add(card);
                }
            }

            if (!hasTasks) {
                JLabel msg = new JLabel("No tasks available", SwingConstants.CENTER);
                msg.setFont(new Font("Segoe UI", Font.ITALIC, 14));
                todoPanel.add(msg);
            }

        } catch (SQLException e) {
            e.printStackTrace();
            JOptionPane.showMessageDialog(this, "Database error: " + e.getMessage());
        }

        refreshBoard();
    }

    private void addNewTask() {
        JTextField titleField = new JTextField();
        String[] statuses = {"To Do", "In Progress", "Done"};
        JComboBox<String> statusBox = new JComboBox<>(statuses);

        JPanel panel = new JPanel(new GridLayout(0, 1, 5, 5));
        panel.add(new JLabel("Task Title:"));
        panel.add(titleField);
        panel.add(new JLabel("Status:"));
        panel.add(statusBox);

        int result = JOptionPane.showConfirmDialog(this, panel,
                "Add New Task", JOptionPane.OK_CANCEL_OPTION, JOptionPane.PLAIN_MESSAGE);

        if (result == JOptionPane.OK_OPTION) {
            String title = titleField.getText().trim();
            int status = statusBox.getSelectedIndex();

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "Task title cannot be empty.");
                return;
            }

            try (Connection conn = DatabaseHelper.getConnection()) {
                if (conn == null) {
                    JOptionPane.showMessageDialog(this, "Database connection failed.");
                    return;
                }

                String sql = "INSERT INTO Tasks (Title, Status) VALUES (?, ?)";
                PreparedStatement ps = conn.prepareStatement(sql);
                ps.setString(1, title);
                ps.setInt(2, status);
                ps.executeUpdate();

                JOptionPane.showMessageDialog(this, "Task added successfully!");
                reloadBoard();
            } catch (SQLException ex) {
                ex.printStackTrace();
                JOptionPane.showMessageDialog(this, "Error adding task: " + ex.getMessage());
            }
        }
    }

    private void reloadBoard() {
        todoPanel.removeAll();
        inProgressPanel.removeAll();
        donePanel.removeAll();
        loadTasks();
    }

    private void refreshBoard() {
        todoPanel.revalidate();
        inProgressPanel.revalidate();
        donePanel.revalidate();

        todoPanel.repaint();
        inProgressPanel.repaint();
        donePanel.repaint();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(KanbanBoard::new);
    }
}
