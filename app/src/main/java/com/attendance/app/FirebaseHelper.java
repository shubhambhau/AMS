package com.attendance.app;

import com.google.android.gms.tasks.Task;
import com.google.firebase.auth.AuthResult;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.firestore.CollectionReference;
import com.google.firebase.firestore.FirebaseFirestore;
import com.google.firebase.firestore.Query;
import com.google.firebase.firestore.QuerySnapshot;
import com.google.firebase.firestore.WriteBatch;

import java.util.List;

public class FirebaseHelper {
    private static FirebaseHelper instance;
    private final FirebaseAuth auth;
    private final FirebaseFirestore db;

    private FirebaseHelper() {
        auth = FirebaseAuth.getInstance();
        db = FirebaseFirestore.getInstance();
    }

    public static synchronized FirebaseHelper getInstance() {
        if (instance == null) {
            instance = new FirebaseHelper();
        }
        return instance;
    }

    // Auth
    public Task<AuthResult> login(String email, String password) {
        return auth.signInWithEmailAndPassword(email, password);
    }

    public Task<AuthResult> register(String email, String password) {
        return auth.createUserWithEmailAndPassword(email, password);
    }

    public void logout() {
        auth.signOut();
    }

    public FirebaseUser getCurrentUser() {
        return auth.getCurrentUser();
    }

    // References
    public CollectionReference getClassesRef() { return db.collection("classes"); }
    public CollectionReference getBatchesRef() { return db.collection("batches"); }
    public CollectionReference getSubjectsRef() { return db.collection("subjects"); }
    public CollectionReference getStudentsRef() { return db.collection("students"); }
    public CollectionReference getSessionsRef() { return db.collection("sessions"); }
    public CollectionReference getAttendanceRef() { return db.collection("attendance"); }

    // CRUD - Add Helpers
    public Task<Void> addClass(ClassEntity classEntity) {
        String id = getClassesRef().document().getId();
        classEntity.setId(id);
        return getClassesRef().document(id).set(classEntity);
    }

    public Task<Void> addBatch(Batch batch) {
        String id = getBatchesRef().document().getId();
        batch.setId(id);
        return getBatchesRef().document(id).set(batch);
    }

    public Task<Void> addSubject(Subject subject) {
        String id = getSubjectsRef().document().getId();
        subject.setId(id);
        return getSubjectsRef().document(id).set(subject);
    }

    public Task<Void> addStudent(Student student) {
        String id = getStudentsRef().document().getId();
        student.setId(id);
        return getStudentsRef().document(id).set(student);
    }

    // Queries
    public Task<QuerySnapshot> getStudents(String classId, String batchId) {
        // If batch is "All" or null, we might just query by class, but usually for attendance we need exact batch.
        // Assuming user selects specific batch.
        return getStudentsRef()
                .whereEqualTo("classId", classId)
                .whereEqualTo("batchId", batchId)
                .orderBy("rollNo")
                .get();
    }

    // Transactional Save for Attendance
    public Task<Void> saveAttendance(AttendanceSession session, List<AttendanceRecord> records) {
        WriteBatch batch = db.batch();

        // 1. Save Session
        String sessionId = getSessionsRef().document().getId();
        session.setId(sessionId);
        batch.set(getSessionsRef().document(sessionId), session);

        // 2. Save Records
        for (AttendanceRecord record : records) {
            String recordId = getAttendanceRef().document().getId();
            record.setId(recordId);
            record.setSessionId(sessionId);
            batch.set(getAttendanceRef().document(recordId), record);
        }

        return batch.commit();
    }
}
