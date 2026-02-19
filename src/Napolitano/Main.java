package Napolitano;

import javax.swing.*;
import vista.LoginFrame;
import java.awt.Color;
import java.awt.Font;

public class Main {

    public static void main(String[] args) {
        try {
            // 1. CAMBIAMOS EL ESTILO: De "System" a "CrossPlatform" (Metal)
            // Esto permite que Java REALMENTE use los colores que tú le pides
            UIManager.setLookAndFeel(UIManager.getCrossPlatformLookAndFeelClassName());

            // 2. CONFIGURACIÓN GLOBAL DE DIÁLOGOS (Opcional pero recomendado aquí)
            // Si lo pones aquí, ya no necesitas ponerlo en cada frame
            UIManager.put("OptionPane.background", new Color(40, 40, 40));
            UIManager.put("Panel.background", new Color(40, 40, 40));
            UIManager.put("OptionPane.messageForeground", Color.WHITE);
            UIManager.put("Button.background", new Color(60, 63, 65));
            UIManager.put("Button.foreground", Color.WHITE);
            
        } catch (Exception e) {
            System.err.println("No se pudo cargar el estilo");
        }

        SwingUtilities.invokeLater(() -> {
            new LoginFrame().setVisible(true);
        });
    }
}