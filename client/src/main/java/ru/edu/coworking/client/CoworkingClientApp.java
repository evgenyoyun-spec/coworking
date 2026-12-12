package ru.edu.coworking.client;

import com.formdev.flatlaf.FlatLightLaf;
import ru.edu.coworking.client.ui.LoginFrame;

import javax.swing.SwingUtilities;
import javax.swing.UIManager;

public class CoworkingClientApp {

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> {
            try {
                FlatLightLaf.setup();
            } catch (Exception ex) {
                try {
                    UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
                } catch (Exception ignored) {
                    // оставляем стандартное оформление Swing
                }
            }
            new LoginFrame().setVisible(true);
        });
    }
}
