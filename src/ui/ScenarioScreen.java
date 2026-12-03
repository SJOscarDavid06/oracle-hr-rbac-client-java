package ui;

import javax.swing.*;

/** Lo que el navegador necesita de cada pantalla de escenario. */
public interface ScenarioScreen {

    JPanel getRootPanel();

    /** Los cinco botones del menú lateral, en orden: Escenario 1 al 5. */
    JButton[] getNavigationButtons();
}
