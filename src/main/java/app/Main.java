
package app;

import com.formdev.flatlaf.FlatDarkLaf;
import ui.DashboardParkir;

import javax.swing.*;
import java.awt.Color;

public class Main {

    public static void main(String[] args) {

        FlatDarkLaf.setup();

        UIManager.put("Button.arc", 15);
        UIManager.put("Component.arc", 12);
        UIManager.put("TextComponent.arc", 12);
        UIManager.put("ScrollBar.thumbArc", 999);

        // Warna tabel
        UIManager.put("Table.background",
                Color.decode("#151E30"));

        UIManager.put("Table.foreground",
                Color.decode("#E2E8F0"));

        UIManager.put("Table.alternateRowColor",
                Color.decode("#1C2739"));

        UIManager.put("TableHeader.background",
                Color.decode("#263449"));

        UIManager.put("TableHeader.foreground",
                Color.decode("#CBD5E1"));

        UIManager.put("Table.selectionBackground",
                Color.decode("#2563EB"));

        // Warna input
        UIManager.put("TextField.background",
                Color.decode("#1E293B"));

        UIManager.put("ComboBox.background",
                Color.decode("#1E293B"));

        SwingUtilities.invokeLater(() -> {

            DashboardParkir dashboard =
                    new DashboardParkir();

            dashboard.setExtendedState(
                    JFrame.MAXIMIZED_BOTH);

            dashboard.setVisible(true);
        });
    }
}
