package ui;

import javax.swing.*;
import javax.swing.border.Border;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import javax.swing.plaf.basic.BasicTableHeaderUI;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.List;
import java.util.Locale;

/**
 * Estilo visual compartido por todas las pantallas, según la guía de diseño (tema_diseño.md).
 * Los mismos colores están en los archivos .form como enteros ARGB.
 */
final class UiTheme {

    private static final Color BG_CANVAS = Color.decode("#F4F1EC");
    private static final Color BG_SURFACE = Color.decode("#FFFFFF");
    private static final Color BG_TOPBAR = Color.decode("#134E4A");
    private static final Color BG_TAB_HOVER = Color.decode("#1B655F");
    private static final Color BG_BADGE = Color.decode("#0F3D3A");
    private static final Color BG_TABLE_HEADER = Color.decode("#E3F0EE");
    private static final Color BG_TABLE_ALT = Color.decode("#FAF8F5");
    private static final Color BG_SELECTION = Color.decode("#C7E7E1");
    private static final Color BORDER_SUBTLE = Color.decode("#DDD6CC");
    private static final Color COLOR_PRIMARY = Color.decode("#0F766E");
    private static final Color COLOR_PRIMARY_HOVER = Color.decode("#115E59");
    private static final Color TEXT_PRIMARY = Color.decode("#292524");
    private static final Color TEXT_SECONDARY = Color.decode("#78716C");
    private static final Color TEXT_INVERSE = Color.decode("#FFFFFF");
    private static final Color TEXT_ON_TOPBAR = Color.decode("#CCFBF1");
    private static final Color STATUS_SUCCESS_BG = Color.decode("#DCFCE7");
    private static final Color STATUS_SUCCESS_FG = Color.decode("#166534");
    private static final Color STATUS_ERROR_BG = Color.decode("#FEE2E2");
    private static final Color STATUS_ERROR_FG = Color.decode("#991B1B");

    private static final String[] TAB_LABELS = {
            "Scenario 1: Employees & City",
            "Scenario 2: Insert Employee",
            "Scenario 3: Employees & Manager",
            "Scenario 4: Dynamic Report",
            "Scenario 5: Manager Analytics"
    };

    /** Texto mostrado en las celdas sin valor. */
    private static final String EMPTY_CELL = "—";

    private UiTheme() {
    }

    /**
     * Estilo de la barra superior y del encabezado.
     *
     * @param navButtons los cinco botones de navegación, en orden
     * @param active     número del escenario de la pantalla (1 a 5)
     */
    static void styleShell(JPanel headerPanel, JPanel sessionBadgePanel,
                           JButton inspectSqlButton, int active, JButton... navButtons) {
        for (int i = 0; i < navButtons.length; i++) {
            JButton tab = navButtons[i];
            // El texto se asigna aquí porque el diseñador toma "&" como marca de atajo
            tab.setText(TAB_LABELS[i]);
            // Quita el atajo que el diseñador deducía del "&" y que subraya un espacio
            tab.setMnemonic(0);
            boolean selected = i + 1 == active;
            // La pestaña activa toma el color del fondo y se une visualmente con el contenido
            flatButton(tab, selected ? BG_CANVAS : BG_TOPBAR, selected ? BG_TOPBAR : TEXT_ON_TOPBAR,
                    new EmptyBorder(9, 16, 9, 16));
            tab.setFont(new Font("Segoe UI", selected ? Font.BOLD : Font.PLAIN, 13));
            if (!selected) {
                hover(tab, BG_TOPBAR, BG_TAB_HOVER);
            }
        }
        // Los márgenes del encabezado ya vienen del .form
        headerPanel.setBorder(null);
        sessionBadgePanel.setBorder(new CompoundBorder(
                new LineBorder(BG_TAB_HOVER, 1, true),
                new EmptyBorder(2, 6, 2, 6)
        ));
        sessionBadgePanel.setBackground(BG_BADGE);
        secondaryButton(inspectSqlButton);
    }

    /** Tarjeta blanca con una franja de color a la izquierda, para filtros y formularios. */
    static void accentCard(JPanel card) {
        card.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 4, 0, 0, COLOR_PRIMARY),
                new EmptyBorder(14, 18, 14, 18)
        ));
    }

    /** Tarjeta blanca sin contorno, para las tablas. */
    static void plainCard(JPanel card) {
        card.setBorder(new EmptyBorder(14, 18, 18, 18));
    }

    static void primaryButton(JButton button) {
        flatButton(button, COLOR_PRIMARY, TEXT_INVERSE, new EmptyBorder(8, 16, 8, 16));
        hover(button, COLOR_PRIMARY, COLOR_PRIMARY_HOVER);
    }

    static void secondaryButton(JButton button) {
        flatButton(button, BG_SURFACE, COLOR_PRIMARY, new CompoundBorder(
                new LineBorder(COLOR_PRIMARY, 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        hover(button, BG_SURFACE, BG_TABLE_HEADER);
    }

    private static void flatButton(JButton button, Color background, Color foreground, Border border) {
        // El Look and Feel de Windows ignora los colores; BasicButtonUI sí los respeta
        button.setUI(new BasicButtonUI());
        button.setFont(new Font("Segoe UI", Font.BOLD, 13));
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setBackground(background);
        button.setForeground(foreground);
        button.setBorderPainted(true);
        button.setBorder(border);
        button.setHorizontalAlignment(SwingConstants.CENTER);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void hover(JButton button, Color normal, Color highlighted) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(highlighted);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(normal);
            }
        });
    }

    static void styleTextFields(JTextField... fields) {
        for (JTextField field : fields) {
            field.setBackground(BG_SURFACE);
            field.setForeground(TEXT_PRIMARY);
            field.setBorder(new CompoundBorder(
                    new LineBorder(BORDER_SUBTLE, 1, true),
                    new EmptyBorder(4, 8, 4, 8)
            ));
        }
    }

    /** Campo que el usuario no puede editar. */
    static void readOnlyField(JTextField field) {
        field.setEditable(false);
        field.setBackground(BG_CANVAS);
        field.setForeground(TEXT_SECONDARY);
    }

    static void styleComboBoxes(JComboBox<?>... comboBoxes) {
        for (JComboBox<?> combo : comboBoxes) {
            combo.setBackground(BG_SURFACE);
            combo.setForeground(TEXT_PRIMARY);
        }
    }

    /**
     * Tabla de solo lectura, ordenable, con filas alternadas. Los números van a la
     * derecha y las columnas declaradas como BigDecimal se muestran como importes.
     */
    static void styleTable(JTable table, JScrollPane scrollPane, TableModel model) {
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(0, 1));
        table.setRowHeight(30);
        table.setGridColor(BORDER_SUBTLE);
        table.setSelectionBackground(BG_SELECTION);
        table.setSelectionForeground(TEXT_PRIMARY);

        DecimalFormat money = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Class<?> type = t.getColumnClass(column);
                // Se decide por la columna: JDBC también devuelve los ID como BigDecimal
                Object shown = value == null ? EMPTY_CELL
                        : type == BigDecimal.class && value instanceof BigDecimal amount
                        ? money.format(amount) : value;
                Component c = super.getTableCellRendererComponent(
                        t, shown, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                setHorizontalAlignment(alignmentFor(type));
                setBorder(new EmptyBorder(0, 10, 0, 10));
                return c;
            }
        };
        // Se asigna por columna para que no lo reemplacen los renderizadores por tipo de Swing
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }
        styleTableHeader(table);

        scrollPane.setBorder(new LineBorder(BORDER_SUBTLE));
        scrollPane.getViewport().setBackground(BG_SURFACE);
    }

    private static void styleTableHeader(JTable table) {
        JTableHeader header = table.getTableHeader();
        header.setUI(new BasicTableHeaderUI());
        header.setReorderingAllowed(false);
        header.setDefaultRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                super.getTableCellRendererComponent(t, value + sortMark(t, column), false, false, row, column);
                setBackground(BG_TABLE_HEADER);
                setForeground(BG_TOPBAR);
                setFont(new Font("Segoe UI", Font.BOLD, 12));
                setHorizontalAlignment(alignmentFor(t.getColumnClass(column)));
                setBorder(new CompoundBorder(
                        BorderFactory.createMatteBorder(0, 0, 2, 0, COLOR_PRIMARY),
                        new EmptyBorder(8, 10, 8, 10)
                ));
                return this;
            }
        });
    }

    private static String sortMark(JTable table, int viewColumn) {
        if (table.getRowSorter() == null) {
            return "";
        }
        List<? extends RowSorter.SortKey> keys = table.getRowSorter().getSortKeys();
        if (keys.isEmpty() || keys.get(0).getColumn() != table.convertColumnIndexToModel(viewColumn)) {
            return "";
        }
        return switch (keys.get(0).getSortOrder()) {
            case ASCENDING -> " ▲";
            case DESCENDING -> " ▼";
            case UNSORTED -> "";
        };
    }

    private static int alignmentFor(Class<?> type) {
        return Number.class.isAssignableFrom(type) ? SwingConstants.RIGHT : SwingConstants.LEFT;
    }

    static void feedback(JLabel label, String message, boolean isSuccess, boolean isError) {
        label.setText(message);
        label.setToolTipText(isError ? message : null);
        boolean highlighted = isSuccess || isError;
        label.setOpaque(highlighted);
        label.setBackground(isError ? STATUS_ERROR_BG : STATUS_SUCCESS_BG);
        label.setForeground(isError ? STATUS_ERROR_FG : isSuccess ? STATUS_SUCCESS_FG : TEXT_SECONDARY);
        label.setBorder(highlighted ? new EmptyBorder(6, 10, 6, 10) : null);
        label.repaint();
    }

    static String recordCount(int count) {
        return count == 1 ? "1 record" : count + " records";
    }

    static void showSql(Component parent, int scenario, String sql) {
        JTextArea textArea = new JTextArea(sql, 18, 70);
        textArea.setFont(new Font("Consolas", Font.PLAIN, 12));
        textArea.setEditable(false);
        textArea.setBackground(BG_CANVAS);
        textArea.setForeground(TEXT_PRIMARY);
        textArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        JOptionPane.showMessageDialog(
                parent,
                new JScrollPane(textArea),
                "Scenario " + scenario + " — SQL Statement Preview",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
