package ui;

import javax.swing.*;
import javax.swing.border.CompoundBorder;
import javax.swing.border.EmptyBorder;
import javax.swing.border.LineBorder;
import javax.swing.plaf.basic.BasicButtonUI;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;

/** Lo que el navegador necesita de cada pantalla de escenario. */
public interface ScenarioScreen {

    JPanel getRootPanel();

    /** Los cinco botones del menú lateral, en orden: Escenario 1 al 5. */
    JButton[] getNavigationButtons();

    /**
     * Aplica BasicButtonUI para que los colores de tema no sean anulados por GTKLookAndFeel en Linux.
     */
    static void styleNavigationButtons(JButton... buttons) {
        for (JButton button : buttons) {
            applyFlatButtonBase(button);
            button.setMnemonic(0);
            button.setFont(new Font("Segoe UI", button.getFont().getStyle(), 13));
            button.setBorderPainted(false);
            button.setBorder(new EmptyBorder(8, 12, 8, 12));
        }
    }

    static void styleSecondaryButton(JButton button, Color borderColor) {
        applyFlatButtonBase(button);
        button.setBorderPainted(true);
        button.setBorder(new CompoundBorder(
                new LineBorder(borderColor, 1, true),
                new EmptyBorder(6, 14, 6, 14)
        ));
        preservePreferredWidth(button);
    }

    static void stylePrimaryButton(JButton button, Color baseColor, Color hoverColor) {
        applyFlatButtonBase(button);
        button.setBackground(baseColor);
        button.setBorderPainted(false);
        button.setBorder(new EmptyBorder(8, 18, 8, 18));
        preservePreferredWidth(button);

        button.addMouseListener(new MouseAdapter() {
            @Override
            public void mouseEntered(MouseEvent e) {
                if (button.isEnabled()) {
                    button.setBackground(hoverColor);
                }
            }

            @Override
            public void mouseExited(MouseEvent e) {
                button.setBackground(baseColor);
            }
        });
    }

    private static void applyFlatButtonBase(JButton button) {
        button.setUI(new BasicButtonUI());
        button.setOpaque(true);
        button.setContentAreaFilled(true);
        button.setFocusPainted(false);
        button.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
    }

    private static void preservePreferredWidth(JButton button) {
        Dimension preferred = button.getPreferredSize();
        if (preferred != null && preferred.width > 0 && preferred.height > 0) {
            button.setMinimumSize(preferred);
        }
    }
}
