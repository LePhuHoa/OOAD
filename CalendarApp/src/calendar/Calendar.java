package calendar;

import java.util.ArrayList;
import java.util.List;
import java.time.LocalDateTime;

/**
 * Lớp Calendar – chứa toàn bộ business logic
 * Tương ứng với object "Calendar" trong Sequence Diagram
 */
public class Calendar {

    private List<Appointment> appointments = new ArrayList<>();
    private List<GroupMeeting> groupMeetings = new ArrayList<>();
    private List<Reminder>    reminderList  = new ArrayList<>();

    // ── Khởi tạo dữ liệu mẫu ──────────────────────────────────────
    public Calendar() {
        // Group meetings mẫu
        groupMeetings.add(new GroupMeeting("gm001", "Họp nhóm PTTKHTDT",       90, "Phòng B102",   List.of("u002","u003")));
        groupMeetings.add(new GroupMeeting("gm002", "Seminar Kỹ thuật phần mềm",120,"Hội trường A",List.of("u004")));

        // Cuộc hẹn mẫu
        appointments.add(new Appointment(
            "appt-s1", "Báo cáo tiến độ môn PTTKHTDT", "Phòng C305",
            LocalDateTime.of(2026,5,10,9,0), LocalDateTime.of(2026,5,10,10,30),
            90, 15, false));
        appointments.add(new Appointment(
            "appt-s2", "Họp nhóm PTTKHTDT", "Phòng B102",
            LocalDateTime.of(2026,5,12,14,0), LocalDateTime.of(2026,5,12,15,30),
            90, null, true));
    }

    // ── MSG 5: validateAndSubmit ───────────────────────────────────
    public boolean validateAndSubmit(Appointment appt) {
        return appt.getName() != null
            && !appt.getName().isBlank()
            && appt.getDuration() > 0;
    }

    // ── MSG 6: checkTimeConflict ───────────────────────────────────
    public Appointment checkTimeConflict(LocalDateTime start, LocalDateTime end) {
        for (Appointment a : appointments) {
            if (start.isBefore(a.getEndTime()) && end.isAfter(a.getStartTime())) {
                return a; // conflict found
            }
        }
        return null;
    }

    // ── MSG 8: checkGroupMeetingMatch ──────────────────────────────
    public GroupMeeting checkGroupMeetingMatch(String name, int duration) {
        for (GroupMeeting gm : groupMeetings) {
            if (gm.getName().equalsIgnoreCase(name) &&
                Math.abs(gm.getDuration() - duration) <= 5) {
                return gm;
            }
        }
        return null;
    }

    // ── MSG 9d: addParticipant ─────────────────────────────────────
    public void addParticipant(String userId, GroupMeeting meeting) {
        meeting.addParticipant(userId);
        System.out.println("  ← MSG 9d: User '" + userId + "' đã được thêm vào participants list");
    }

    // ── MSG 10: recordAppointment ──────────────────────────────────
    public void recordAppointment(Appointment appt) {
        appointments.add(appt);
        System.out.println("  ← MSG 11: Calendar → appointment saved (id: " + appt.getId() + ")");
    }

    // ── MSG 12: saveNewReminder ────────────────────────────────────
    public void saveNewReminder(Reminder reminder) {
        reminderList.add(reminder);
        System.out.println("  ← MSG 13: ReminderList → reminder saved: " + reminder);
    }

    // ── Helpers ──────────────────────────────────────────────────
    public List<Appointment> getAppointments()   { return appointments; }
    public List<Reminder>    getReminderList()    { return reminderList; }
    public List<GroupMeeting> getGroupMeetings()  { return groupMeetings; }

    public boolean removeAppointment(String id) {
        return appointments.removeIf(a -> a.getId().equals(id));
    }
}
