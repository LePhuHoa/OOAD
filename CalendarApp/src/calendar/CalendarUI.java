package calendar;

import javax.swing.*;
import javax.swing.table.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;

/**
 * CalendarUI – Giao diện Swing chính
 * Hiển thị danh sách cuộc hẹn và cho phép thêm mới
 */
public class CalendarUI extends JFrame {

    private final Calendar calendar;
    private final String currentUserId = "u001";

    // Table
    private JTable table;
    private DefaultTableModel tableModel;

    // Stats labels
    private JLabel lblTotal, lblGroup, lblReminder;

    private static final Color COLOR_BG       = new Color(245, 247, 250);
    private static final Color COLOR_HEADER   = new Color(37,  99, 235);
    private static final Color COLOR_BTN_ADD  = new Color(34, 197, 94);
    private static final Color COLOR_BTN_DEL  = new Color(239, 68, 68);
    private static final Color COLOR_GROUP    = new Color(124, 58, 237);
    private static final Color COLOR_PERSONAL = new Color(37,  99, 235);
    private static final Font  FONT_TITLE     = new Font("Segoe UI", Font.BOLD, 22);
    private static final Font  FONT_LABEL     = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_BOLD      = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font  FONT_BTN       = new Font("Segoe UI", Font.BOLD,  13);
    private static final DateTimeFormatter DT_FMT =
        DateTimeFormatter.ofPattern("HH:mm dd/MM/yyyy");

    public CalendarUI(Calendar calendar) {
        this.calendar = calendar;
        initFrame();
        initComponents();
        refreshTable();
    }

    // ── Frame setup ───────────────────────────────────────────────
    private void initFrame() {
        setTitle("📅 Calendar Appointment App");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 620);
        setMinimumSize(new Dimension(800, 500));
        setLocationRelativeTo(null);
        getContentPane().setBackground(COLOR_BG);
        setLayout(new BorderLayout(0, 0));
    }

    // ── Build UI ──────────────────────────────────────────────────
    private void initComponents() {
        add(buildHeader(),  BorderLayout.NORTH);
        add(buildCenter(),  BorderLayout.CENTER);
        add(buildFooter(),  BorderLayout.SOUTH);
    }

    // Header
    private JPanel buildHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(COLOR_HEADER);
        p.setBorder(BorderFactory.createEmptyBorder(16, 24, 16, 24));

        JLabel title = new JLabel("📅  Calendar Appointment App");
        title.setFont(FONT_TITLE);
        title.setForeground(Color.WHITE);
        p.add(title, BorderLayout.WEST);

        JLabel user = new JLabel("👤 " + currentUserId);
        user.setFont(FONT_LABEL);
        user.setForeground(new Color(186, 230, 253));
        p.add(user, BorderLayout.EAST);
        return p;
    }

    // Center: stats + table
    private JPanel buildCenter() {
        JPanel p = new JPanel(new BorderLayout(0, 12));
        p.setBackground(COLOR_BG);
        p.setBorder(BorderFactory.createEmptyBorder(16, 20, 0, 20));
        p.add(buildStats(), BorderLayout.NORTH);
        p.add(buildTablePanel(), BorderLayout.CENTER);
        return p;
    }

    // Stats row
    private JPanel buildStats() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.LEFT, 12, 0));
        p.setBackground(COLOR_BG);

        lblTotal    = makeStatCard("📊 Tổng cuộc hẹn", "0", new Color(37,99,235));
        lblGroup    = makeStatCard("👥 Cuộc họp nhóm", "0", new Color(124,58,237));
        lblReminder = makeStatCard("🔔 Có nhắc nhở",   "0", new Color(234,88,12));

        p.add(lblTotal.getParent());
        p.add(lblGroup.getParent());
        p.add(lblReminder.getParent());
        return p;
    }

    private JLabel makeStatCard(String labelText, String value, Color accent) {
        JPanel card = new JPanel(new BorderLayout(6, 2));
        card.setBackground(Color.WHITE);
        card.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(226,232,240), 1, true),
            BorderFactory.createEmptyBorder(10, 16, 10, 16)
        ));
        JLabel lbl = new JLabel(labelText);
        lbl.setFont(FONT_LABEL);
        lbl.setForeground(new Color(100,116,139));
        JLabel val = new JLabel(value);
        val.setFont(new Font("Segoe UI", Font.BOLD, 24));
        val.setForeground(accent);
        card.add(lbl, BorderLayout.NORTH);
        card.add(val, BorderLayout.CENTER);
        return val; // return the value label so we can update it
    }

    // Table panel
    private JScrollPane buildTablePanel() {
        String[] cols = {"#", "Loại", "Tên cuộc hẹn", "Địa điểm", "Bắt đầu", "Kết thúc", "Thời lượng", "Nhắc nhở"};
        tableModel = new DefaultTableModel(cols, 0) {
            @Override public boolean isCellEditable(int r, int c) { return false; }
        };

        table = new JTable(tableModel);
        table.setFont(FONT_LABEL);
        table.setRowHeight(32);
        table.setShowVerticalLines(false);
        table.setGridColor(new Color(241,245,249));
        table.setSelectionBackground(new Color(219,234,254));
        table.setSelectionForeground(Color.BLACK);
        table.setBackground(Color.WHITE);
        table.setFillsViewportHeight(true);

        // Header style
        JTableHeader header = table.getTableHeader();
        header.setFont(FONT_BOLD);
        header.setBackground(new Color(248,250,252));
        header.setForeground(new Color(71,85,105));
        header.setPreferredSize(new Dimension(0, 36));

        // Column widths
        int[] widths = {35, 70, 220, 130, 120, 120, 90, 110};
        for (int i = 0; i < widths.length; i++) {
            table.getColumnModel().getColumn(i).setPreferredWidth(widths[i]);
        }

        // Custom cell renderer for "Loại" column
        table.getColumnModel().getColumn(1).setCellRenderer(new DefaultTableCellRenderer() {
            @Override
            public Component getTableCellRendererComponent(JTable t, Object val,
                    boolean sel, boolean focus, int row, int col) {
                JLabel lbl = (JLabel) super.getTableCellRendererComponent(t, val, sel, focus, row, col);
                lbl.setHorizontalAlignment(CENTER);
                if ("Nhóm".equals(val)) {
                    lbl.setForeground(COLOR_GROUP);
                    lbl.setFont(FONT_BOLD);
                } else {
                    lbl.setForeground(COLOR_PERSONAL);
                    lbl.setFont(FONT_LABEL);
                }
                return lbl;
            }
        });

        JScrollPane scroll = new JScrollPane(table);
        scroll.setBorder(BorderFactory.createLineBorder(new Color(226,232,240), 1));
        scroll.getViewport().setBackground(Color.WHITE);
        return scroll;
    }

    // Footer: action buttons
    private JPanel buildFooter() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.CENTER, 12, 12));
        p.setBackground(COLOR_BG);
        p.setBorder(BorderFactory.createMatteBorder(1, 0, 0, 0, new Color(226,232,240)));

        JButton btnAdd = makeButton("➕  Thêm cuộc hẹn mới", COLOR_BTN_ADD);
        JButton btnDel = makeButton("🗑  Xóa cuộc hẹn", COLOR_BTN_DEL);
        JButton btnRef = makeButton("🔄  Làm mới", new Color(100,116,139));

        btnAdd.addActionListener(e -> openAddDialog());
        btnDel.addActionListener(e -> deleteSelected());
        btnRef.addActionListener(e -> refreshTable());

        p.add(btnAdd);
        p.add(btnDel);
        p.add(btnRef);
        return p;
    }

    private JButton makeButton(String text, Color bg) {
        JButton btn = new JButton(text);
        btn.setFont(FONT_BTN);
        btn.setForeground(Color.WHITE);
        btn.setBackground(bg);
        btn.setBorderPainted(false);
        btn.setFocusPainted(false);
        btn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btn.setPreferredSize(new Dimension(200, 38));
        btn.addMouseListener(new MouseAdapter() {
            @Override public void mouseEntered(MouseEvent e) {
                btn.setBackground(bg.darker());
            }
            @Override public void mouseExited(MouseEvent e) {
                btn.setBackground(bg);
            }
        });
        return btn;
    }

    // ── Refresh table & stats ─────────────────────────────────────
    public void refreshTable() {
        tableModel.setRowCount(0);
        List<Appointment> list = calendar.getAppointments();
        for (int i = list.size() - 1; i >= 0; i--) {
            Appointment a = list.get(i);
            String reminder = a.getReminder() != null
                ? a.getReminder() + " phút" : "—";
            tableModel.addRow(new Object[]{
                list.size() - i,
                a.isGroup() ? "Nhóm" : "Cá nhân",
                a.getName(),
                a.getLocation() != null && !a.getLocation().isEmpty() ? a.getLocation() : "—",
                a.formatStart(),
                a.formatEnd(),
                a.getDuration() + " phút",
                reminder
            });
        }
        long groups    = list.stream().filter(Appointment::isGroup).count();
        long reminders = calendar.getReminderList().size();
        lblTotal.setText(String.valueOf(list.size()));
        lblGroup.setText(String.valueOf(groups));
        lblReminder.setText(String.valueOf(reminders));
    }

    // ── Delete selected ───────────────────────────────────────────
    private void deleteSelected() {
        int row = table.getSelectedRow();
        if (row < 0) {
            JOptionPane.showMessageDialog(this,
                "Vui lòng chọn một cuộc hẹn trong danh sách.",
                "Chưa chọn", JOptionPane.WARNING_MESSAGE);
            return;
        }
        String name = (String) tableModel.getValueAt(row, 2);
        int confirm = JOptionPane.showConfirmDialog(this,
            "Xóa cuộc hẹn: \"" + name + "\"?",
            "Xác nhận xóa", JOptionPane.YES_NO_OPTION, JOptionPane.WARNING_MESSAGE);
        if (confirm == JOptionPane.YES_OPTION) {
            // Find appointment by name + start time to get ID
            List<Appointment> list = calendar.getAppointments();
            String startStr = (String) tableModel.getValueAt(row, 4);
            list.stream()
                .filter(a -> a.getName().equals(name) && a.formatStart().equals(startStr))
                .findFirst()
                .ifPresent(a -> {
                    calendar.removeAppointment(a.getId());
                    refreshTable();
                    JOptionPane.showMessageDialog(this,
                        "Đã xóa cuộc hẹn \"" + name + "\".",
                        "Thành công", JOptionPane.INFORMATION_MESSAGE);
                });
        }
    }

    // ── Open Add Dialog ───────────────────────────────────────────
    private void openAddDialog() {
        AddAppointmentDialog dialog = new AddAppointmentDialog(this, calendar, currentUserId);
        dialog.setVisible(true);
        if (dialog.isConfirmed()) {
            refreshTable();
        }
    }

    // ── Entry point ───────────────────────────────────────────────
    public void run() {
        SwingUtilities.invokeLater(() -> setVisible(true));
    }
}
