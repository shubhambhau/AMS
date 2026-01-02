package com.attendance.app;

import java.util.Date;

public class AttendanceSession {
    private String id;
    private Date date;
    private String classId;
    private String batchId;
    private String subjectId;
    private String type; // Theory or Practical
    private String timeSlot;
    private String facultyId;

    public AttendanceSession() {}

    public AttendanceSession(String id, Date date, String classId, String batchId, String subjectId, String type, String timeSlot, String facultyId) {
        this.id = id;
        this.date = date;
        this.classId = classId;
        this.batchId = batchId;
        this.subjectId = subjectId;
        this.type = type;
        this.timeSlot = timeSlot;
        this.facultyId = facultyId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public Date getDate() { return date; }
    public void setDate(Date date) { this.date = date; }
    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
    public String getSubjectId() { return subjectId; }
    public void setSubjectId(String subjectId) { this.subjectId = subjectId; }
    public String getType() { return type; }
    public void setType(String type) { this.type = type; }
    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }
    public String getFacultyId() { return facultyId; }
    public void setFacultyId(String facultyId) { this.facultyId = facultyId; }
}
