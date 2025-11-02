/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 * Click nbfs://nbhost/SystemFileSystem/Templates/Classes/Main.java to edit this template
 */
package ctiproject;

import javax.swing.SwingUtilities;
import ui.KanbanBoard;   // ✅ Make sure this matches your package name for KanbanBoard

/**
 *
 * @author user
 */
public class CTIProject {

    /**
     * @param args the command line arguments
     */
    public static void main(String[] args) {
        // ✅ Launch the whole application here
        SwingUtilities.invokeLater(() -> {
            new KanbanBoard();  // You can replace this later with your Dashboard or Login form
        });
    }

}
