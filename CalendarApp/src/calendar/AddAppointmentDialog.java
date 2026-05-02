package calendar;
 
import javax.swing.*;
import javax.swing.border.*;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
 
/**
 * AddAppointmentDialog – Dialog thêm cuộc hẹn mới
 * Thực hiện đúng flow Sequence Diagram (MSG 1–14)
 */
public class AddAppointmentDialog extends JDialog {
 
    private final Calendar calendar;
    private final String currentUserId;
    private boolean confirmed = false;
 
    // Form fields
    private JTextField txtName, txtLocation, txtStart, txtEnd;
    private JComboBox<String> cmbReminder;
    private JLabel lblStatus;
    private JButton btnSubmit;
 
    private static final DateTimeFormatter DT_FMT =
        DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm");
    private static final Color COLOR_ERROR   = new Color(239, 68, 68);
    private static final Color COLOR_SUCCESS = new Color(34, 197, 94);
    private static final Color COLOR_WARN    = new Color(234, 88, 12);
    private static final Color COLOR_INFO    = new Color(37, 99, 235);
    private static final Font  FONT_LBL  = new Font("Segoe UI", Font.BOLD,  13);
    private static final Font  FONT_FLD  = new Font("Segoe UI", Font.PLAIN, 13);
    private static final Font  FONT_BTN  = new Font("Segoe UI", Font.BOLD,  13);
 
    public AddAppointmentDialog(Frame owner, Calendar calendar, String userId) {
        super(owner, "➕ Thêm cuộc hẹn mới", true);
        this.calendar      = calendar;
        this.currentUserId = userId;
        initDialog();
        buildUI();
        pack();
        setLocationRelativeTo(owner);
    }
 
    private void initDialog() {
        setResizable(false);
        getContentPane().setBackground(new Color(245, 247, 250));
    }
 
    // ── Build UI ──────────────────────────────────────────────────
    private void buildUI() {
        JPanel root = new JPanel(new BorderLayout(0, 0));
        root.setBackground(new Color(245, 247, 250));
 
        root.add(buildDialogHeader(), BorderLayout.NORTH);
        root.add(buildForm(),        BorderLayout.CENTER);
        root.add(buildButtons(),     BorderLayout.SOUTH);
 
        setContentPane(root);
    }
 
    private JPanel buildDialogHeader() {
        JPanel p = new JPanel(new BorderLayout());
        p.setBackground(new Color(37, 99, 235));
        p.setBorder(BorderFactory.createEmptyBorder(14, 20, 14, 20));
        JLabel lbl = new JLabel("➕  Thêm cuộc hẹn mới");
        lbl.setFont(new Font("Segoe UI", Font.BOLD, 16));
        lbl.setForeground(Color.WHITE);
        p.add(lbl, BorderLayout.WEST);
 
        // MSG 2: detectActiveDateTime
        String now = LocalDateTime.now().format(DT_FMT);
        JLabel lblTime = new JLabel("🕐 Hiện tại: " + now);
        lblTime.setFont(new Font("Segoe UI", Font.PLAIN, 11));
        lblTime.setForeground(new Color(186, 230, 253));
        p.add(lblTime, BorderLayout.EAST);
        return p;
    }
 
    private JPanel buildForm() {
        JPanel p = new JPanel(new GridBagLayout());
        p.setBackground(Color.WHITE);
        p.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createMatteBorder(0, 0, 1, 0, new Color(226, 232, 240)),
            BorderFactory.createEmptyBorder(20, 24, 20, 24)
        ));
 
        GridBagConstraints gc = new GridBagConstraints();
        gc.insets = new Insets(6, 0, 6, 0);
        gc.fill = GridBagConstraints.HORIZONTAL;
        gc.anchor = GridBagConstraints.WEST;
 
        // Tên cuộc hẹn
        addFormRow(p, gc, 0, "Tên cuộc hẹn *", txtName = makeField(380, "VD: Họp nhóm PTTKHTDT"));
 
        // Địa điểm
        addFormRow(p, gc, 1, "Địa điểm", txtLocation = makeField(380, "VD: Phòng B102 (để trống nếu không có)"));
 
        // Thời gian
        LocalDateTime now = LocalDateTime.now();
        LocalDateTime def = now.withSecond(0).withNano(0);
        txtStart = makeField(180, def.format(DT_FMT));
        txtEnd   = makeField(180, def.plusHours(1).format(DT_FMT));
 
        JPanel timePanel = new JPanel(new FlowLayout(FlowLayout.LEFT, 8, 0));
        timePanel.setBackground(Color.WHITE);
        timePanel.add(txtStart);
        JLabel dash = new JLabel("→");
        dash.setFont(FONT_LBL);
        timePanel.add(dash);
        timePanel.add(txtEnd);
        JLabel hint = new JLabel("(yyyy-MM-dd HH:mm)");
        hint.setFont(new Font("Segoe UI", Font.ITALIC, 11));
        hint.setForeground(new Color(148, 163, 184));
        timePanel.add(hint);
        addFormRow(p, gc, 2, "Thời gian *  (Bắt đầu → Kết thúc)", timePanel);
 
        // Nhắc nhở
        String[] reminderOpts = {"Không nhắc nhở", "5 phút trước", "15 phút trước",
                                  "30 phút trước", "1 giờ trước", "1 ngày trước"};
        cmbReminder = new JComboBox<>(reminderOpts);
        cmbReminder.setFont(FONT_FLD);
        cmbReminder.setPreferredSize(new Dimension(220, 32));
        addFormRow(p, gc, 3, "Nhắc nhở", cmbReminder);
 
        // Status label
        lblStatus = new JLabel(" ");
        lblStatus.setFont(new Font("Segoe UI", Font.BOLD, 12));
        gc.gridx = 0; gc.gridy = 4; gc.gridwidth = 2;
        gc.insets = new Insets(8, 0, 0, 0);
        p.add(lblStatus, gc);
 
        return p;
    }
 
    private void addFormRow(JPanel p, GridBagConstraints gc, int row, String label, Component field) {
        gc.gridx = 0; gc.gridy = row; gc.gridwidth = 1;
        gc.weightx = 0; gc.insets = new Insets(6, 0, 6, 16);
        JLabel lbl = new JLabel(label);
        lbl.setFont(FONT_LBL);
        lbl.setForeground(new Color(71, 85, 105));
        lbl.setPreferredSize(new Dimension(260, 28));
        p.add(lbl, gc);
 
        gc.gridx = 1; gc.weightx = 1;
        gc.insets = new Insets(6, 0, 6, 0);
        p.add(field, gc);
    }
 
    private JTextField makeField(int width, String placeholder) {
        JTextField f = new JTextField();
        f.setFont(FONT_FLD);
        f.setPreferredSize(new Dimension(width, 32));
        f.setBorder(BorderFactory.createCompoundBorder(
            BorderFactory.createLineBorder(new Color(203, 213, 225), 1, true),
            BorderFactory.createEmptyBorder(4, 8, 4, 8)
        ));
        f.setForeground(new Color(148, 163, 184));
        f.setText(placeholder);
        f.addFocusListener(new FocusAdapter() {
            @Override public void focusGained(FocusEvent e) {
                if (f.getText().equals(placeholder)) {
                    f.setText("");
                    f.setForeground(new Color(30, 41, 59));
                }
            }
            @Override public void focusLost(FocusEvent e) {
                if (f.getText().isBlank()) {
                    f.setText(placeholder);
                    f.setForeground(new Color(148, 163, 184));
                }
            }
        });
        return f;
    }
 
    private JPanel buildButtons() {
        JPanel p = new JPanel(new FlowLayout(FlowLayout.RIGHT, 12, 12));
        p.setBackground(new Color(248, 250, 252));
        p.setBorder(BorderFactory.createEmptyBorder(0, 20, 0, 20));
 
        JButton btnCancel = new JButton("Hủy");
        btnCancel.setFont(FONT_BTN);
        btnCancel.setPreferredSize(new Dimension(100, 36));
        btnCancel.addActionListener(e -> dispose());
 
        btnSubmit = new JButton("✔  Lưu cuộc hẹn");
        btnSubmit.setFont(FONT_BTN);
        btnSubmit.setForeground(Color.WHITE);
        btnSubmit.setBackground(new Color(37, 99, 235));
        btnSubmit.setBorderPainted(false);
        btnSubmit.setFocusPainted(false);
        btnSubmit.setPreferredSize(new Dimension(160, 36));
        btnSubmit.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        btnSubmit.addActionListener(e -> runAddFlow());
 
        p.add(btnCancel);
        p.add(btnSubmit);
        return p;
    }
 
    // ── SEQUENCE DIAGRAM FLOW ─────────────────────────────────────
    private void runAddFlow() {
        btnSubmit.setEnabled(false);
        setStatus("⏳ Đang xử lý...", COLOR_INFO);
 
        // MSG 4: enterAppointmentData – đọc dữ liệu từ form
        String name     = getFieldValue(txtName,     "VD: Họp nhóm PTTKHTDT");
        String location = getFieldValue(txtLocation, "VD: Phòng B102 (để trống nếu không có)");
        String startStr = getFieldValue(txtStart,    null);
        String endStr   = getFieldValue(txtEnd,      null);
 
        // ── MSG 5 / Alt1: Validate ────────────────────────────────
        if (name.isBlank()) {
            setStatus("⚠ MSG 5a [Alt invalid]: Tên cuộc hẹn không được để trống!", COLOR_ERROR);
            btnSubmit.setEnabled(true);
            return;
        }
 
        LocalDateTime start, end;
        try {
            start = LocalDateTime.parse(startStr, DT_FMT);
            end   = LocalDateTime.parse(endStr,   DT_FMT);
        } catch (DateTimeParseException ex) {
            setStatus("⚠ MSG 5a [Alt invalid]: Định dạng thời gian sai. Dùng: yyyy-MM-dd HH:mm", COLOR_ERROR);
            btnSubmit.setEnabled(true);
            return;
        }
 
        int duration = (int) java.time.Duration.between(start, end).toMinutes();
        if (duration <= 0) {
            setStatus("⚠ MSG 5a [Alt invalid]: Thời gian kết thúc phải sau thời gian bắt đầu!", COLOR_ERROR);
            btnSubmit.setEnabled(true);
            return;
        }
 
        Integer reminder = parseReminder();
 
        // Build appointment
        Appointment appt = new Appointment(
            "appt-" + System.currentTimeMillis(),
            name, location, start, end, duration, reminder, false
        );
 
        // MSG 5: validateAndSubmit → Calendar
        if (!calendar.validateAndSubmit(appt)) {
            setStatus("⚠ MSG 5a [Alt invalid]: Dữ liệu không hợp lệ!", COLOR_ERROR);
            btnSubmit.setEnabled(true);
            return;
        }
 
        // ── MSG 6: checkTimeConflict ──────────────────────────────
        Appointment conflict = calendar.checkTimeConflict(start, end);
        if (conflict != null) {
            // MSG 7: Alt2 – Conflict
            int choice = JOptionPane.showOptionDialog(this,
                "<html><b>⚠ Xung đột thời gian!</b><br><br>" +
                "Đã có cuộc hẹn: <b>\"" + conflict.getName() + "\"</b><br>" +
                conflict.formatStart() + " – " + conflict.formatEnd() + "<br><br>" +
                "Bạn muốn làm gì?</html>",
                "MSG 7: Xung đột thời gian",
                JOptionPane.YES_NO_CANCEL_OPTION,
                JOptionPane.WARNING_MESSAGE,
                null,
                new String[]{"← Chọn giờ khác", "🔄 Thay thế cuộc hẹn cũ", "Hủy"},
                "← Chọn giờ khác"
            );
            if (choice == 0) {
                setStatus("→ MSG 7c: Quay lại chọn giờ khác.", COLOR_WARN);
                btnSubmit.setEnabled(true);
                return;
            } else if (choice == 1) {
                calendar.removeAppointment(conflict.getId());
                setStatus("✔ Đã xóa cuộc hẹn xung đột. Tiếp tục...", COLOR_SUCCESS);
            } else {
                btnSubmit.setEnabled(true);
                return;
            }
        }
 
        // ── MSG 8: checkGroupMeetingMatch ─────────────────────────
        GroupMeeting gm = calendar.checkGroupMeetingMatch(name, duration);
        if (gm != null) {
            // MSG 9: Alt3 – Group match
            int choice = JOptionPane.showOptionDialog(this,
                "<html><b>🤝 Phát hiện cuộc họp nhóm phù hợp!</b><br><br>" +
                "Tên: <b>" + gm.getName() + "</b><br>" +
                "Thời lượng: " + gm.getDuration() + " phút<br>" +
                "Địa điểm: " + gm.getLocation() + "<br>" +
                "Thành viên hiện tại: " + gm.getParticipants().size() + " người<br><br>" +
                "Bạn có muốn tham gia cuộc họp nhóm này không?</html>",
                "MSG 9: Phát hiện cuộc họp nhóm",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.QUESTION_MESSAGE,
                null,
                new String[]{"✅ Tham gia nhóm", "Không, tạo hẹn riêng"},
                "✅ Tham gia nhóm"
            );
            if (choice == 0) {
                calendar.addParticipant(currentUserId, gm);
                appt.setGroup(true);
            }
        }
 
        // ── MSG 10: recordAppointment ─────────────────────────────
        calendar.recordAppointment(appt);
 
        // ── MSG 12 [opt]: saveNewReminder ─────────────────────────
        if (reminder != null) {
            calendar.saveNewReminder(new Reminder(
                "rem-" + System.currentTimeMillis(),
                appt.getId(), reminder,
                "Nhắc: " + appt.getName()
            ));
        }
 
        // ── MSG 14: showConfirmation ──────────────────────────────
        confirmed = true;
        JOptionPane.showMessageDialog(this,
            "<html><b>✅ Cuộc hẹn đã được lưu thành công!</b><br><br>" +
            "Tên: <b>" + appt.getName() + "</b><br>" +
            "Thời gian: " + appt.formatStart() + " – " + appt.formatEnd() + "<br>" +
            "Thời lượng: " + appt.getDuration() + " phút" +
            (appt.isGroup() ? "<br>Loại: <b>Cuộc họp nhóm</b>" : "") +
            (reminder != null ? "<br>Nhắc nhở: " + formatReminder(reminder) : "") +
            "</html>",
            "Xác nhận", JOptionPane.INFORMATION_MESSAGE);
        dispose();
    }
 
    // ── Helpers ───────────────────────────────────────────────────
    private String getFieldValue(JTextField f, String placeholder) {
        String val = f.getText().trim();
        if (placeholder != null && val.equals(placeholder)) return "";
        return val;
    }
 
    private Integer parseReminder() {
        return switch (cmbReminder.getSelectedIndex()) {
            case 1 -> 5;
            case 2 -> 15;
            case 3 -> 30;
            case 4 -> 60;
            case 5 -> 1440;
            default -> null;
        };
    }
 
    private String formatReminder(int minutes) {
        return switch (minutes) {
            case 5    -> "5 phút trước";
            case 15   -> "15 phút trước";
            case 30   -> "30 phút trước";
            case 60   -> "1 giờ trước";
            case 1440 -> "1 ngày trước";
            default   -> minutes + " phút trước";
        };
    }
 
    private void setStatus(String msg, Color color) {
        lblStatus.setText(msg);
        lblStatus.setForeground(color);
    }
 
    public boolean isConfirmed() { return confirmed; }
}