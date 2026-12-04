package ui;

import dao.CatalogDao;
import dao.EmployeeDao;
import dao.ReportDao;
import dao.Seniority;
import db.Database;
import db.DatabaseConfig;
import db.SqlErrors;
import model.ManagerFilter;
import model.NewEmployee;
import model.Option;
import model.ReportFilter;
import ui.Scenario1EmployeeCityForm.EmployeeCityRow;
import ui.Scenario2EmployeeInsertForm.Catalogs;
import ui.Scenario3EmployeeManagerForm.EmployeeManagerRow;
import ui.Scenario4EmployeeReportForm.EmployeeReportRow;
import ui.Scenario5ManagerAnalyticsForm.ManagerRow;

import javax.swing.*;
import javax.swing.event.AncestorEvent;
import javax.swing.event.AncestorListener;
import java.awt.*;
import java.math.BigDecimal;
import java.sql.SQLException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Supplier;

/**
 * Ventana única de la aplicación y navegación entre escenarios.
 *
 * <p>Las pantallas no se conocen entre sí. Para agregar un escenario:
 * <ol>
 *     <li>Crear su par .form + .java e implementar {@link ScenarioScreen}.</li>
 *     <li>Registrarlo en el constructor de esta clase.</li>
 * </ol>
 */
public class ScreenNavigator {

    private final JFrame frame = new JFrame();
    private final Database database;
    private final EmployeeDao employeeDao;
    private final CatalogDao catalogDao;
    private final ReportDao reportDao;
    private final Map<Integer, Supplier<ScenarioScreen>> factories = new HashMap<>();
    // Cada pantalla se crea una sola vez para conservar sus datos al cambiar de escenario
    private final Map<Integer, ScenarioScreen> screens = new HashMap<>();

    private ScreenNavigator(Database database) {
        this.database = database;
        this.employeeDao = database == null ? null : new EmployeeDao(database);
        this.catalogDao = database == null ? null : new CatalogDao(database);
        this.reportDao = database == null ? null : new ReportDao(database);

        factories.put(1, this::createScenario1);
        factories.put(2, this::createScenario2);
        factories.put(3, this::createScenario3);
        factories.put(4, this::createScenario4);
        factories.put(5, this::createScenario5);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1200, 760);
        frame.setMinimumSize(new Dimension(1024, 680));
        frame.setLocationRelativeTo(null);
    }

    private ScenarioScreen createScenario1() {
        Scenario1EmployeeCityForm form = new Scenario1EmployeeCityForm();
        form.setSqlPreview(EmployeeDao.EMPLOYEES_CITY_SQL);
        if (database != null) {
            form.setSessionUser(database.getSessionUser());
            form.setDataProvider(() -> toEmployeeCityRows(employeeDao.employeesWithCity()));
            form.loadEmployees();
        }
        return form;
    }

    private ScenarioScreen createScenario2() {
        Scenario2EmployeeInsertForm form = new Scenario2EmployeeInsertForm();
        form.setSqlPreview(EmployeeDao.INSERT_SQL + "\n\n-- Query table:\n" + EmployeeDao.LIST_SQL);
        if (database != null) {
            form.setSessionUser(database.getSessionUser());
            form.setDataProvider(new Scenario2EmployeeInsertForm.DataProvider() {
                @Override
                public Catalogs loadCatalogs() throws Exception {
                    return new Catalogs(
                            catalogDao.jobs(),
                            catalogDao.departments(),
                            catalogDao.managers()
                    );
                }

                @Override
                public List<Object[]> findAllEmployees() throws Exception {
                    return employeeDao.allEmployees();
                }

                @Override
                public int insertEmployee(NewEmployee employee) throws Exception {
                    return employeeDao.insert(employee);
                }
            });
            form.loadInitialData();
        }
        return form;
    }

    private ScenarioScreen createScenario3() {
        Scenario3EmployeeManagerForm form = new Scenario3EmployeeManagerForm();
        form.setSqlPreview(EmployeeDao.EMPLOYEES_MANAGER_SQL);
        if (database != null) {
            form.setSessionUser(database.getSessionUser());
            form.setDataProvider(() -> toEmployeeManagerRows(employeeDao.employeesWithManager()));
            form.loadEmployees();
        }
        return form;
    }

    private ScenarioScreen createScenario4() {
        Scenario4EmployeeReportForm form = new Scenario4EmployeeReportForm();
        ReportDao.Query initialQuery = ReportDao.employeeReportQuery(new ReportFilter(null, null, null, null));
        form.setSqlPreview(initialQuery.sql());
        if (database != null) {
            form.setSessionUser(database.getSessionUser());
            form.setDataProvider(new Scenario4EmployeeReportForm.DataProvider() {
                @Override
                public List<Option<Integer>> findDepartments() throws Exception {
                    return catalogDao.departments();
                }

                @Override
                public List<Option<String>> findCities() throws Exception {
                    return catalogDao.cities();
                }

                @Override
                public List<EmployeeReportRow> findEmployees(ReportFilter filter) throws Exception {
                    form.setSqlPreview(ReportDao.employeeReportQuery(filter).sql());
                    return toEmployeeReportRows(reportDao.employeeReport(filter));
                }
            });
        }
        return form;
    }

    private ScenarioScreen createScenario5() {
        Scenario5ManagerAnalyticsForm form = new Scenario5ManagerAnalyticsForm();
        form.setSqlPreview(ReportDao.managerReportQuery(
                new ManagerFilter(null, null)).sql());
        if (database != null) {
            form.setSessionUser(database.getSessionUser());
            form.setDataProvider(filter -> {
                form.setSqlPreview(ReportDao.managerReportQuery(filter).sql());
                return toManagerRows(reportDao.managerReport(filter));
            });
        }
        return form;
    }

    private static List<EmployeeCityRow> toEmployeeCityRows(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new EmployeeCityRow(
                        asText(row[0]),
                        asText(row[1]),
                        asText(row[2])
                ))
                .toList();
    }

    private static String asText(Object value) {
        return value == null ? null : value.toString();
    }

    private static List<EmployeeManagerRow> toEmployeeManagerRows(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new EmployeeManagerRow(
                        asInteger(row[0]),
                        asText(row[1]),
                        asText(row[2]),
                        asNullableInteger(row[3]),
                        asText(row[4])
                ))
                .toList();
    }

    private static List<EmployeeReportRow> toEmployeeReportRows(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new EmployeeReportRow(
                        asText(row[0]),
                        asText(row[1]),
                        asText(row[2]),
                        asText(row[3]),
                        asBigDecimal(row[4]),
                        (Seniority) row[5]
                ))
                .toList();
    }

    private static List<ManagerRow> toManagerRows(List<Object[]> rows) {
        return rows.stream()
                .map(row -> new ManagerRow(
                        asInteger(row[0]),
                        asText(row[1]),
                        asInteger(row[2]),
                        asBigDecimal(row[3]),
                        asText(row[4]),
                        asBigDecimal(row[5])
                ))
                .toList();
    }

    private static int asInteger(Object value) {
        return value instanceof Number number ? number.intValue() : Integer.parseInt(value.toString());
    }

    private static Integer asNullableInteger(Object value) {
        return value == null ? null : asInteger(value);
    }

    private static BigDecimal asBigDecimal(Object value) {
        if (value == null) {
            return null;
        }
        if (value instanceof BigDecimal decimal) {
            return decimal;
        }
        if (value instanceof Number number) {
            return new BigDecimal(number.toString());
        }
        return new BigDecimal(value.toString());
    }

    /** Abre la aplicación en el escenario indicado. */
    public static void launch(int scenario) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se mantiene el Look and Feel por defecto si falla el del sistema
            }

            Database database = promptForDatabase(DatabaseConfig.load());
            ScreenNavigator navigator = new ScreenNavigator(database);
            navigator.show(scenario);
            navigator.frame.setVisible(true);
        });
    }

    /**
     * Solicita la contraseña (y permite ajustar URL/usuario) hasta lograr conexión o cancelar.
     */
    private static Database promptForDatabase(DatabaseConfig config) {
        JTextField urlField = new JTextField(config.url(), 28);
        JTextField userField = new JTextField(config.user(), 28);
        JPasswordField passwordField = new JPasswordField(28);
        JLabel errorLabel = new JLabel(" ");
        errorLabel.setForeground(Color.decode("#991B1B"));

        // Enfoca el campo de contraseña al abrir el diálogo
        passwordField.addAncestorListener(new AncestorListener() {
            @Override
            public void ancestorAdded(AncestorEvent event) {
                SwingUtilities.invokeLater(passwordField::requestFocusInWindow);
            }

            @Override
            public void ancestorRemoved(AncestorEvent event) {
            }

            @Override
            public void ancestorMoved(AncestorEvent event) {
            }
        });

        JPanel panel = new JPanel(new GridBagLayout());
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.insets = new Insets(4, 4, 4, 4);
        gbc.anchor = GridBagConstraints.WEST;

        gbc.gridx = 0;
        gbc.gridy = 0;
        panel.add(new JLabel("JDBC URL:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(urlField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 1;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("User:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(userField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 2;
        gbc.fill = GridBagConstraints.NONE;
        panel.add(new JLabel("Password:"), gbc);
        gbc.gridx = 1;
        gbc.fill = GridBagConstraints.HORIZONTAL;
        panel.add(passwordField, gbc);

        gbc.gridx = 0;
        gbc.gridy = 3;
        gbc.gridwidth = 2;
        panel.add(errorLabel, gbc);

        String[] options = {"Connect", "Cancel"};
        while (true) {
            int choice = JOptionPane.showOptionDialog(
                    null,
                    panel,
                    "Oracle HR RBAC — Database Login",
                    JOptionPane.OK_CANCEL_OPTION,
                    JOptionPane.PLAIN_MESSAGE,
                    null,
                    options,
                    options[0]
            );
            if (choice != 0) {
                return null;
            }
            char[] passwordChars = passwordField.getPassword();
            try {
                return Database.connect(
                        urlField.getText().trim(),
                        userField.getText().trim(),
                        new String(passwordChars)
                );
            } catch (SQLException e) {
                errorLabel.setText(SqlErrors.describe(e));
                passwordField.setText("");
            } finally {
                Arrays.fill(passwordChars, '\0');
            }
        }
    }

    private void show(int scenario) {
        ScenarioScreen screen = screens.computeIfAbsent(scenario, this::createScreen);
        frame.setContentPane(screen.getRootPanel());
        frame.setTitle("Oracle HR RBAC Client — Scenario " + scenario);
        frame.revalidate();
        frame.repaint();
    }

    private ScenarioScreen createScreen(int scenario) {
        ScenarioScreen screen = factories.get(scenario).get();
        JButton[] buttons = screen.getNavigationButtons();
        for (int i = 0; i < buttons.length; i++) {
            int target = i + 1;
            // Los botones de escenarios aún no registrados quedan sin acción
            if (target != scenario && factories.containsKey(target)) {
                buttons[i].addActionListener(e -> show(target));
            }
        }
        return screen;
    }
}
