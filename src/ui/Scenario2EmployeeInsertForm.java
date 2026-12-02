package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.DefaultTableModel;
import javax.swing.table.JTableHeader;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/**
 * Interfaz gráfica para el Escenario 2: Inserción de nuevos empleados en HR.EMPLOYEES.
 * Compatible con IntelliJ IDEA Swing UI Designer (vinculada a Scenario2EmployeeInsertForm.form).
 */
public class Scenario2EmployeeInsertForm {

    // Colores definidos en la guía de diseño (tema_diseño.md)
    private static final Color BG_CANVAS = Color.decode("#F8FAFC");
    private static final Color BG_SURFACE = Color.decode("#FFFFFF");
    private static final Color BG_TABLE_HEADER = Color.decode("#F1F5F9");
    private static final Color BG_TABLE_ALT = Color.decode("#F8FAFC");
    private static final Color BORDER_SUBTLE = Color.decode("#E2E8F0");
    private static final Color COLOR_PRIMARY = Color.decode("#C74634");
    private static final Color COLOR_PRIMARY_HOVER = Color.decode("#A93828");
    private static final Color COLOR_SECONDARY = Color.decode("#0284C7");
    private static final Color TEXT_PRIMARY = Color.decode("#1E293B");
    private static final Color TEXT_SECONDARY = Color.decode("#64748B");
    private static final Color STATUS_SUCCESS_BG = Color.decode("#DCFCE7");
    private static final Color STATUS_SUCCESS_FG = Color.decode("#166534");
    private static final Color STATUS_ERROR_BG = Color.decode("#FEE2E2");
    private static final Color STATUS_ERROR_FG = Color.decode("#991B1B");

    // Opción explícita para valores nulos en departamento y manager
    public static final String UNASSIGNED_OPTION = "-- Unassigned (NULL) --";

    // Componentes vinculados con IntelliJ IDEA Swing UI Designer
    private JPanel rootPanel;
    private JPanel sidebarPanel;
    private JLabel appTitleLabel;
    private JLabel appSubtitleLabel;
    private JButton navScenario1Button;
    private JButton navScenario2Button;
    private JButton navScenario3Button;
    private JButton navScenario4Button;
    private JButton navScenario5Button;
    private JPanel sessionBadgePanel;
    private JLabel sessionUserLabel;

    private JPanel mainAreaPanel;
    private JPanel headerPanel;
    private JLabel headerTitleLabel;
    private JButton inspectSqlButton;

    private JPanel contentPanel;
    private JPanel formCardPanel;
    private JLabel formSectionTitleLabel;
    private JLabel formSubtitleLabel;

    private JLabel employeeIdLabel;
    private JTextField employeeIdField;
    private JLabel firstNameLabel;
    private JTextField firstNameField;
    private JLabel lastNameLabel;
    private JTextField lastNameField;
    private JLabel emailLabel;
    private JTextField emailField;
    private JLabel phoneNumberLabel;
    private JTextField phoneNumberField;
    private JLabel hireDateLabel;
    private JTextField hireDateField;
    private JLabel jobIdLabel;
    private JComboBox<String> jobComboBox;
    private JLabel salaryLabel;
    private JTextField salaryField;
    private JLabel commissionPctLabel;
    private JTextField commissionPctField;
    private JLabel departmentIdLabel;
    private JComboBox<String> departmentComboBox;
    private JLabel managerIdLabel;
    private JComboBox<String> managerComboBox;

    private JPanel formActionsPanel;
    private JLabel feedbackBannerLabel;
    private JButton clearFormButton;
    private JButton saveEmployeeButton;

    private JPanel tableCardPanel;
    private JLabel tableSectionTitleLabel;
    private JLabel recordCountLabel;
    private JScrollPane tableScrollPane;
    private JTable employeesTable;

    private DefaultTableModel tableModel;

    /**
     * Inicializa el estilo visual y la configuración base de los componentes de la interfaz.
     */
    public Scenario2EmployeeInsertForm() {
        applyThemeStyling();
        initializeComboBoxes();
        initializeEmployeesTable();
        registerUiActions();
    }

    /**
     * Aplica bordes, márgenes internos, cursores y efectos hover acorde a la guía visual.
     */
    private void applyThemeStyling() {
        // Bordes y espaciado de tarjetas
        formCardPanel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        tableCardPanel.setBorder(new CompoundBorder(
                new LineBorder(BORDER_SUBTLE, 1, true),
                new EmptyBorder(16, 16, 16, 16)
        ));
        headerPanel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(12, 20, 12, 20)
        ));
        sessionBadgePanel.setBorder(new EmptyBorder(8, 10, 8, 10));

        // Estilo uniforme para campos de texto
        JTextField[] textFields = {
                employeeIdField, firstNameField, lastNameField,
                emailField, phoneNumberField, hireDateField,
                salaryField, commissionPctField
        };
        for (JTextField field : textFields) {
            field.setBackground(BG_SURFACE);
            field.setForeground(TEXT_PRIMARY);
            field.setBorder(new CompoundBorder(
                    new LineBorder(BORDER_SUBTLE, 1, true),
                    new EmptyBorder(4, 8, 4, 8)
            ));
        }

        // Estilo uniforme para listas desplegables
        JComboBox<?>[] comboBoxes = {jobComboBox, departmentComboBox, managerComboBox};
        for (JComboBox<?> combo : comboBoxes) {
            combo.setBackground(BG_SURFACE);
            combo.setForeground(TEXT_PRIMARY);
        }

        // Cursores interactivos en botones
        JButton[] buttons = {
                navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button,
                inspectSqlButton, clearFormButton, saveEmployeeButton
        };
        for (JButton button : buttons) {
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        // Efecto hover para el botón principal (Guardar)
        saveEmployeeButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                saveEmployeeButton.setBackground(COLOR_PRIMARY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                saveEmployeeButton.setBackground(COLOR_PRIMARY);
            }
        });
    }

    /**
     * Carga las opciones iniciales de los selectores de puesto, departamento y manager.
     */
    private void initializeComboBoxes() {
        jobComboBox.setModel(new DefaultComboBoxModel<>(new String[]{
                "-- Select Job --",
                "IT_PROG - Programmer",
                "SA_REP - Sales Representative",
                "ST_CLERK - Stock Clerk",
                "AD_ASST - Administration Assistant",
                "FI_ACCOUNT - Accountant",
                "HR_REP - Human Resources Representative"
        }));

        // Departamento y Manager permiten quedar sin asignar (NULL) al momento del alta
        departmentComboBox.setModel(new DefaultComboBoxModel<>(new String[]{
                UNASSIGNED_OPTION,
                "10 - Administration",
                "20 - Marketing",
                "30 - Purchasing",
                "50 - Shipping",
                "60 - IT",
                "80 - Sales",
                "90 - Executive",
                "100 - Finance"
        }));

        managerComboBox.setModel(new DefaultComboBoxModel<>(new String[]{
                UNASSIGNED_OPTION,
                "100 - Steven King",
                "101 - Neena Kochhar",
                "102 - Lex De Haan",
                "103 - Alexander Hunold",
                "108 - Nancy Greenberg",
                "120 - Matthew Weiss"
        }));
    }

    /**
     * Configura las columnas, renderizadores y estilo de la tabla HR.EMPLOYEES.
     */
    private void initializeEmployeesTable() {
        String[] columns = {
                "ID", "First Name", "Last Name", "Email",
                "Phone", "Hire Date", "Job ID", "Salary",
                "Comm. %", "Manager ID", "Dept. ID"
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                // La tabla es únicamente de lectura visual
                return false;
            }
        };
        employeesTable.setModel(tableModel);
        employeesTable.setFillsViewportHeight(true);
        employeesTable.setShowHorizontalLines(true);
        employeesTable.setShowVerticalLines(false);
        employeesTable.setIntercellSpacing(new Dimension(8, 0));

        // Estilo del encabezado de tabla
        JTableHeader header = employeesTable.getTableHeader();
        header.setBackground(BG_TABLE_HEADER);
        header.setForeground(TEXT_SECONDARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);

        // Renderizador para filas alternadas y alineación numérica a la derecha
        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }

                // Alinear columnas numéricas y monetarias a la derecha (ID, Salary, Comm. %, Manager ID, Dept. ID)
                if (column == 0 || column == 7 || column == 8 || column == 9 || column == 10) {
                    setHorizontalAlignment(SwingConstants.RIGHT);
                } else {
                    setHorizontalAlignment(SwingConstants.LEFT);
                }
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };

        for (int i = 0; i < employeesTable.getColumnCount(); i++) {
            employeesTable.getColumnModel().getColumn(i).setCellRenderer(cellRenderer);
        }

        tableScrollPane.getViewport().setBackground(BG_SURFACE);
        updateRecordCount(0);
    }

    /**
     * Registra acciones básicas de interfaz (limpieza del formulario y vista previa de SQL).
     */
    private void registerUiActions() {
        clearFormButton.addActionListener(e -> clearForm());

        inspectSqlButton.addActionListener(e -> {
            String sqlPreview = """
                    INSERT INTO hr.employees (
                        employee_id, first_name, last_name, email,
                        phone_number, hire_date, job_id, salary,
                        commission_pct, manager_id, department_id
                    ) VALUES (?, ?, ?, ?, ?, TO_DATE(?, 'YYYY-MM-DD'), ?, ?, ?, ?, ?)
                    """;
            JTextArea textArea = new JTextArea(sqlPreview);
            textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
            textArea.setEditable(false);
            textArea.setBackground(BG_CANVAS);
            textArea.setBorder(new EmptyBorder(10, 10, 10, 10));
            JOptionPane.showMessageDialog(
                    rootPanel,
                    new JScrollPane(textArea),
                    "Scenario 2 — SQL Statement Preview",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });
    }

    /**
     * Limpia todos los campos del formulario y restablece los selectores opcionales a NULL.
     */
    public void clearForm() {
        employeeIdField.setText("");
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneNumberField.setText("");
        hireDateField.setText("2026-12-01");
        jobComboBox.setSelectedIndex(0);
        salaryField.setText("");
        commissionPctField.setText("");
        departmentComboBox.setSelectedItem(UNASSIGNED_OPTION);
        managerComboBox.setSelectedItem(UNASSIGNED_OPTION);
        setFeedbackMessage("Form cleared. Ready for new entry.", false, false);
    }

    /**
     * Actualiza el mensaje de retroalimentación en el pie del formulario.
     */
    public void setFeedbackMessage(String message, boolean isSuccess, boolean isError) {
        feedbackBannerLabel.setText(message);
        if (isSuccess) {
            feedbackBannerLabel.setOpaque(true);
            feedbackBannerLabel.setBackground(STATUS_SUCCESS_BG);
            feedbackBannerLabel.setForeground(STATUS_SUCCESS_FG);
            feedbackBannerLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        } else if (isError) {
            feedbackBannerLabel.setOpaque(true);
            feedbackBannerLabel.setBackground(STATUS_ERROR_BG);
            feedbackBannerLabel.setForeground(STATUS_ERROR_FG);
            feedbackBannerLabel.setBorder(new EmptyBorder(4, 8, 4, 8));
        } else {
            feedbackBannerLabel.setOpaque(false);
            feedbackBannerLabel.setForeground(TEXT_SECONDARY);
            feedbackBannerLabel.setBorder(null);
        }
    }

    /**
     * Actualiza el contador de registros mostrado encima de la tabla.
     */
    public void updateRecordCount(int count) {
        recordCountLabel.setText(count == 1 ? "1 record" : count + " records");
    }

    public JPanel getRootPanel() {
        return rootPanel;
    }

    public JButton getSaveEmployeeButton() {
        return saveEmployeeButton;
    }

    public JButton getClearFormButton() {
        return clearFormButton;
    }

    public JTable getEmployeesTable() {
        return employeesTable;
    }

    public DefaultTableModel getTableModel() {
        return tableModel;
    }

    /**
     * Punto de entrada independiente para previsualizar la ventana del Escenario 2.
     */
    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se mantiene el Look and Feel por defecto si falla el del sistema
            }

            JFrame frame = new JFrame("Oracle HR RBAC Client — Scenario 2");
            frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
            frame.setContentPane(new Scenario2EmployeeInsertForm().getRootPanel());
            frame.setSize(1200, 760);
            frame.setMinimumSize(new Dimension(1024, 680));
            frame.setLocationRelativeTo(null);
            frame.setVisible(true);
        });
    }
}

