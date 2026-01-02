package com.attendance.app;

public class Student {
    private String id;
    private String name;
    private String rollNo;
    private String classId;
    private String batchId;

    public Student() {}

    public Student(String id, String name, String rollNo, String classId, String batchId) {
        this.id = id;
        this.name = name;
        this.rollNo = rollNo;
        this.classId = classId;
        this.batchId = batchId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public String getRollNo() { return rollNo; }
    public void setRollNo(String rollNo) { this.rollNo = rollNo; }
    public String getClassId() { return classId; }
    public void setClassId(String classId) { this.classId = classId; }
    public String getBatchId() { return batchId; }
    public void setBatchId(String batchId) { this.batchId = batchId; }
}
