package todolist;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.*;
import java.sql.*;
import java.text.SimpleDateFormat;
import java.util.Date;

public class TaskManager extends JFrame {
    private int userId;
    private JTable taskTable;
    private DefaultTableModel tableModel;
    private JTextField searchField;
    
    public TaskManager(int userId) {
        this.userId = userId;
        setTitle("To-Do List Manager");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        setLocationRelativeTo(null);
        
        initComponents();
        loadTasks();
    }
    
    private void initComponents() {
        // Main panel with BorderLayout
        JPanel mainPanel = new JPanel(new BorderLayout(10, 10));
        mainPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Top panel - Search and buttons
        JPanel topPanel = new JPanel(new BorderLayout(10, 10));
        
        // Search panel
        JPanel searchPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        searchPanel.add(new JLabel("Search:"));
        searchField = new JTextField(20);
        searchPanel.add(searchField);
        JButton searchButton = new JButton("Search");
        searchButton.addActionListener(e -> searchTasks());
        searchPanel.add(searchButton);
        JButton clearButton = new JButton("Clear");
        clearButton.addActionListener(e -> {
            searchField.setText("");
            loadTasks();
        });
        searchPanel.add(clearButton);
        
        topPanel.add(searchPanel, BorderLayout.WEST);
        
        // Button panel
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton addButton = new JButton("Add Task");
        JButton editButton = new JButton("Edit Task");
        JButton deleteButton = new JButton("Delete Task");
        JButton logoutButton = new JButton("Logout");
        
        addButton.addActionListener(e -> addTask());
        editButton.addActionListener(e -> editTask());
        deleteButton.addActionListener(e -> deleteTask());
        logoutButton.addActionListener(e -> logout());
        
        buttonPanel.add(addButton);
        buttonPanel.add(editButton);
        buttonPanel.add(deleteButton);
        buttonPanel.add(logoutButton);
        
        topPanel.add(buttonPanel, BorderLayout.EAST);
        
        // Center panel - Task table
        String[] columns = {"ID", "Title", "Description", "Due Date", "Priority", "Status"};
        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false; // Make table non-editable
            }
        };
        
        taskTable = new JTable(tableModel);
        taskTable.setSelectionMode(ListSelectionModel.SINGLE_SELECTION);
        JScrollPane scrollPane = new JScrollPane(taskTable);
        
        // Bottom panel - Status filter
        JPanel bottomPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        bottomPanel.add(new JLabel("Filter by Status:"));
        
        String[] statuses = {"All", "Pending", "In Progress", "Completed"};
        JComboBox<String> statusCombo = new JComboBox<>(statuses);
        statusCombo.addActionListener(e -> filterByStatus((String)statusCombo.getSelectedItem()));
        bottomPanel.add(statusCombo);
        
        // Add panels to main panel
        mainPanel.add(topPanel, BorderLayout.NORTH);
        mainPanel.add(scrollPane, BorderLayout.CENTER);
        mainPanel.add(bottomPanel, BorderLayout.SOUTH);
        
        add(mainPanel);
    }
    
    private void loadTasks() {
        try {
            tableModel.setRowCount(0); // Clear existing rows
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM tasks WHERE user_id = ? ORDER BY due_date, priority";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getDate("due_date") != null ? sdf.format(rs.getDate("due_date")) : "",
                    rs.getString("priority"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading tasks: " + ex.getMessage());
        }
    }
    
    private void addTask() {
        AddEditTaskDialog dialog = new AddEditTaskDialog(this, userId, null);
        dialog.setVisible(true);
        if (dialog.isTaskSaved()) {
            loadTasks();
        }
    }
    
    private void editTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to edit");
            return;
        }
        
        int taskId = (int) tableModel.getValueAt(selectedRow, 0);
        AddEditTaskDialog dialog = new AddEditTaskDialog(this, userId, taskId);
        dialog.setVisible(true);
        if (dialog.isTaskSaved()) {
            loadTasks();
        }
    }
    
    private void deleteTask() {
        int selectedRow = taskTable.getSelectedRow();
        if (selectedRow == -1) {
            JOptionPane.showMessageDialog(this, "Please select a task to delete");
            return;
        }
        
        int confirm = JOptionPane.showConfirmDialog(this,
            "Are you sure you want to delete this task?",
            "Confirm Delete",
            JOptionPane.YES_NO_OPTION);
        
        if (confirm == JOptionPane.YES_OPTION) {
            int taskId = (int) tableModel.getValueAt(selectedRow, 0);
            
            try {
                Connection conn = DatabaseConnection.getConnection();
                String sql = "DELETE FROM tasks WHERE id = ? AND user_id = ?";
                PreparedStatement pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, taskId);
                pstmt.setInt(2, userId);
                
                int rows = pstmt.executeUpdate();
                if (rows > 0) {
                    JOptionPane.showMessageDialog(this, "Task deleted successfully!");
                    loadTasks();
                }
                
                pstmt.close();
            } catch (SQLException ex) {
                JOptionPane.showMessageDialog(this, "Error deleting task: " + ex.getMessage());
            }
        }
    }
    
    private void searchTasks() {
        String searchText = searchField.getText().trim();
        if (searchText.isEmpty()) {
            loadTasks();
            return;
        }
        
        try {
            tableModel.setRowCount(0);
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM tasks WHERE user_id = ? AND " +
                        "(title LIKE ? OR description LIKE ?) " +
                        "ORDER BY due_date, priority";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, "%" + searchText + "%");
            pstmt.setString(3, "%" + searchText + "%");
            
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getDate("due_date") != null ? sdf.format(rs.getDate("due_date")) : "",
                    rs.getString("priority"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error searching tasks: " + ex.getMessage());
        }
    }
    
    private void filterByStatus(String status) {
        if (status.equals("All")) {
            loadTasks();
            return;
        }
        
        try {
            tableModel.setRowCount(0);
            
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM tasks WHERE user_id = ? AND status = ? ORDER BY due_date, priority";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, userId);
            pstmt.setString(2, status);
            
            ResultSet rs = pstmt.executeQuery();
            
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
            
            while (rs.next()) {
                Object[] row = {
                    rs.getInt("id"),
                    rs.getString("title"),
                    rs.getString("description"),
                    rs.getDate("due_date") != null ? sdf.format(rs.getDate("due_date")) : "",
                    rs.getString("priority"),
                    rs.getString("status")
                };
                tableModel.addRow(row);
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error filtering tasks: " + ex.getMessage());
        }
    }
    
    private void logout() {
        dispose();
        new LoginForm().setVisible(true);
    }
}

class AddEditTaskDialog extends JDialog {
    private int userId;
    private Integer taskId;
    private boolean taskSaved = false;
    
    private JTextField titleField;
    private JTextArea descriptionArea;
    private JTextField dueDateField;
    private JComboBox<String> priorityCombo;
    private JComboBox<String> statusCombo;
    
    public AddEditTaskDialog(JFrame parent, int userId, Integer taskId) {
        super(parent, taskId == null ? "Add New Task" : "Edit Task", true);
        this.userId = userId;
        this.taskId = taskId;
        
        setSize(400, 400);
        setLocationRelativeTo(parent);
        initComponents();
        
        if (taskId != null) {
            loadTaskData();
        }
    }
    
    private void initComponents() {
        JPanel mainPanel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Title
        gbc.gridx = 0; gbc.gridy = 0;
        mainPanel.add(new JLabel("Title:*"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 0; gbc.weightx = 1.0;
        titleField = new JTextField(20);
        mainPanel.add(titleField, gbc);
        
        // Description
        gbc.gridx = 0; gbc.gridy = 1;
        mainPanel.add(new JLabel("Description:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 1;
        descriptionArea = new JTextArea(4, 20);
        descriptionArea.setLineWrap(true);
        JScrollPane scrollPane = new JScrollPane(descriptionArea);
        mainPanel.add(scrollPane, gbc);
        
        // Due Date
        gbc.gridx = 0; gbc.gridy = 2;
        mainPanel.add(new JLabel("Due Date (YYYY-MM-DD):"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 2;
        dueDateField = new JTextField(20);
        mainPanel.add(dueDateField, gbc);
        
        // Priority
        gbc.gridx = 0; gbc.gridy = 3;
        mainPanel.add(new JLabel("Priority:"), gbc);
        
        gbc.gridx = 1; gbc.gridy = 3;
        priorityCombo = new JComboBox<>(new String[]{"Low", "Medium", "High"});
        mainPanel.add(priorityCombo, gbc);
        
        // Status (only for edit)
        if (taskId != null) {
            gbc.gridx = 0; gbc.gridy = 4;
            mainPanel.add(new JLabel("Status:"), gbc);
            
            gbc.gridx = 1; gbc.gridy = 4;
            statusCombo = new JComboBox<>(new String[]{"Pending", "In Progress", "Completed"});
            mainPanel.add(statusCombo, gbc);
        }
        
        // Buttons
        JPanel buttonPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        JButton saveButton = new JButton("Save");
        JButton cancelButton = new JButton("Cancel");
        
        saveButton.addActionListener(e -> saveTask());
        cancelButton.addActionListener(e -> dispose());
        
        buttonPanel.add(saveButton);
        buttonPanel.add(cancelButton);
        
        gbc.gridx = 0; gbc.gridy = 5; gbc.gridwidth = 2;
        mainPanel.add(buttonPanel, gbc);
        
        add(mainPanel);
    }
    
    private void loadTaskData() {
        try {
            Connection conn = DatabaseConnection.getConnection();
            String sql = "SELECT * FROM tasks WHERE id = ? AND user_id = ?";
            PreparedStatement pstmt = conn.prepareStatement(sql);
            pstmt.setInt(1, taskId);
            pstmt.setInt(2, userId);
            
            ResultSet rs = pstmt.executeQuery();
            
            if (rs.next()) {
                titleField.setText(rs.getString("title"));
                descriptionArea.setText(rs.getString("description"));
                
                Date dueDate = rs.getDate("due_date");
                if (dueDate != null) {
                    SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd");
                    dueDateField.setText(sdf.format(dueDate));
                }
                
                priorityCombo.setSelectedItem(rs.getString("priority"));
                if (statusCombo != null) {
                    statusCombo.setSelectedItem(rs.getString("status"));
                }
            }
            
            rs.close();
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error loading task: " + ex.getMessage());
        }
    }
    
    private void saveTask() {
        String title = titleField.getText().trim();
        String description = descriptionArea.getText().trim();
        String dueDateStr = dueDateField.getText().trim();
        String priority = (String) priorityCombo.getSelectedItem();
        String status = statusCombo != null ? (String) statusCombo.getSelectedItem() : "Pending";
        
        if (title.isEmpty()) {
            JOptionPane.showMessageDialog(this, "Title is required!");
            return;
        }
        
        try {
            Connection conn = DatabaseConnection.getConnection();
            PreparedStatement pstmt;
            
            if (taskId == null) {
                // Insert new task
                String sql = "INSERT INTO tasks (user_id, title, description, due_date, priority, status) " +
                           "VALUES (?, ?, ?, ?, ?, ?)";
                pstmt = conn.prepareStatement(sql);
                pstmt.setInt(1, userId);
                pstmt.setString(2, title);
                pstmt.setString(3, description);
                
                if (!dueDateStr.isEmpty()) {
                    pstmt.setDate(4, java.sql.Date.valueOf(dueDateStr));
                } else {
                    pstmt.setDate(4, null);
                }
                
                pstmt.setString(5, priority);
                pstmt.setString(6, status);
            } else {
                // Update existing task
                String sql = "UPDATE tasks SET title = ?, description = ?, due_date = ?, " +
                           "priority = ?, status = ? WHERE id = ? AND user_id = ?";
                pstmt = conn.prepareStatement(sql);
                pstmt.setString(1, title);
                pstmt.setString(2, description);
                
                if (!dueDateStr.isEmpty()) {
                    pstmt.setDate(3, java.sql.Date.valueOf(dueDateStr));
                } else {
                    pstmt.setDate(3, null);
                }
                
                pstmt.setString(4, priority);
                pstmt.setString(5, status);
                pstmt.setInt(6, taskId);
                pstmt.setInt(7, userId);
            }
            
            int rows = pstmt.executeUpdate();
            if (rows > 0) {
                taskSaved = true;
                JOptionPane.showMessageDialog(this, "Task saved successfully!");
                dispose();
            }
            
            pstmt.close();
        } catch (SQLException ex) {
            JOptionPane.showMessageDialog(this, "Error saving task: " + ex.getMessage());
        } catch (IllegalArgumentException ex) {
            JOptionPane.showMessageDialog(this, "Invalid date format! Use YYYY-MM-DD");
        }
    }
    
    public boolean isTaskSaved() {
        return taskSaved;
    }
}