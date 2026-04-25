import javax.swing.*;
import java.awt.*;

public class AddTaskDialog extends JDialog {

    private JTextField titleField;
    private JTextArea descriptionArea;
    private JComboBox<String> statusBox;
    private JComboBox<String> priorityBox;
    private JTextField dueDateField;
    private TaskDAO taskDAO;
    private int taskId = -1;

    // Constructor for ADD
    public AddTaskDialog(JFrame parent, TaskDAO taskDAO) {
        super(parent, "➕ Add New Task", true);
        this.taskDAO = taskDAO;
        buildUI();
    }

    // Constructor for EDIT
    public AddTaskDialog(JFrame parent, TaskDAO taskDAO, int id,
                         String title, String description, String status,
                         String priority, String dueDate) {
        super(parent, "✏️ Edit Task", true);
        this.taskDAO = taskDAO;
        this.taskId = id;
        buildUI();
        titleField.setText(title);
        descriptionArea.setText(description);
        statusBox.setSelectedItem(status);
        priorityBox.setSelectedItem(priority);
        dueDateField.setText(dueDate);
    }

    private void buildUI() {
        setSize(450, 380);
        setLocationRelativeTo(getParent());
        setLayout(new BorderLayout(10, 10));

        // Title of dialog
        JLabel heading = new JLabel(taskId == -1 ? "➕ Add New Task" : "✏️ Edit Task", JLabel.CENTER);
        heading.setFont(new Font("Arial", Font.BOLD, 18));
        heading.setForeground(new Color(30, 100, 200));
        heading.setBorder(BorderFactory.createEmptyBorder(10, 0, 0, 0));

        // Form panel
        JPanel formPanel = new JPanel(new GridLayout(5, 2, 10, 12));
        formPanel.setBorder(BorderFactory.createEmptyBorder(10, 20, 10, 20));
        formPanel.setBackground(new Color(240, 248, 255));

        // Title
        JLabel titleLabel = new JLabel("📌 Title:");
        titleLabel.setFont(new Font("Arial", Font.BOLD, 13));
        titleField = new JTextField();
        titleField.setFont(new Font("Arial", Font.PLAIN, 13));

        // Description
        JLabel descLabel = new JLabel("📝 Description:");
        descLabel.setFont(new Font("Arial", Font.BOLD, 13));
        descriptionArea = new JTextArea(3, 20);
        descriptionArea.setFont(new Font("Arial", Font.PLAIN, 13));
        descriptionArea.setLineWrap(true);

        // Status
        JLabel statusLabel = new JLabel("🔄 Status:");
        statusLabel.setFont(new Font("Arial", Font.BOLD, 13));
        String[] statuses = {"Pending", "In Progress", "Completed"};
        statusBox = new JComboBox<>(statuses);
        statusBox.setFont(new Font("Arial", Font.PLAIN, 13));

        // Priority
        JLabel priorityLabel = new JLabel("⚠️ Priority:");
        priorityLabel.setFont(new Font("Arial", Font.BOLD, 13));
        String[] priorities = {"High", "Medium", "Low"};
        priorityBox = new JComboBox<>(priorities);
        priorityBox.setFont(new Font("Arial", Font.PLAIN, 13));

        // Due Date
        JLabel dueDateLabel = new JLabel("📅 Due Date:");
        dueDateLabel.setFont(new Font("Arial", Font.BOLD, 13));
        dueDateField = new JTextField("YYYY-MM-DD");
        dueDateField.setFont(new Font("Arial", Font.PLAIN, 13));
        dueDateField.setForeground(Color.GRAY);
        dueDateField.addFocusListener(new java.awt.event.FocusAdapter() {
            public void focusGained(java.awt.event.FocusEvent e) {
                if (dueDateField.getText().equals("YYYY-MM-DD")) {
                    dueDateField.setText("");
                    dueDateField.setForeground(Color.BLACK);
                }
            }
        });

        formPanel.add(titleLabel);      formPanel.add(titleField);
        formPanel.add(descLabel);       formPanel.add(new JScrollPane(descriptionArea));
        formPanel.add(statusLabel);     formPanel.add(statusBox);
        formPanel.add(priorityLabel);   formPanel.add(priorityBox);
        formPanel.add(dueDateLabel);    formPanel.add(dueDateField);

        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(220, 235, 255));
        JButton saveBtn = new JButton("💾 Save");
        JButton cancelBtn = new JButton("❌ Cancel");

        saveBtn.setBackground(new Color(50, 205, 50));
        saveBtn.setForeground(Color.WHITE);
        saveBtn.setFont(new Font("Arial", Font.BOLD, 13));
        saveBtn.setFocusPainted(false);
        saveBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        cancelBtn.setBackground(new Color(220, 50, 50));
        cancelBtn.setForeground(Color.WHITE);
        cancelBtn.setFont(new Font("Arial", Font.BOLD, 13));
        cancelBtn.setFocusPainted(false);
        cancelBtn.setBorder(BorderFactory.createEmptyBorder(8, 20, 8, 20));

        buttonPanel.add(saveBtn);
        buttonPanel.add(cancelBtn);

        add(heading, BorderLayout.NORTH);
        add(formPanel, BorderLayout.CENTER);
        add(buttonPanel, BorderLayout.SOUTH);

        // Save action
        saveBtn.addActionListener(e -> {
            String title = titleField.getText().trim();
            String description = descriptionArea.getText().trim();
            String status = (String) statusBox.getSelectedItem();
            String priority = (String) priorityBox.getSelectedItem();
            String dueDate = dueDateField.getText().trim();

            if (dueDate.equals("YYYY-MM-DD")) dueDate = "";

            if (title.isEmpty()) {
                JOptionPane.showMessageDialog(this, "⚠️ Title cannot be empty!");
                return;
            }

            if (taskId == -1) {
                taskDAO.addTask(title, description, priority, dueDate);
            } else {
                taskDAO.updateTask(taskId, title, description, status, priority, dueDate);
            }
            dispose();
        });

        cancelBtn.addActionListener(e -> dispose());
    }
}