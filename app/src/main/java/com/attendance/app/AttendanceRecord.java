package com.attendance.app;

public class AttendanceRecord {
    private String id;
    private String sessionId;
    private String studentId;
    private String studentName; // Denormalized for easier reporting
    private String status; // Present, Absent, Late, Excused
    private String remarks;

    public AttendanceRecord() {}

    public AttendanceRecord(String id, String sessionId, String studentId, String studentName, String status, String remarks) {
        this.id = id;
        this.sessionId = sessionId;
        this.studentId = studentId;
        this.studentName = studentName;
        this.status = status;
        this.remarks = remarks;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getSessionId() { return sessionId; }
    public void setSessionId(String sessionId) { this.sessionId = sessionId; }
    public String getStudentId() { return studentId; }
    public void setStudentId(String studentId) { this.studentId = studentId; }
    public String getStudentName() { return studentName; }
    public void setStudentName(String studentName) { this.studentName = studentName; }
    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }
    public String getRemarks() { return remarks; }
    public void setRemarks(String remarks) { this.remarks = remarks; }
}
