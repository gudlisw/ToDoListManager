import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;

public class MainFrame extends JFrame {

    private JTable taskTable;
    private DefaultTableModel tableModel;
    private TaskDAO taskDAO;
    private JTextField searchField;

    public MainFrame() {
        taskDAO = new TaskDAO();
        setTitle("✅ To-Do List Manager");
        setSize(900, 600);
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        // Main panel with color
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBackground(new Color(240, 248, 255));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        // Title Label
        JLabel titleLabel = new JLabel("📝 To-Do List Manager", JLabel.CENTER);
        titleLabel.setFont(new Font("Arial", Font.BOLD, 24));
        titleLabel.setForeground(new Color(30, 100, 200));
        titleLabel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));

        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.setBackground(new Color(240, 248, 255));
        JLabel searchLabel = new JLabel("🔍 Search:");
        searchLabel.setFont(new Font("Arial", Font.PLAIN, 14));
        searchField = new JTextField(20);
        searchField.setFont(new Font("Arial", Font.PLAIN, 14));
        JButton searchBtn = new JButton("Search");
        JButton showAllBtn = new JButton("Show All");
        styleButton(searchBtn, new Color(70, 130, 180));
        styleButton(showAllBtn, new Color(100, 149, 237));
        searchPanel.add(searchLabel);
        searchPanel.add(searchField);
        searchPanel.add(searchBtn);
        searchPanel.add(showAllBtn);

        // Top panel
        JPanel topPanel = new JPanel(new BorderLayout());
        topPanel.setBackground(new Color(240, 248, 255));
        topPanel.add(titleLabel, BorderLayout.NORTH);
        topPanel.add(searchPanel, BorderLayout.SOUTH);

        // Table
        String[] columns = {"ID", "Title", "Description", "Status", "Priority", "Due Date", "Created At"};
        tableModel = new DefaultTableModel(columns, 0) {
            public boolean isCellEditable(int row, int col) { return false; }
        };
        taskTable = new JTable(tableModel) {
            public Component prepareRenderer(javax.swing.table.TableCellRenderer r, int row, int col) {
                Component c = super.prepareRenderer(r, row, col);
                String priority = (String) getModel().getValueAt(row, 4);
                if (!isRowSelected(row)) {
                    if ("High".equals(priority)) {
                        c.setBackground(new Color(255, 200, 200)); // red
                    } else if ("Medium".equals(priority)) {
                        c.setBackground(new Color(255, 255, 200)); // yellow
                    } else {
                        c.setBackground(new Color(200, 255, 200)); // green
                    }
                } else {
                    c.setBackground(new Color(100, 149, 237));
                }
                return c;
            }
        };
        taskTable.setRowHeight(28);
        taskTable.setFont(new Font("Arial", Font.PLAIN, 13));
        taskTable.getTableHeader().setFont(new Font("Arial", Font.BOLD, 13));
        taskTable.getTableHeader().setBackground(new Color(30, 100, 200));
        taskTable.getTableHeader().setForeground(Color.WHITE);
        JScrollPane scrollPane = new JScrollPane(taskTable);

        // Buttons
        JButton addBtn = new JButton("➕ Add Task");
        JButton editBtn = new JButton("✏️ Edit Task");
        JButton deleteBtn = new JButton("🗑️ Delete Task");
        JButton refreshBtn = new JButton("🔄 Refresh");
        styleButton(addBtn, new Color(50, 205, 50));
        styleButton(editBtn, new Color(255, 165, 0));
        styleButton(deleteBtn, new Color(220, 50, 50));
        styleButton(refreshBtn, new Color(70, 130, 180));

        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.CENTER, 15, 10));
        buttonPanel.setBackground(new Color(220, 235, 255));
        buttonPanel.add(addBtn);
        buttonPanel.add(editBtn);
        buttonPanel.add(deleteBtn);
        buttonPanel.add(refreshBtn);

        // Add to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(buttonPanel, BorderLayout.SOUTH);
        add(mainPanel);

        loadTasks();

        // Button actions
        addBtn.addActionListener(e -> {
            AddTaskDialog dialog = new AddTaskDialog(this, taskDAO);
            dialog.setVisible(true);
            loadTasks();
        });

        deleteBtn.addActionListener(e -> {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task to delete!");
                return;
            }
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            int confirm = JOptionPane.showConfirmDialog(this, "Are you sure you want to delete?");
            if (confirm == 0) {
                taskDAO.deleteTask(id);
                loadTasks();
            }
        });

        editBtn.addActionListener(e -> {
            int selectedRow = taskTable.getSelectedRow();
            if (selectedRow == -1) {
                JOptionPane.showMessageDialog(this, "Please select a task to edit!");
                return;
            }
            int id = (int) tableModel.getValueAt(selectedRow, 0);
            String title = (String) tableModel.getValueAt(selectedRow, 1);
            String description = (String) tableModel.getValueAt(selectedRow, 2);
            String status = (String) tableModel.getValueAt(selectedRow, 3);
            String priority = (String) tableModel.getValueAt(selectedRow, 4);
            String dueDate = (String) tableModel.getValueAt(selectedRow, 5);
            AddTaskDialog dialog = new AddTaskDialog(this, taskDAO, id, title, description, status, priority, dueDate);
            dialog.setVisible(true);
            loadTasks();
        });

        refreshBtn.addActionListener(e -> loadTasks());

        searchBtn.addActionListener(e -> {
            String keyword = searchField.getText().trim();
            if (keyword.isEmpty()) {
                loadTasks();
            } else {
                loadSearchedTasks(keyword);
            }
        });

        showAllBtn.addActionListener(e -> {
            searchField.setText("");
            loadTasks();
        });

        setVisible(true);
    }

    private void styleButton(JButton btn, Color color) {
        btn.setBackground(color);
        btn.setForeground(Color.WHITE);
        btn.setFont(new Font("Arial", Font.BOLD, 13));
        btn.setFocusPainted(false);
        btn.setBorder(BorderFactory.createEmptyBorder(8, 15, 8, 15));
        btn.setCursor(new Cursor(Cursor.HAND_CURSOR));
    }

    private void loadTasks() {
        tableModel.setRowCount(0);
        List<Task> tasks = taskDAO.getAllTasks();
        for (Task t : tasks) {
            tableModel.addRow(new Object[]{
                t.getId(), t.getTitle(), t.getDescription(),
                t.getStatus(), t.getPriority(), t.getDueDate(), t.getCreatedAt()
            });
        }
    }

    private void loadSearchedTasks(String keyword) {
        tableModel.setRowCount(0);
        List<Task> tasks = taskDAO.searchTasks(keyword);
        for (Task t : tasks) {
            tableModel.addRow(new Object[]{
                t.getId(), t.getTitle(), t.getDescription(),
                t.getStatus(), t.getPriority(), t.getDueDate(), t.getCreatedAt()
            });
        }
    }
}