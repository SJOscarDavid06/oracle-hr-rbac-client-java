package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Interfaz gráfica para el Escenario 3: empleados y el nombre completo de su manager.
 *
 * <p>La pantalla no contiene JDBC: recibe los datos a través de {@link DataProvider}.
 * Buscar "TODO CONSULTAS" para ver dónde se conecta el acceso a datos.
 */
public class Scenario3EmployeeManagerForm implements ScenarioScreen {

    /** Una fila del resultado. Si no tiene manager, managerId es null. */
    public record EmployeeManagerRow(int employeeId, String employeeName, String jobId,
                                     Integer managerId, String managerName) {
    }

    // TODO CONSULTAS (Escenario 3): implementar esta interfaz con la consulta de empleados
    // y el nombre completo de su manager (self-join de HR.EMPLOYEES).
    @FunctionalInterface
    public interface DataProvider {
        List<EmployeeManagerRow> findEmployeesWithManager() throws Exception;
    }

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
    private JPanel queryCardPanel;
    private JLabel querySectionTitleLabel;
    private JLabel querySubtitleLabel;
    private JPanel queryActionsPanel;
    private JLabel feedbackBannerLabel;
    private JButton clearTableButton;
    private JButton loadEmployeesButton;

    private JPanel tableCardPanel;
    private JLabel tableSectionTitleLabel;
    private JLabel recordCountLabel;
    private JScrollPane tableScrollPane;
    private JTable employeesTable;

    private DefaultTableModel tableModel;
    private DataProvider dataProvider;

    // TODO CONSULTAS (Escenario 3): texto que muestra "Inspect SQL / Session".
    // Se asigna con setSqlPreview(...) desde ScreenNavigator.
    private String sqlPreview = "-- The query for this scenario has not been connected yet.";

    public Scenario3EmployeeManagerForm() {
        applyThemeStyling();
        initializeTable();
        registerUiActions();
    }

    private void applyThemeStyling() {
        // El diseñador toma "&" como marca de atajo y lo quita del texto; por eso se asigna aquí
        navScenario1Button.setText("Scenario 1: Employees & City");
        navScenario3Button.setText("Scenario 3: Employees & Manager");
        headerTitleLabel.setText("Scenario 3 — Employees & Manager");

        UiTheme.styleLayout(headerPanel, sessionBadgePanel, queryCardPanel, tableCardPanel);
        UiTheme.handCursor(navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button,
                inspectSqlButton, clearTableButton, loadEmployeesButton);
        UiTheme.primaryHover(loadEmployeesButton);
    }

    private void initializeTable() {
        String[] columns = {"ID", "Employee", "Job ID", "Manager ID", "Manager"};
        Class<?>[] columnClasses = {Integer.class, String.class, String.class, Integer.class, String.class};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                // Permite ordenar los números como números y no como texto
                return columnClasses[column];
            }
        };
        UiTheme.styleTable(employeesTable, tableScrollPane, tableModel);
        updateRecordCount(0);
    }

    private void registerUiActions() {
        loadEmployeesButton.addActionListener(e -> loadEmployees());
        clearTableButton.addActionListener(e -> {
            setRows(List.of());
            setFeedbackMessage("Results cleared.", false, false);
        });
        inspectSqlButton.addActionListener(e -> UiTheme.showSql(rootPanel, 3, sqlPreview));
    }

    /** Pide las filas al proveedor en segundo plano para no bloquear la ventana. */
    public void loadEmployees() {
        if (dataProvider == null) {
            setFeedbackMessage("Data access for this scenario is not connected yet.", false, true);
            return;
        }
        DataProvider provider = dataProvider;
        setLoading(true);
        setFeedbackMessage("Loading employees...", false, false);

        new SwingWorker<List<EmployeeManagerRow>, Void>() {
            @Override
            protected List<EmployeeManagerRow> doInBackground() throws Exception {
                return provider.findEmployeesWithManager();
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    setRows(get());
                    setFeedbackMessage("Employees loaded.", true, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    // Se descartan los resultados anteriores para no mostrarlos como actuales
                    setRows(List.of());
                    setFeedbackMessage("Could not load employees: " + e.getCause().getMessage(), false, true);
                }
            }
        }.execute();
    }

    private void setLoading(boolean loading) {
        loadEmployeesButton.setEnabled(!loading);
        clearTableButton.setEnabled(!loading);
        rootPanel.setCursor(Cursor.getPredefinedCursor(loading ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    /** Reemplaza el contenido de la tabla. */
    public void setRows(List<EmployeeManagerRow> rows) {
        tableModel.setRowCount(0);
        for (EmployeeManagerRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.employeeId(), row.employeeName(), row.jobId(), row.managerId(), row.managerName()
            });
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

    public void setFeedbackMessage(String message, boolean isSuccess, boolean isError) {
        UiTheme.feedback(feedbackBannerLabel, message, isSuccess, isError);
    }

    private void updateRecordCount(int count) {
        recordCountLabel.setText(UiTheme.recordCount(count));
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

    /** Punto de entrada independiente: abre la aplicación en el Escenario 3. */
    public static void main(String[] args) {
        ScreenNavigator.launch(3);
    }
}
