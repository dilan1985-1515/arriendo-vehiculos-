/*
 * Click nbfs://nbhost/SystemFileSystem/Templates/Licenses/license-default.txt to change this license
 */
package com.mycompany.arriendovehiculos;

import javax.swing.SwingUtilities;

/**
 *
 * @author Victor Ahumada V
 */
public class ArriendoVehiculos {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            new VentanaPrincipal().setVisible(true);
        });
    }
}
