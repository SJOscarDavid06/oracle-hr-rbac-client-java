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
     * Aplica bordes, márgenes internos, cursores y efectos hover acorde a la guía visual.
     */
    private void applyThemeStyling() {
        // El diseñador toma "&" como marca de atajo y lo quita del texto; por eso se asigna aquí
        navScenario1Button.setText("Scenario 1: Employees & City");
        navScenario3Button.setText("Scenario 3: Employees & Manager");
        headerTitleLabel.setText("Scenario 1 — Employees & City");

        queryCardPanel.setBorder(new CompoundBorder(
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

        JButton[] buttons = {
                navScenario1Button, navScenario2Button, navScenario3Button,
                navScenario4Button, navScenario5Button,
                inspectSqlButton, clearTableButton, loadEmployeesButton
        };
        for (JButton button : buttons) {
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }

        loadEmployeesButton.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                loadEmployeesButton.setBackground(COLOR_PRIMARY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                loadEmployeesButton.setBackground(COLOR_PRIMARY);
            }
        });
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
                setHorizontalAlignment(column == 0 ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        employeesTable.setDefaultRenderer(Object.class, cellRenderer);
        employeesTable.setDefaultRenderer(Integer.class, cellRenderer);

        tableScrollPane.getViewport().setBackground(BG_SURFACE);
        updateRecordCount(0);
    }

    private void registerUiActions() {
        loadEmployeesButton.addActionListener(e -> loadEmployees());

        clearTableButton.addActionListener(e -> {
            setRows(List.of());
            setFeedbackMessage("Results cleared.", false, false);
        });

        inspectSqlButton.addActionListener(e -> {
            JTextArea textArea = new JTextArea(sqlPreview);
            textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
            textArea.setEditable(false);
            textArea.setBackground(BG_CANVAS);
            textArea.setBorder(new EmptyBorder(10, 10, 10, 10));
            JOptionPane.showMessageDialog(
                    rootPanel,
                    new JScrollPane(textArea),
                    "Scenario 1 — SQL Statement Preview",
                    JOptionPane.INFORMATION_MESSAGE
            );
        });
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
     * Actualiza el mensaje de retroalimentación de la tarjeta superior.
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
     * Punto de entrada independiente: abre la aplicación en el Escenario 1.
     */
    public static void main(String[] args) {
        ScreenNavigator.launch(1);
    }
}
