package com.numismatica;

import com.numismatica.ui.AppWindow;
import com.numismatica.util.Theme;
import javax.swing.*;

public class App {
    public static void main(String[] args) {
        System.setProperty("awt.useSystemAAFontSettings", "on");
        System.setProperty("swing.aatext", "true");
        System.setProperty("sun.java2d.opengl", "false");

        Theme.apply();

        SwingUtilities.invokeLater(() -> {
            AppWindow w = new AppWindow();
            w.setVisible(true);
        });
    }
}
