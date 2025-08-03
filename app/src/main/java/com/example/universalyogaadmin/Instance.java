package com.example.universalyogaadmin;

public class Instance {
    private String id;
    private String classId;
    private String date;
    private String teacherId;
    private String teacherName;
    private String comments;

    public Instance(String id, String classId, String date, String teacherId, String teacherName, String comments) {
        this.id = id;
        this.classId = classId;
        this.date = date;
        this.teacherId = teacherId;
        this.teacherName = teacherName;
        this.comments = comments;
    }

    public String getId() { return id; }
    public String getClassId() { return classId; }
    public String getDate() { return date; }
    public String getTeacherId() { return teacherId; }
    public String getTeacherName() { return teacherName; }
    public String getComments() { return comments; }
}