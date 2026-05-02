package calendar;

import javax.swing.*;

/**
 * Entry point – Calendar Appointment App (Java Swing)
 * Môn: Phân tích & Thiết kế Hướng Đối Tượng
 */
public class Main {
    public static void main(String[] args) {
        // Set system look & feel
        try {
            UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());
        } catch (Exception ignored) {}

        SwingUtilities.invokeLater(() -> {
            Calendar calendar = new Calendar();
            CalendarUI ui = new CalendarUI(calendar);
            ui.run();
        });
    }
}
