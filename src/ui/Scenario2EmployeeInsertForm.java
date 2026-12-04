package ui;

import db.SqlErrors;
import model.InputValidator;
import model.NewEmployee;
import model.Option;
import model.ValidationException;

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
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Interfaz gráfica para el Escenario 2: Inserción de nuevos empleados en HR.EMPLOYEES.
 * Compatible con IntelliJ IDEA Swing UI Designer (vinculada a Scenario2EmployeeInsertForm.form).
 */
public class Scenario2EmployeeInsertForm implements ScenarioScreen {

    public record Catalogs(
            List<Option<String>> jobs,
            List<Option<Integer>> departments,
            List<Option<Integer>> managers) {
    }

    // TODO CONSULTAS (Escenario 2): implementar esta interfaz y conectarla en ScreenNavigator.
    public interface DataProvider {
        Catalogs loadCatalogs() throws Exception;

        List<Object[]> findAllEmployees() throws Exception;

        int insertEmployee(NewEmployee employee) throws Exception;
    }

    private record InitialData(Catalogs catalogs, List<Object[]> employees) {
    }

    private record SaveResult(int generatedId, List<Object[]> employees, Catalogs catalogs) {
    }

    // Colores definidos en la guía de diseño (tema_diseño.md)
    private static final Color BG_CANVAS = Color.decode("#F8FAFC");
    private static final Color BG_SURFACE = Color.decode("#FFFFFF");
    private static final Color BG_TABLE_HEADER = Color.decode("#F1F5F9");
    private static final Color BG_TABLE_ALT = Color.decode("#F8FAFC");
    private static final Color BORDER_SUBTLE = Color.decode("#E2E8F0");
    private static final Color COLOR_PRIMARY = Color.decode("#C74634");
    private static final Color COLOR_PRIMARY_HOVER = Color.decode("#A93828");
    private static final Color TEXT_PRIMARY = Color.decode("#1E293B");
    private static final Color TEXT_SECONDARY = Color.decode("#64748B");
    private static final Color STATUS_SUCCESS_BG = Color.decode("#DCFCE7");
    private static final Color STATUS_SUCCESS_FG = Color.decode("#166534");
    private static final Color STATUS_ERROR_BG = Color.decode("#FEE2E2");
    private static final Color STATUS_ERROR_FG = Color.decode("#991B1B");

    /** Texto mostrado en las celdas sin valor. */
    private static final String EMPTY_CELL = "—";
    private static final String AUTO_ID_PLACEHOLDER = "Auto (EMPLOYEES_SEQ)";
    private static final String DEFAULT_HIRE_DATE = "2026-12-01";

    // Opción explícita para valores nulos en departamento y manager
    public static final String UNASSIGNED_OPTION = "-- Unassigned (NULL) --";
    public static final Option<String> SELECT_JOB_OPTION = new Option<>(null, "-- Select Job --");
    public static final Option<Integer> UNASSIGNED_DEPT_OPTION = new Option<>(null, UNASSIGNED_OPTION);
    public static final Option<Integer> UNASSIGNED_MANAGER_OPTION = new Option<>(null, UNASSIGNED_OPTION);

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
    private JComboBox<Option<String>> jobComboBox;
    private JLabel salaryLabel;
    private JTextField salaryField;
    private JLabel commissionPctLabel;
    private JTextField commissionPctField;
    private JLabel departmentIdLabel;
    private JComboBox<Option<Integer>> departmentComboBox;
    private JLabel managerIdLabel;
    private JComboBox<Option<Integer>> managerComboBox;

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
    private DataProvider dataProvider;
    private String sqlPreview = "-- The query for this scenario has not been implemented yet.";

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
        // El diseñador toma "&" como marca de atajo y lo quita del texto; por eso se asigna aquí
        navScenario1Button.setText("Scenario 1: Employees & City");
        navScenario3Button.setText("Scenario 3: Employees & Manager");
        headerTitleLabel.setText("Scenario 2 — Employee Registration");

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

        // El ID se asigna automáticamente desde HR.EMPLOYEES_SEQ al guardar
        employeeIdField.setEditable(false);
        employeeIdField.setBackground(BG_CANVAS);
        employeeIdField.setForeground(TEXT_SECONDARY);
        employeeIdField.setText(AUTO_ID_PLACEHOLDER);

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
     * Carga las opciones base en los selectores de puesto, departamento y manager.
     */
    private void initializeComboBoxes() {
        applyCatalogs(new Catalogs(List.of(), List.of(), List.of()));
    }

    private void applyCatalogs(Catalogs catalogs) {
        if (catalogs == null) {
            return;
        }
        DefaultComboBoxModel<Option<String>> jobModel = new DefaultComboBoxModel<>();
        jobModel.addElement(SELECT_JOB_OPTION);
        if (catalogs.jobs() != null) {
            catalogs.jobs().forEach(jobModel::addElement);
        }
        jobComboBox.setModel(jobModel);

        DefaultComboBoxModel<Option<Integer>> deptModel = new DefaultComboBoxModel<>();
        deptModel.addElement(UNASSIGNED_DEPT_OPTION);
        if (catalogs.departments() != null) {
            catalogs.departments().forEach(deptModel::addElement);
        }
        departmentComboBox.setModel(deptModel);

        DefaultComboBoxModel<Option<Integer>> managerModel = new DefaultComboBoxModel<>();
        managerModel.addElement(UNASSIGNED_MANAGER_OPTION);
        if (catalogs.managers() != null) {
            catalogs.managers().forEach(managerModel::addElement);
        }
        managerComboBox.setModel(managerModel);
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
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                return switch (column) {
                    case 0, 9, 10 -> Integer.class;
                    case 7, 8 -> BigDecimal.class;
                    default -> String.class;
                };
            }
        };
        employeesTable.setModel(tableModel);
        employeesTable.setAutoCreateRowSorter(true);
        employeesTable.setFillsViewportHeight(true);
        employeesTable.setShowHorizontalLines(true);
        employeesTable.setShowVerticalLines(false);
        employeesTable.setIntercellSpacing(new Dimension(8, 0));

        JTableHeader header = employeesTable.getTableHeader();
        header.setBackground(BG_TABLE_HEADER);
        header.setForeground(TEXT_SECONDARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);

        DefaultTableCellRenderer cellRenderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable table, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Component c = super.getTableCellRendererComponent(
                        table, value == null ? EMPTY_CELL : value, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }

                // Alinear columnas numéricas y monetarias a la derecha (ID, Salary, Comm. %, Manager ID, Dept. ID)
                boolean numericColumn = column == 0 || column == 7 || column == 8 || column == 9 || column == 10;
                setHorizontalAlignment(numericColumn ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        employeesTable.setDefaultRenderer(Object.class, cellRenderer);
        employeesTable.setDefaultRenderer(Integer.class, cellRenderer);
        employeesTable.setDefaultRenderer(Number.class, cellRenderer);

        tableScrollPane.getViewport().setBackground(BG_SURFACE);
        updateRecordCount(0);
    }

    /**
     * Registra acciones de interfaz (guardado, limpieza del formulario y vista previa de SQL).
     */
    private void registerUiActions() {
        saveEmployeeButton.addActionListener(e -> saveEmployee());
        clearFormButton.addActionListener(e -> clearForm());

        inspectSqlButton.addActionListener(e -> {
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
     * Carga en segundo plano los catálogos de selección y el listado actual de empleados.
     */
    public void loadInitialData() {
        if (dataProvider == null) {
            setFeedbackMessage("Data access for this scenario is not connected yet.", false, true);
            return;
        }
        DataProvider provider = dataProvider;
        setLoading(true);
        setFeedbackMessage("Loading catalogs and employees...", false, false);

        new SwingWorker<InitialData, Void>() {
            @Override
            protected InitialData doInBackground() throws Exception {
                return new InitialData(provider.loadCatalogs(), provider.findAllEmployees());
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    InitialData data = get();
                    applyCatalogs(data.catalogs());
                    setRows(data.employees());
                    setFeedbackMessage("Ready to register a new employee.", false, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    setRows(List.of());
                    setFeedbackMessage("Could not load data: " + SqlErrors.describe(e.getCause()), false, true);
                }
            }
        }.execute();
    }

    /**
     * Valida el formulario y registra al nuevo empleado en segundo plano.
     */
    public void saveEmployee() {
        if (dataProvider == null) {
            setFeedbackMessage("Data access for this scenario is not connected yet.", false, true);
            return;
        }

        Option<String> selectedJob = selectedOption(jobComboBox);
        Option<Integer> selectedDept = selectedOption(departmentComboBox);
        Option<Integer> selectedManager = selectedOption(managerComboBox);

        NewEmployee newEmployee;
        try {
            newEmployee = InputValidator.newEmployee(
                    firstNameField.getText(),
                    lastNameField.getText(),
                    emailField.getText(),
                    phoneNumberField.getText(),
                    hireDateField.getText(),
                    selectedJob == null ? null : selectedJob.id(),
                    salaryField.getText(),
                    commissionPctField.getText(),
                    selectedManager == null ? null : selectedManager.id(),
                    selectedDept == null ? null : selectedDept.id()
            );
        } catch (ValidationException ex) {
            setFeedbackMessage(ex.getMessage(), false, true);
            return;
        }

        DataProvider provider = dataProvider;
        setLoading(true);
        setFeedbackMessage("Saving employee...", false, false);

        new SwingWorker<SaveResult, Void>() {
            @Override
            protected SaveResult doInBackground() throws Exception {
                int generatedId = provider.insertEmployee(newEmployee);
                return new SaveResult(generatedId, provider.findAllEmployees(), provider.loadCatalogs());
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    SaveResult result = get();
                    applyCatalogs(result.catalogs());
                    setRows(result.employees());
                    clearForm();
                    employeeIdField.setText(String.valueOf(result.generatedId()));
                    setFeedbackMessage("Employee saved with ID " + result.generatedId() + ".", true, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    Throwable cause = e.getCause();
                    String detail = cause instanceof ValidationException
                            ? cause.getMessage()
                            : SqlErrors.describe(cause);
                    setFeedbackMessage("Could not save employee: " + detail, false, true);
                }
            }
        }.execute();
    }

    private static <T> Option<T> selectedOption(JComboBox<Option<T>> comboBox) {
        int index = comboBox.getSelectedIndex();
        return index >= 0 ? comboBox.getItemAt(index) : null;
    }

    private void setLoading(boolean loading) {
        saveEmployeeButton.setEnabled(!loading);
        clearFormButton.setEnabled(!loading);
        rootPanel.setCursor(Cursor.getPredefinedCursor(loading ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    /**
     * Reemplaza el contenido de la tabla.
     */
    public void setRows(List<Object[]> rows) {
        tableModel.setRowCount(0);
        for (Object[] row : rows) {
            tableModel.addRow(row);
        }
        updateRecordCount(rows.size());
    }

    public void setDataProvider(DataProvider dataProvider) {
        this.dataProvider = dataProvider;
    }

    /** Consulta que se muestra con el botón "Inspect SQL / Session". */
    public void setSqlPreview(String sqlPreview) {
        this.sqlPreview = sqlPreview;
    }

    /** Usuario obtenido con SELECT USER FROM dual. */
    public void setSessionUser(String user) {
        sessionUserLabel.setText("● USER: " + user);
    }

    /**
     * Limpia todos los campos del formulario y restablece los selectores opcionales a NULL.
     */
    public void clearForm() {
        employeeIdField.setText(AUTO_ID_PLACEHOLDER);
        firstNameField.setText("");
        lastNameField.setText("");
        emailField.setText("");
        phoneNumberField.setText("");
        hireDateField.setText(DEFAULT_HIRE_DATE);
        if (jobComboBox.getItemCount() > 0) {
            jobComboBox.setSelectedIndex(0);
        }
        salaryField.setText("");
        commissionPctField.setText("");
        departmentComboBox.setSelectedItem(UNASSIGNED_DEPT_OPTION);
        managerComboBox.setSelectedItem(UNASSIGNED_MANAGER_OPTION);
        setFeedbackMessage("Form cleared. Ready for new entry.", false, false);
    }

    /**
     * Actualiza el mensaje de retroalimentación en el pie del formulario.
     */
    public void setFeedbackMessage(String message, boolean isSuccess, boolean isError) {
        feedbackBannerLabel.setText(message);
        feedbackBannerLabel.setToolTipText(isError ? message : null);
        boolean highlighted = isSuccess || isError;
        feedbackBannerLabel.setOpaque(highlighted);
        feedbackBannerLabel.setBackground(isError ? STATUS_ERROR_BG : STATUS_SUCCESS_BG);
        feedbackBannerLabel.setForeground(
                isError ? STATUS_ERROR_FG : isSuccess ? STATUS_SUCCESS_FG : TEXT_SECONDARY);
        feedbackBannerLabel.setBorder(highlighted ? new EmptyBorder(4, 8, 4, 8) : null);
        feedbackBannerLabel.repaint();
    }

    private void updateRecordCount(int count) {
        recordCountLabel.setText(count == 1 ? "1 record" : count + " records");
    }

    @Override
    public JPanel getRootPanel() {
        return rootPanel;
    }

    @Override
    public JButton[] getNavigationButtons() {
        return new JButton[]{
                navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button
        };
    }

    /**
     * Punto de entrada independiente: abre la aplicación en el Escenario 2.
     */
    public static void main(String[] args) {
        ScreenNavigator.launch(2);
    }
}
