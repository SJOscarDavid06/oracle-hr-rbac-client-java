package ui;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.util.List;
import java.util.concurrent.ExecutionException;

//Interfaz gráfica para el Escenario 1: empleados y la ciudad donde trabajan.

public class Scenario1EmployeeCityForm implements ScenarioScreen {

    public record EmployeeCityRow(int employeeId, String employeeName, String departmentName, String city) {
    }

    @FunctionalInterface
    public interface DataProvider {
        List<EmployeeCityRow> findEmployeesWithCity() throws Exception;
    }


    /** Texto mostrado en las celdas sin valor. */
    private static final String EMPTY_CELL = "—";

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
    private String sqlPreview = "-- The query for this scenario has not been implemented yet.";

    public Scenario1EmployeeCityForm() {
        applyThemeStyling();
        initializeEmployeesTable();
        registerUiActions();
    }

    /**
     * Aplica el estilo visual compartido.
     */
    private void applyThemeStyling() {
        headerTitleLabel.setText("Scenario 1 — Employees & City");
        UiTheme.styleShell(headerPanel, sessionBadgePanel, inspectSqlButton, 1,
                navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button);
        UiTheme.accentCard(queryCardPanel);
        UiTheme.plainCard(tableCardPanel);
        UiTheme.secondaryButton(clearTableButton);
        UiTheme.primaryButton(loadEmployeesButton);
    }

    /**
     * Configura las columnas, el renderizador y el estilo de la tabla de resultados.
     */
    private void initializeEmployeesTable() {
        String[] columns = {"ID", "Employee", "Department", "City"};

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                // El ID se ordena como número y no como texto
                return column == 0 ? Integer.class : String.class;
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

        inspectSqlButton.addActionListener(e -> UiTheme.showSql(rootPanel, 1, sqlPreview));
    }

    /**
     * Pide las filas al proveedor en segundo plano para no bloquear la ventana.
     */
    public void loadEmployees() {
        if (dataProvider == null) {
            setFeedbackMessage("Data access for this scenario is not connected yet.", false, true);
            return;
        }
        DataProvider provider = dataProvider;
        setLoading(true);
        setFeedbackMessage("Loading employees...", false, false);

        new SwingWorker<List<EmployeeCityRow>, Void>() {
            @Override
            protected List<EmployeeCityRow> doInBackground() throws Exception {
                return provider.findEmployeesWithCity();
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

    /**
     * Reemplaza el contenido de la tabla.
     */
    public void setRows(List<EmployeeCityRow> rows) {
        tableModel.setRowCount(0);
        for (EmployeeCityRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.employeeId(), row.employeeName(), row.departmentName(), row.city()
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

    /**
     * Actualiza el mensaje de retroalimentación.
     */
    public void setFeedbackMessage(String message, boolean isSuccess, boolean isError) {
        UiTheme.feedback(feedbackBannerLabel, message, isSuccess, isError);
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
     * Punto de entrada independiente: abre la aplicación en el Escenario 1.
     */
    public static void main(String[] args) {
        ScreenNavigator.launch(1);
    }
}
