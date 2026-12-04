package ui;

import dao.Seniority;
import model.InputValidator;
import model.Option;
import model.ReportFilter;
import model.ValidationException;

import javax.swing.*;
import javax.swing.table.DefaultTableModel;
import java.awt.*;
import java.math.BigDecimal;
import java.util.List;
import java.util.concurrent.ExecutionException;

/**
 * Interfaz gráfica para el Escenario 4: reporte de empleados con filtros combinados.
 *
 * <p>La pantalla no contiene JDBC: recibe los datos a través de {@link DataProvider}.
 * Buscar "TODO CONSULTAS" para ver dónde se conecta el acceso a datos.
 */
public class Scenario4EmployeeReportForm implements ScenarioScreen {

    /** Una fila del reporte. Departamento, ciudad, manager y salario pueden ser null. */
    public record EmployeeReportRow(String employeeName, String departmentName, String city,
                                    String managerName, BigDecimal salary, Seniority seniority) {
    }

    // TODO CONSULTAS (Escenario 4): implementar esta interfaz.
    public interface DataProvider {

        /** Departamentos para el filtro: id = department_id, label = texto visible. */
        List<Option<Integer>> findDepartments() throws Exception;

        /** Ciudades para el filtro: id = city, label = texto visible. */
        List<Option<String>> findCities() throws Exception;

        /**
         * Reporte con filtros combinados. Cada campo null del filtro significa "sin filtrar".
         * Los valores deben enviarse como parámetros (?), nunca concatenados en el SQL.
         */
        List<EmployeeReportRow> findEmployees(ReportFilter filter) throws Exception;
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
    private JLabel departmentLabel;
    private JComboBox<Option<Integer>> departmentComboBox;
    private JLabel cityLabel;
    private JComboBox<Option<String>> cityComboBox;
    private JLabel minSalaryLabel;
    private JTextField minSalaryField;
    private JLabel maxSalaryLabel;
    private JTextField maxSalaryField;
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

    // TODO CONSULTAS (Escenario 4): texto que muestra "Inspect SQL / Session".
    // Se asigna con setSqlPreview(...) desde ScreenNavigator.
    private String sqlPreview = "-- The query for this scenario has not been connected yet.";

    public Scenario4EmployeeReportForm() {
        applyThemeStyling();
        initializeComboBoxes();
        initializeTable();
        registerUiActions();
    }

    private void applyThemeStyling() {
        // El diseñador toma "&" como marca de atajo y lo quita del texto; por eso se asigna aquí
        navScenario1Button.setText("Scenario 1: Employees & City");
        navScenario3Button.setText("Scenario 3: Employees & Manager");

        UiTheme.styleLayout(headerPanel, sessionBadgePanel, queryCardPanel, tableCardPanel);
        UiTheme.styleTextFields(minSalaryField, maxSalaryField);
        UiTheme.styleComboBoxes(departmentComboBox, cityComboBox);
        UiTheme.handCursor(navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button,
                inspectSqlButton, clearTableButton, applyFiltersButton);
        UiTheme.primaryHover(applyFiltersButton);
    }

    /** Deja los selectores solo con "All"; las opciones reales llegan del proveedor. */
    private void initializeComboBoxes() {
        setFilterOptions(List.of(), List.of());
    }

    /** Reemplaza las opciones de los filtros, conservando "All" en primer lugar. */
    public void setFilterOptions(List<Option<Integer>> departments, List<Option<String>> cities) {
        fill(departmentComboBox, "All departments", departments);
        fill(cityComboBox, "All cities", cities);
    }

    private static <T> void fill(JComboBox<Option<T>> combo, String allLabel, List<Option<T>> options) {
        DefaultComboBoxModel<Option<T>> model = new DefaultComboBoxModel<>();
        model.addElement(new Option<>(null, allLabel));
        options.forEach(model::addElement);
        combo.setModel(model);
    }

    private void initializeTable() {
        String[] columns = {"Employee", "Department", "City", "Manager", "Salary", "Seniority"};
        Class<?>[] columnClasses = {
                String.class, String.class, String.class, String.class, BigDecimal.class, Seniority.class
        };

        tableModel = new DefaultTableModel(columns, 0) {
            @Override
            public boolean isCellEditable(int row, int column) {
                return false;
            }

            @Override
            public Class<?> getColumnClass(int column) {
                // Permite ordenar salario y antigüedad por valor y no como texto
                return columnClasses[column];
            }
        };
        UiTheme.styleTable(employeesTable, tableScrollPane, tableModel);
        updateRecordCount(0);
    }

    private void registerUiActions() {
        applyFiltersButton.addActionListener(e -> runReport());
        clearTableButton.addActionListener(e -> {
            departmentComboBox.setSelectedIndex(0);
            cityComboBox.setSelectedIndex(0);
            minSalaryField.setText("");
            maxSalaryField.setText("");
            setRows(List.of());
            setFeedbackMessage("Filters cleared.", false, false);
        });
        inspectSqlButton.addActionListener(e -> UiTheme.showSql(rootPanel, 4, sqlPreview));
    }

    /** Valida los filtros y pide el reporte en segundo plano. */
    public void runReport() {
        ReportFilter filter;
        try {
            filter = InputValidator.reportFilter(
                    departmentComboBox.getItemAt(departmentComboBox.getSelectedIndex()).id(),
                    cityComboBox.getItemAt(cityComboBox.getSelectedIndex()).id(),
                    minSalaryField.getText(),
                    maxSalaryField.getText());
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
        setFeedbackMessage("Running report...", false, false);

        new SwingWorker<List<EmployeeReportRow>, Void>() {
            @Override
            protected List<EmployeeReportRow> doInBackground() throws Exception {
                return provider.findEmployees(filter);
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    setRows(get());
                    setFeedbackMessage("Report loaded.", true, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    // Se descartan los resultados anteriores para no mostrarlos como actuales
                    setRows(List.of());
                    setFeedbackMessage("Could not load the report: " + e.getCause().getMessage(), false, true);
                }
            }
        }.execute();
    }

    private void loadFilterOptions(DataProvider provider) {
        setLoading(true);
        setFeedbackMessage("Loading filter options...", false, false);

        new SwingWorker<Void, Void>() {
            private List<Option<Integer>> departments;
            private List<Option<String>> cities;

            @Override
            protected Void doInBackground() throws Exception {
                departments = provider.findDepartments();
                cities = provider.findCities();
                return null;
            }

            @Override
            protected void done() {
                setLoading(false);
                try {
                    get();
                    setFilterOptions(departments, cities);
                    setFeedbackMessage("Ready to run the report.", false, false);
                } catch (InterruptedException e) {
                    Thread.currentThread().interrupt();
                } catch (ExecutionException e) {
                    setFeedbackMessage("Could not load filter options: " + e.getCause().getMessage(), false, true);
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
    public void setRows(List<EmployeeReportRow> rows) {
        tableModel.setRowCount(0);
        for (EmployeeReportRow row : rows) {
            tableModel.addRow(new Object[]{
                    row.employeeName(), row.departmentName(), row.city(),
                    row.managerName(), row.salary(), row.seniority()
            });
        }
        updateRecordCount(rows.size());
    }

    /** Conecta el acceso a datos y carga las opciones de los filtros. */
    public void setDataProvider(DataProvider dataProvider) {
        this.dataProvider = dataProvider;
        if (dataProvider != null) {
            loadFilterOptions(dataProvider);
        }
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

    /** Punto de entrada independiente: abre la aplicación en el Escenario 4. */
    public static void main(String[] args) {
        ScreenNavigator.launch(4);
    }
}
