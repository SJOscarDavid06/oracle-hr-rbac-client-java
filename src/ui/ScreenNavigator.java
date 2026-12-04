package ui;

import javax.swing.*;
import java.awt.*;
import java.util.HashMap;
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
    private final Map<Integer, Supplier<ScenarioScreen>> factories = new HashMap<>();
    // Cada pantalla se crea una sola vez para conservar sus datos al cambiar de escenario
    private final Map<Integer, ScenarioScreen> screens = new HashMap<>();

    private ScreenNavigator() {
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

    /*
     * TODO CONSULTAS: los métodos createScenarioN son el punto donde se conecta cada pantalla
     * con la base de datos. En los paquetes db y dao ya hay código de apoyo:
     *
     *   Database database = Database.connect(url, user, password); // una sola vez, al iniciar
     *   (url y user salen de DatabaseConfig.load(); la contraseña se debe pedir al usuario)
     *
     * Después, en cada método:
     *   form.setDataProvider(...);                       // de dónde salen los datos
     *   form.setSqlPreview(...);                         // SQL de "Inspect SQL / Session"
     *   form.setSessionUser(database.getSessionUser());  // indicador de sesión
     * Para mensajes de error de Oracle más claros está SqlErrors.describe(error).
     *
     * Falta además agregar lib/ojdbc11.jar a las dependencias del módulo en IntelliJ.
     */

    private ScenarioScreen createScenario1() {
        Scenario1EmployeeCityForm form = new Scenario1EmployeeCityForm();
        // TODO CONSULTAS (Escenario 1): empleados y ciudad donde trabajan.
        // Disponible: EmployeeDao.employeesWithCity() y EmployeeDao.EMPLOYEES_CITY_SQL
        // Columnas (mismo orden que EmployeeCityRow): id, empleado, departamento, ciudad
        return form;
    }

    private ScenarioScreen createScenario2() {
        Scenario2EmployeeInsertForm form = new Scenario2EmployeeInsertForm();
        // TODO CONSULTAS (Escenario 2): alta de empleados.
        // Disponible: CatalogDao.jobs(), departments() y managers() para loadCatalogs();
        // EmployeeDao.allEmployees() para findAllEmployees() (convertir hire_date a texto,
        // porque esa columna de la tabla es String y ordenarla fallaría con LocalDate);
        // EmployeeDao.insert(employee) para insertEmployee(); EmployeeDao.INSERT_SQL.
        // Después de setDataProvider(...) llamar a form.loadInitialData().
        return form;
    }

    private ScenarioScreen createScenario3() {
        Scenario3EmployeeManagerForm form = new Scenario3EmployeeManagerForm();
        // TODO CONSULTAS (Escenario 3): empleados y su manager.
        // Disponible: EmployeeDao.employeesWithManager() y EmployeeDao.EMPLOYEES_MANAGER_SQL
        // Columnas (mismo orden que EmployeeManagerRow): id, empleado, job_id, manager_id, manager
        return form;
    }

    private ScenarioScreen createScenario4() {
        Scenario4EmployeeReportForm form = new Scenario4EmployeeReportForm();
        // TODO CONSULTAS (Escenario 4): reporte de empleados con filtros.
        // Disponible: CatalogDao.departments(), CatalogDao.cities(),
        // ReportDao.employeeReport(filter) y ReportDao.employeeReportQuery(filter).sql()
        // Columnas (mismo orden que EmployeeReportRow):
        // empleado, departamento, ciudad, manager, salario, antigüedad (Seniority)
        return form;
    }

    private ScenarioScreen createScenario5() {
        Scenario5ManagerAnalyticsForm form = new Scenario5ManagerAnalyticsForm();
        // TODO CONSULTAS (Escenario 5): agregados por manager.
        // Disponible: ReportDao.managerReport(filter) y ReportDao.managerReportQuery(filter).sql()
        // Columnas (mismo orden que ManagerRow):
        // manager_id, manager, tamaño del equipo, salario promedio, mejor pagado, salario máximo
        return form;
    }

    /** Abre la aplicación en el escenario indicado. */
    public static void launch(int scenario) {
        SwingUtilities.invokeLater(() -> {
            try {
                UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
            } catch (Exception ignored) {
                // Se mantiene el Look and Feel por defecto si falla el del sistema
            }

            ScreenNavigator navigator = new ScreenNavigator();
            navigator.show(scenario);
            navigator.frame.setVisible(true);
        });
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
