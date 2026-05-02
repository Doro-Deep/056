package com.magicsweetshop;

import com.magicsweetshop.ui.GameGUI;
import javax.swing.*;

public class Main {
    public static void main(String[] args) {
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception e) {
            e.printStackTrace();
        }

        SwingUtilities.invokeLater(() -> {
            GameGUI game = new GameGUI();
        });
    }
}
