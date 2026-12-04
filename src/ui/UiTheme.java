package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.table.DefaultTableCellRenderer;
import javax.swing.table.JTableHeader;
import javax.swing.table.TableModel;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.math.BigDecimal;
import java.text.DecimalFormat;
import java.text.DecimalFormatSymbols;
import java.util.Locale;

/**
 * Estilo visual compartido por las pantallas de los escenarios 3, 4 y 5,
 * según la guía de diseño (tema_diseño.md).
 */
final class UiTheme {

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

    private UiTheme() {
    }

    static void styleLayout(JPanel headerPanel, JPanel sessionBadgePanel, JPanel... cards) {
        for (JPanel card : cards) {
            card.setBorder(new CompoundBorder(
                    new LineBorder(BORDER_SUBTLE, 1, true),
                    new EmptyBorder(16, 16, 16, 16)
            ));
        }
        headerPanel.setBorder(new CompoundBorder(
                BorderFactory.createMatteBorder(0, 0, 1, 0, BORDER_SUBTLE),
                new EmptyBorder(12, 20, 12, 20)
        ));
        sessionBadgePanel.setBorder(new EmptyBorder(8, 10, 8, 10));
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

    static void styleComboBoxes(JComboBox<?>... comboBoxes) {
        for (JComboBox<?> combo : comboBoxes) {
            combo.setBackground(BG_SURFACE);
            combo.setForeground(TEXT_PRIMARY);
        }
    }

    static void handCursor(JButton... buttons) {
        for (JButton button : buttons) {
            button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        }
    }

    static void primaryHover(JButton button) {
        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                button.setBackground(COLOR_PRIMARY_HOVER);
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(COLOR_PRIMARY);
            }
        });
    }

    /**
     * Tabla de solo lectura, ordenable, con filas alternadas. Los números van a la
     * derecha y los valores BigDecimal se muestran como importes.
     */
    static void styleTable(JTable table, JScrollPane scrollPane, TableModel model) {
        table.setModel(model);
        table.setAutoCreateRowSorter(true);
        table.setFillsViewportHeight(true);
        table.setShowHorizontalLines(true);
        table.setShowVerticalLines(false);
        table.setIntercellSpacing(new Dimension(8, 0));

        JTableHeader header = table.getTableHeader();
        header.setBackground(BG_TABLE_HEADER);
        header.setForeground(TEXT_SECONDARY);
        header.setFont(new Font("Segoe UI", Font.BOLD, 12));
        header.setReorderingAllowed(false);

        DecimalFormat money = new DecimalFormat("#,##0.00", DecimalFormatSymbols.getInstance(Locale.US));
        DefaultTableCellRenderer renderer = new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(
                    JTable t, Object value, boolean isSelected,
                    boolean hasFocus, int row, int column) {
                Object shown = value == null ? EMPTY_CELL
                        : value instanceof BigDecimal amount ? money.format(amount) : value;
                Component c = super.getTableCellRendererComponent(
                        t, shown, isSelected, hasFocus, row, column);

                if (!isSelected) {
                    c.setBackground(row % 2 == 0 ? BG_SURFACE : BG_TABLE_ALT);
                    c.setForeground(TEXT_PRIMARY);
                }
                boolean numeric = Number.class.isAssignableFrom(t.getColumnClass(column));
                setHorizontalAlignment(numeric ? SwingConstants.RIGHT : SwingConstants.LEFT);
                setBorder(new EmptyBorder(0, 8, 0, 8));
                return c;
            }
        };
        // Se asigna por columna para que no lo reemplacen los renderizadores por tipo de Swing
        for (int i = 0; i < table.getColumnCount(); i++) {
            table.getColumnModel().getColumn(i).setCellRenderer(renderer);
        }

        scrollPane.getViewport().setBackground(BG_SURFACE);
    }

    static void feedback(JLabel label, String message, boolean isSuccess, boolean isError) {
        label.setText(message);
        label.setToolTipText(isError ? message : null);
        boolean highlighted = isSuccess || isError;
        label.setOpaque(highlighted);
        label.setBackground(isError ? STATUS_ERROR_BG : STATUS_SUCCESS_BG);
        label.setForeground(isError ? STATUS_ERROR_FG : isSuccess ? STATUS_SUCCESS_FG : TEXT_SECONDARY);
        label.setBorder(highlighted ? new EmptyBorder(4, 8, 4, 8) : null);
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
        textArea.setBorder(new EmptyBorder(10, 10, 10, 10));
        JOptionPane.showMessageDialog(
                parent,
                new JScrollPane(textArea),
                "Scenario " + scenario + " — SQL Statement Preview",
                JOptionPane.INFORMATION_MESSAGE
        );
    }
}
