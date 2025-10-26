import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.event.ActionListener;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class StudentManagementGUI extends JFrame {
    // --- GUI Components and Layout Management ---
    private JPanel mainContentPanel; // Panel using CardLayout
    private CardLayout cardLayout;

    // --- Student Management Components (Example for View/Add) ---
    private JTable studentTable;
    private DefaultTableModel tableModel;
    private JTextField nameField, majorField, updateIdField, updateNameField, updateMajorField;
    
    // --- Other Functionality Components (Declarations) ---
    private JComboBox<String> enrollCourseSelector;
    private JComboBox<Student> enrollStudentSelector;

    // Helper list to store refresh methods for JComboBoxes
    private List<Runnable> refreshStudentSelectors = new ArrayList<>(); 
    
    // --- Constructor: Initializes the GUI ---
    public StudentManagementGUI() {
        super("Student Management System");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(800, 600);
        
        cardLayout = new CardLayout();
        mainContentPanel = new JPanel(cardLayout);

        // 1. Create and set up the main menu bar
        setupMenuBar();
        
        // 2. Create and add all functional panels to the CardLayout
        mainContentPanel.add(createViewStudentsPanel(), "VIEW");
        mainContentPanel.add(createAddStudentPanel(), "ADD");
        mainContentPanel.add(createUpdateStudentPanel(), "UPDATE");
        mainContentPanel.add(createEnrollmentPanel(), "ENROLL");
        mainContentPanel.add(createGradePanel(), "GRADE");

        // ******************************************************
        // *** FIX: Register population logic for shared JComboBox ***
        // ******************************************************
        refreshStudentSelectors.add(() -> {
            // This JComboBox is shared between Update and Enrollment panels
            enrollStudentSelector.removeAllItems();
            for (Student s : StudentManager.getAllStudents()) {
                enrollStudentSelector.addItem(s);
            }
        });
        // ******************************************************
        
        // 3. Set the default view
        cardLayout.show(mainContentPanel, "VIEW");

        // 4. Finalize frame
        add(mainContentPanel, BorderLayout.CENTER);
        setVisible(true);
        
        // Initial data load
        refreshStudentTable();
        refreshStudentSelectors();
    }

    // ---------------------------------------------
    // --- 1. GUI Design: Menu Bar and Navigation ---
    // ---------------------------------------------
    private void setupMenuBar() {
        JMenuBar menuBar = new JMenuBar();
        
        // Student Menu
        JMenu studentMenu = new JMenu("Student");
        JMenuItem viewStudents = new JMenuItem("View All Students");
        JMenuItem addStudent = new JMenuItem("Add New Student");
        JMenuItem updateStudent = new JMenuItem("Update Student Info");
        
        viewStudents.addActionListener(e -> cardLayout.show(mainContentPanel, "VIEW"));
        addStudent.addActionListener(e -> cardLayout.show(mainContentPanel, "ADD"));
        updateStudent.addActionListener(e -> {
            cardLayout.show(mainContentPanel, "UPDATE");
            // Dynamic update of selector before showing the panel
            refreshStudentSelectors();
        });

        studentMenu.add(viewStudents);
        studentMenu.add(addStudent);
        studentMenu.add(updateStudent);

        // Course/Grade Menu
        JMenu courseMenu = new JMenu("Course & Grade");
        JMenuItem enroll = new JMenuItem("Enroll Student in Course");
        JMenuItem grade = new JMenuItem("Assign Grades");

        enroll.addActionListener(e -> {
            cardLayout.show(mainContentPanel, "ENROLL");
            refreshStudentSelectors();
        });
        grade.addActionListener(e -> {
            cardLayout.show(mainContentPanel, "GRADE");
            refreshStudentSelectors();
        });
        
        courseMenu.add(enroll);
        courseMenu.add(grade);
        
        menuBar.add(studentMenu);
        menuBar.add(courseMenu);
        setJMenuBar(menuBar);
    }
    
    // -----------------------------------------------------
    // --- 2. Student Management Functionality (View/Add) ---
    // -----------------------------------------------------

    // Creates the panel to view all students in a JTable
    private JPanel createViewStudentsPanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));
        
        // Setup JTable model
        String[] columnNames = {"ID", "Name", "Major"};
        tableModel = new DefaultTableModel(columnNames, 0);
        studentTable = new JTable(tableModel);
        
        JScrollPane scrollPane = new JScrollPane(studentTable);
        
        panel.add(new JLabel("View All Students", SwingConstants.CENTER), BorderLayout.NORTH);
        panel.add(scrollPane, BorderLayout.CENTER);

        return panel;
    }

    // Creates the panel to add a new student
    private JPanel createAddStudentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Add New Student"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Name Field
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Name:"), gbc);
        gbc.gridx = 1; nameField = new JTextField(20); panel.add(nameField, gbc);

        // Major Field
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Major:"), gbc);
        gbc.gridx = 1; majorField = new JTextField(20); panel.add(majorField, gbc);

        // Add Button and Event Handler
        gbc.gridx = 1; gbc.gridy = 2; 
        JButton addButton = new JButton("Add Student");
        addButton.addActionListener(new AddStudentHandler());
        panel.add(addButton, gbc);

        return panel;
    }
    
    // Creates the panel to update student information
    private JPanel createUpdateStudentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Update Student Information"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;
        
        // Student Selector (reusing enrollStudentSelector for simplicity)
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Select Student:"), gbc);
        gbc.gridx = 1; 
        updateIdField = new JTextField(10); updateIdField.setEditable(false);
        enrollStudentSelector = new JComboBox<>(); // Initialize for reuse
        enrollStudentSelector.addActionListener(e -> {
            Student selectedStudent = (Student) enrollStudentSelector.getSelectedItem();
            if (selectedStudent != null) {
                updateIdField.setText(String.valueOf(selectedStudent.getStudentId()));
                updateNameField.setText(selectedStudent.getName());
                updateMajorField.setText(selectedStudent.getMajor());
            }
        });
        panel.add(enrollStudentSelector, gbc);
        
        // ID Field (Read-only)
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("ID:"), gbc);
        gbc.gridx = 1; panel.add(updateIdField, gbc);
        
        // Name Field
        gbc.gridx = 0; gbc.gridy = 2; panel.add(new JLabel("New Name:"), gbc);
        gbc.gridx = 1; updateNameField = new JTextField(20); panel.add(updateNameField, gbc);

        // Major Field
        gbc.gridx = 0; gbc.gridy = 3; panel.add(new JLabel("New Major:"), gbc);
        gbc.gridx = 1; updateMajorField = new JTextField(20); panel.add(updateMajorField, gbc);

        // Update Button and Event Handler
        gbc.gridx = 1; gbc.gridy = 4; 
        JButton updateButton = new JButton("Update Student");
        updateButton.addActionListener(new UpdateStudentHandler());
        panel.add(updateButton, gbc);

        return panel;
    }


    // -----------------------------------------------------
    // --- 3. Course Enrollment Functionality ---
    // -----------------------------------------------------
    private JPanel createEnrollmentPanel() {
        JPanel panel = new JPanel(new GridBagLayout());
        panel.setBorder(BorderFactory.createTitledBorder("Course Enrollment"));
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(5, 5, 5, 5);
        gbc.fill = GridBagConstraints.HORIZONTAL;

        // Student Selector (Re-uses the component from the update panel)
        gbc.gridx = 0; gbc.gridy = 0; panel.add(new JLabel("Select Student:"), gbc);
        gbc.gridx = 1; panel.add(enrollStudentSelector, gbc);

        // Course Selector
        gbc.gridx = 0; gbc.gridy = 1; panel.add(new JLabel("Select Course:"), gbc);
        gbc.gridx = 1; 
        enrollCourseSelector = new JComboBox<>(Course.AVAILABLE_COURSES);
        panel.add(enrollCourseSelector, gbc);

        // Enroll Button and Event Handler
        gbc.gridx = 1; gbc.gridy = 2;
        JButton enrollButton = new JButton("Enroll Student");
        enrollButton.addActionListener(new EnrollStudentHandler());
        panel.add(enrollButton, gbc);

        return panel;
    }

    // -----------------------------------------------------
    // --- 4. Grade Management Functionality ---
    // -----------------------------------------------------
    private JPanel createGradePanel() {
        JPanel panel = new JPanel(new BorderLayout(10, 10));
        panel.setBorder(BorderFactory.createTitledBorder("Assign Grades"));

        // Top Panel for Selection
        JPanel selectionPanel = new JPanel(new FlowLayout(FlowLayout.LEFT));
        selectionPanel.add(new JLabel("Select Student:"));
        
        // Student Selector (Re-uses the component)
        JComboBox<Student> gradeStudentSelector = new JComboBox<>();
        gradeStudentSelector.addActionListener(e -> updateGradeTable((Student) gradeStudentSelector.getSelectedItem()));
        
        selectionPanel.add(gradeStudentSelector);
        panel.add(selectionPanel, BorderLayout.NORTH);

        // Table for Grades
        String[] gradeColumnNames = {"Course", "Current Grade", "New Grade"};
        DefaultTableModel gradeTableModel = new DefaultTableModel(gradeColumnNames, 0);
        JTable gradeTable = new JTable(gradeTableModel);
        
        // Simple editor for the 'New Grade' column
        String[] gradeOptions = {"A+", "A", "A-", "B+", "B", "B-", "C+", "C", "C-", "D", "F", "N/A"};
        JComboBox<String> gradeEditor = new JComboBox<>(gradeOptions);
        gradeTable.getColumnModel().getColumn(2).setCellEditor(new DefaultCellEditor(gradeEditor));

        // Save Button and Event Handler
        JButton saveButton = new JButton("Save Grades");
        saveButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                Student selectedStudent = (Student) gradeStudentSelector.getSelectedItem();
                if (selectedStudent == null) return;
                
                // ERROR HANDLING: Check for unsaved edits before proceeding
                if (gradeTable.isEditing()) {
                    gradeTable.getCellEditor().stopCellEditing(); 
                }

                int rowCount = gradeTableModel.getRowCount();
                for (int i = 0; i < rowCount; i++) {
                    String course = (String) gradeTableModel.getValueAt(i, 0);
                    String newGrade = (String) gradeTableModel.getValueAt(i, 2);
                    selectedStudent.setGrade(course, newGrade);
                }
                
                JOptionPane.showMessageDialog(panel, "Grades saved successfully for " + selectedStudent.getName(), 
                                              "Success", JOptionPane.INFORMATION_MESSAGE);
                updateGradeTable(selectedStudent); // Refresh table
            }
        });

        JPanel southPanel = new JPanel(new FlowLayout(FlowLayout.RIGHT));
        southPanel.add(saveButton);
        
        panel.add(new JScrollPane(gradeTable), BorderLayout.CENTER);
        panel.add(southPanel, BorderLayout.SOUTH);
        
        // This is a local selector, so we must link it to the main refresh method
        refreshStudentSelectors.add(() -> {
            gradeStudentSelector.removeAllItems();
            for (Student s : StudentManager.getAllStudents()) {
                gradeStudentSelector.addItem(s);
            }
            // Update the table on panel switch
            if (gradeStudentSelector.getItemCount() > 0) {
                updateGradeTable((Student) gradeStudentSelector.getItemAt(0));
            } else {
                gradeTableModel.setRowCount(0);
            }
        });

        return panel;
    }
    
    /**
     * **Dynamic Interface Update** - Rebuilds the student JTable data.
     */
    private void refreshStudentTable() {
        // Clear existing data
        tableModel.setRowCount(0); 

        // Add students from the manager
        for (Student student : StudentManager.getAllStudents()) {
            tableModel.addRow(new Object[]{
                student.getStudentId(), 
                student.getName(), 
                student.getMajor()
            });
        }
    }
    
    /**
     * **Dynamic Interface Update** - Rebuilds all JComboBoxes that list students.
     */
    private void refreshStudentSelectors() {
        for (Runnable r : refreshStudentSelectors) {
            r.run();
        }
    }
    
    /**
     * **Dynamic Interface Update** - Updates the grade table for a selected student.
     */
    private void updateGradeTable(Student student) {
        // NOTE: This complex casting is used to safely access the gradeTable model from outside the createGradePanel scope
        // It relies on the fixed component index order: mainContentPanel[4] (GRADE) -> JScrollPane[1] -> JViewport -> JTable -> Model
        DefaultTableModel model = (DefaultTableModel) ((JTable)((JViewport) ((JScrollPane) ((JPanel) mainContentPanel.getComponent(4)).getComponent(1)).getViewport()).getView()).getModel();
        model.setRowCount(0);
        
        if (student == null) return;

        for (Map.Entry<String, String> entry : student.getEnrolledCourses().entrySet()) {
            // Course Name, Current Grade, Editable New Grade (initialized to current grade)
            model.addRow(new Object[]{
                entry.getKey(), 
                entry.getValue(),
                entry.getValue()
            });
        }
    }
    
    // -----------------------------------------------------
    // --- 5. Event Handling Implementation Classes ---
    // -----------------------------------------------------

    /**
     * **Event Handling** for "Add Student" button.
     * Demonstrates data validation and dynamic GUI update.
     */
    private class AddStudentHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            String name = nameField.getText().trim();
            String major = majorField.getText().trim();

            // ERROR HANDLING: Basic input validation
            if (name.isEmpty() || major.isEmpty()) {
                JOptionPane.showMessageDialog(mainContentPanel, 
                    "Name and Major cannot be empty.", 
                    "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            try {
                StudentManager.addStudent(name, major);
                JOptionPane.showMessageDialog(mainContentPanel, 
                    "Student '" + name + "' added successfully!", 
                    "Success", JOptionPane.INFORMATION_MESSAGE);
                
                // Dynamic Interface Update
                nameField.setText("");
                majorField.setText("");
                refreshStudentTable();
                refreshStudentSelectors();
                
            } catch (Exception ex) {
                // ERROR HANDLING: Graceful exception handling
                JOptionPane.showMessageDialog(mainContentPanel, 
                    "An unexpected error occurred: " + ex.getMessage(), 
                    "System Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }
    
    /**
     * **Event Handling** for "Update Student" button.
     */
    private class UpdateStudentHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Student selectedStudent = (Student) enrollStudentSelector.getSelectedItem();
            String newName = updateNameField.getText().trim();
            String newMajor = updateMajorField.getText().trim();
            
            if (selectedStudent == null) {
                 JOptionPane.showMessageDialog(mainContentPanel, "Please select a student to update.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            if (newName.isEmpty() || newMajor.isEmpty()) {
                JOptionPane.showMessageDialog(mainContentPanel, "Name and Major cannot be empty.", "Input Error", JOptionPane.ERROR_MESSAGE);
                return;
            }

            if (StudentManager.updateStudent(selectedStudent.getStudentId(), newName, newMajor)) {
                JOptionPane.showMessageDialog(mainContentPanel, "Student " + selectedStudent.getStudentId() + " updated successfully!", "Success", JOptionPane.INFORMATION_MESSAGE);
                refreshStudentTable(); // Dynamic Interface Update
                refreshStudentSelectors();
            } else {
                 JOptionPane.showMessageDialog(mainContentPanel, "Failed to find student with ID: " + selectedStudent.getStudentId(), "Update Error", JOptionPane.ERROR_MESSAGE);
            }
        }
    }

    /**
     * **Event Handling** for "Enroll Student" button.
     */
    private class EnrollStudentHandler implements ActionListener {
        @Override
        public void actionPerformed(ActionEvent e) {
            Student selectedStudent = (Student) enrollStudentSelector.getSelectedItem();
            String selectedCourse = (String) enrollCourseSelector.getSelectedItem();
            
            if (selectedStudent == null || selectedCourse == null) {
                JOptionPane.showMessageDialog(mainContentPanel, "Please select both a student and a course.", "Selection Error", JOptionPane.ERROR_MESSAGE);
                return;
            }
            
            // Check if already enrolled (Basic Error Handling)
            if (selectedStudent.getEnrolledCourses().containsKey(selectedCourse)) {
                 JOptionPane.showMessageDialog(mainContentPanel, selectedStudent.getName() + " is already enrolled in " + selectedCourse + ".", "Enrollment Error", JOptionPane.ERROR_MESSAGE);
                 return;
            }
            
            selectedStudent.enrollInCourse(selectedCourse);
            JOptionPane.showMessageDialog(mainContentPanel, 
                selectedStudent.getName() + " enrolled in " + selectedCourse + " successfully!", 
                "Success", JOptionPane.INFORMATION_MESSAGE);
            
            // Dynamic Interface Update (re-enrolment/grade screens depend on this)
            refreshStudentTable(); 
        }
    }

    // --- Main Method ---
    public static void main(String[] args) {
        // Use the event dispatch thread for maximum responsiveness
        SwingUtilities.invokeLater(StudentManagementGUI::new);
    }
}