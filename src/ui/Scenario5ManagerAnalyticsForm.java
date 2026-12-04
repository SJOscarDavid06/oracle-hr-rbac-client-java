package ui;

import model.InputValidator;
import model.ManagerFilter;
import model.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Interfaz gráfica para el Escenario 5: agregados por manager.
 *
 * <p>La pantalla no contiene JDBC: recibe los datos a través de {@link DataProvider}.
 * Buscar "TODO CONSULTAS" para ver dónde se conecta el acceso a datos.
 */
public class Scenario5ManagerAnalyticsForm implements ScenarioScreen {

    /** Una fila por manager. Si hay empate en el salario más alto, topPaidEmployee lista los nombres. */
    public record ManagerRow(int managerId, String managerName, int teamSize,
                             BigDecimal averageSalary, String topPaidEmployee, BigDecimal topSalary) {
    }

    // TODO CONSULTAS (Escenario 5): implementar esta interfaz con los agregados por manager.
    @FunctionalInterface
    public interface DataProvider {

        /**
         * Cada campo null del filtro significa "sin filtrar". Los mínimos son sobre el grupo
         * (HAVING) y los valores deben enviarse como parámetros (?).
         */
        List<ManagerRow> findManagers(ManagerFilter filter) throws Exception;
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
    private JPanel filtersPanel;
    private JLabel minEmployeesLabel;
    private JTextField minEmployeesField;
    private JLabel minAverageSalaryLabel;
    private JTextField minAverageSalaryField;
    private JPanel queryActionsPanel;
    private JLabel feedbackBannerLabel;
    private JButton clearTableButton;
    private JButton applyFiltersButton;

    private JPanel tableCardPanel;
    private JLabel tableSectionTitleLabel;
    private JLabel recordCountLabel;
    private JScrollPane tableScrollPane;
    private JTable employeesTable;

    private DefaultTableModel tableModel;
    private DataProvider dataProvider;

    // TODO CONSULTAS (Escenario 5): texto que muestra "Inspect SQL / Session".
    // Se asigna con setSqlPreview(...) desde ScreenNavigator.
    private String sqlPreview = "-- The query for this scenario has not been connected yet.";

    public Scenario5ManagerAnalyticsForm() {
        applyThemeStyling();
        initializeTable();
        registerUiActions();
    }

    private void applyThemeStyling() {
        // El diseñador toma "&" como marca de atajo y lo quita del texto; por eso se asigna aquí
        navScenario1Button.setText("Scenario 1: Employees & City");
        navScenario3Button.setText("Scenario 3: Employees & Manager");

        UiTheme.styleLayout(headerPanel, sessionBadgePanel, queryCardPanel, tableCardPanel);
        UiTheme.styleTextFields(minEmployeesField, minAverageSalaryField);
        UiTheme.handCursor(navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button,
                inspectSqlButton, clearTableButton, applyFiltersButton);
        UiTheme.primaryHover(applyFiltersButton);
    }

    private void initializeTable() {
        String[] columns = {
                "Manager ID", "Manager", "Team Size", "Average Salary", "Top Paid Employee", "Top Salary"
        };
        Class<?>[] columnClasses = {
                Integer.class, String.class, Integer.class, BigDecimal.class, String.class, BigDecimal.class
        };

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
        applyFiltersButton.addActionListener(e -> runAnalysis());
        clearTableButton.addActionListener(e -> {
            minEmployeesField.setText("");
            minAverageSalaryField.setText("");
            setRows(List.of());
            setFeedbackMessage("Filters cleared.", false, false);
        });
        inspectSqlButton.addActionListener(e -> UiTheme.showSql(rootPanel, 5, sqlPreview));
    }

    /** Valida los filtros y pide los datos en segundo plano. */
    public void runAnalysis() {
        ManagerFilter filter;
        try {
            filter = InputValidator.managerFilter(
                    minEmployeesField.getText(), minAverageSalaryField.getText());
        } catch (ValidationException e) {
            setRows(List.of());
            setFeedbackMessage(e.getMessage(), false, true);
            return;
        }
        if (dataProvider == null) {
            setFeedbackMessage("Data access for this scenario is not connected yet.", false, true);
            return;
        }
        DataProvider provider = dataProvider;
        setLoading(true);
        setFeedbackMessage("Running analysis...", false, false);

        new SwingWorker<List<ManagerRow>, Void>() {
            @Override
            protected List<ManagerRow> doInBackground() throws Exception {
                return provider.findManagers(filter);
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    setRows(get());
                    setFeedbackMessage("Managers loaded.", true, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    // Se descartan los resultados anteriores para no mostrarlos como actuales
                    setRows(List.of());
                    setFeedbackMessage("Could not load managers: " + e.getCause().getMessage(), false, true);
                }
            }
        }.execute();
    }

    private void setLoading(boolean loading) {
        applyFiltersButton.setEnabled(!loading);
        clearTableButton.setEnabled(!loading);
        rootPanel.setCursor(Cursor.getPredefinedCursor(loading ? Cursor.WAIT_CURSOR : Cursor.DEFAULT_CURSOR));
    }

    /** Reemplaza el contenido de la tabla. */
    public void setRows(List<ManagerRow> rows) {
        tableModel.setRowCount(0);
        for (ManagerRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.managerId(), row.managerName(), row.teamSize(),
                    row.averageSalary(), row.topPaidEmployee(), row.topSalary()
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

    /** Punto de entrada independiente: abre la aplicación en el Escenario 5. */
    public static void main(String[] args) {
        ScreenNavigator.launch(5);
    }
}
