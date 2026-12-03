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
        factories.put(2, Scenario2EmployeeInsertForm::new);

        frame.setDefaultCloseOperation(WindowConstants.EXIT_ON_CLOSE);
        frame.setSize(1200, 760);
        frame.setMinimumSize(new Dimension(1024, 680));
        frame.setLocationRelativeTo(null);
    }

    private ScenarioScreen createScenario1() {
        Scenario1EmployeeCityForm form = new Scenario1EmployeeCityForm();
        // Pendiente: conectar aquí el acceso a datos con form.setDataProvider(...)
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
