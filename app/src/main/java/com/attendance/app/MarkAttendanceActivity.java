package com.attendance.app;

import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.Date;
import java.util.List;

public class MarkAttendanceActivity extends AppCompatActivity {

    private Spinner classSpinner, batchSpinner, subjectSpinner;
    private EditText timeSlotInput;
    private RadioGroup typeRadioGroup;
    private RecyclerView studentsRecyclerView;
    private Button fetchStudentsBtn, saveAttendanceBtn;

    private StudentsAdapter adapter;
    private List<Student> studentList = new ArrayList<>();

    // Spinner Data
    private List<ClassEntity> classList = new ArrayList<>();
    private List<Batch> batchList = new ArrayList<>();
    private List<Subject> subjectList = new ArrayList<>();

    private ArrayAdapter<ClassEntity> classAdapter;
    private ArrayAdapter<Batch> batchAdapter;
    private ArrayAdapter<Subject> subjectAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_mark_attendance);

        classSpinner = findViewById(R.id.classSpinner);
        batchSpinner = findViewById(R.id.batchSpinner);
        subjectSpinner = findViewById(R.id.subjectSpinner);
        timeSlotInput = findViewById(R.id.timeSlotInput);
        typeRadioGroup = findViewById(R.id.typeRadioGroup);
        studentsRecyclerView = findViewById(R.id.studentsRecyclerView);
        fetchStudentsBtn = findViewById(R.id.fetchStudentsBtn);
        saveAttendanceBtn = findViewById(R.id.saveAttendanceBtn);

        studentsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new StudentsAdapter(studentList);
        studentsRecyclerView.setAdapter(adapter);

        setupSpinners();

        fetchStudentsBtn.setOnClickListener(v -> fetchStudents());
        saveAttendanceBtn.setOnClickListener(v -> saveAttendance());
    }

    private void setupSpinners() {
        classAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
        classAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        classSpinner.setAdapter(classAdapter);

        batchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batchList);
        batchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchSpinner.setAdapter(batchAdapter);

        subjectAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, subjectList);
        subjectAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        subjectSpinner.setAdapter(subjectAdapter);

        // Load Classes
        FirebaseHelper.getInstance().getClassesRef().get().addOnSuccessListener(qs -> {
            classList.clear();
            classList.addAll(qs.toObjects(ClassEntity.class));
            classAdapter.notifyDataSetChanged();
        });

        // Load Subjects
        FirebaseHelper.getInstance().getSubjectsRef().get().addOnSuccessListener(qs -> {
            subjectList.clear();
            subjectList.addAll(qs.toObjects(Subject.class));
            subjectAdapter.notifyDataSetChanged();
        });

        // Load Batches on Class Select
        classSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                if(classList.isEmpty()) return;
                String classId = classList.get(position).getId();
                FirebaseHelper.getInstance().getBatchesRef().whereEqualTo("classId", classId).get()
                    .addOnSuccessListener(qs -> {
                        batchList.clear();
                        batchList.addAll(qs.toObjects(Batch.class));
                        batchAdapter.notifyDataSetChanged();
                    });
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });
    }

    private void fetchStudents() {
        ClassEntity selectedClass = (ClassEntity) classSpinner.getSelectedItem();
        Batch selectedBatch = (Batch) batchSpinner.getSelectedItem();

        if (selectedClass == null || selectedBatch == null) {
            Toast.makeText(this, "Select Class and Batch", Toast.LENGTH_SHORT).show();
            return;
        }

        FirebaseHelper.getInstance().getStudents(selectedClass.getId(), selectedBatch.getId())
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    studentList.clear();
                    List<Student> students = queryDocumentSnapshots.toObjects(Student.class);
                    studentList.addAll(students);
                    adapter.resetState(studentList.size());
                    adapter.notifyDataSetChanged();
                    Toast.makeText(this, "Loaded " + students.size() + " students", Toast.LENGTH_SHORT).show();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Error: " + e.getMessage(), Toast.LENGTH_SHORT).show());
    }

    private void saveAttendance() {
        if (studentList.isEmpty()) return;

        ClassEntity selectedClass = (ClassEntity) classSpinner.getSelectedItem();
        Batch selectedBatch = (Batch) batchSpinner.getSelectedItem();
        Subject selectedSubject = (Subject) subjectSpinner.getSelectedItem();
        String timeSlot = timeSlotInput.getText().toString().trim();

        int selectedTypeId = typeRadioGroup.getCheckedRadioButtonId();
        String type = selectedTypeId == R.id.radioTheory ? "Theory" : "Practical";

        if (selectedSubject == null || timeSlot.isEmpty()) {
            Toast.makeText(this, "Select Subject and Time Slot", Toast.LENGTH_SHORT).show();
            return;
        }

        AttendanceSession session = new AttendanceSession(
                null, new Date(), selectedClass.getId(), selectedBatch.getId(), selectedSubject.getId(), type, timeSlot,
                FirebaseHelper.getInstance().getCurrentUser().getUid()
        );

        List<AttendanceRecord> records = adapter.getAttendanceRecords();

        FirebaseHelper.getInstance().saveAttendance(session, records)
                .addOnSuccessListener(aVoid -> {
                    Toast.makeText(this, "Attendance Saved!", Toast.LENGTH_LONG).show();
                    finish();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Save Failed: " + e.getMessage(), Toast.LENGTH_LONG).show());
    }

    // Inner Adapter Class
    private class StudentsAdapter extends RecyclerView.Adapter<StudentsAdapter.ViewHolder> {
        private final List<Student> students;
        private String[] attendanceStates;
        private String[] remarks;

        public StudentsAdapter(List<Student> students) {
            this.students = students;
        }

        public void resetState(int size) {
            attendanceStates = new String[size];
            remarks = new String[size];
            for(int i=0; i<size; i++) {
                attendanceStates[i] = "Present";
                remarks[i] = ""; // Initialize empty string
            }
        }

        @NonNull
        @Override
        public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
            View view = LayoutInflater.from(parent.getContext())
                    .inflate(R.layout.item_student_attendance, parent, false);
            return new ViewHolder(view);
        }

        @Override
        public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
            Student student = students.get(position);
            holder.studentName.setText(student.getName());
            holder.studentRoll.setText(student.getRollNo());

            // Remove previous listeners to prevent unwanted triggering during binding
            holder.remarksInput.setOnFocusChangeListener(null);
            // Better: We are not removing TextWatcher here which is complex in vanilla Android without custom Views.
            // But we will re-set the text which triggers watcher.
            // To solve this properly:

            // 1. Bind State
            String status = attendanceStates[position];
            holder.bindStatus(status);

            String remark = remarks[position];
            holder.bindRemark(remark);
        }

        @Override
        public int getItemCount() {
            return students.size();
        }

        public List<AttendanceRecord> getAttendanceRecords() {
            List<AttendanceRecord> records = new ArrayList<>();
            for (int i = 0; i < students.size(); i++) {
                Student s = students.get(i);
                String status = attendanceStates[i];
                String remark = remarks[i];
                records.add(new AttendanceRecord(null, null, s.getId(), s.getName(), status, remark));
            }
            return records;
        }

        class ViewHolder extends RecyclerView.ViewHolder {
            TextView studentName, studentRoll;
            RadioGroup statusRadioGroup;
            EditText remarksInput;
            TextWatcher textWatcher;

            public ViewHolder(@NonNull View itemView) {
                super(itemView);
                studentName = itemView.findViewById(R.id.studentName);
                studentRoll = itemView.findViewById(R.id.studentRoll);
                statusRadioGroup = itemView.findViewById(R.id.statusRadioGroup);
                remarksInput = itemView.findViewById(R.id.remarksInput);

                statusRadioGroup.setOnCheckedChangeListener((group, checkedId) -> {
                     int pos = getAdapterPosition();
                     if (pos != RecyclerView.NO_POSITION && attendanceStates != null) {
                         String status = "Present";
                         if (checkedId == R.id.radioAbsent) status = "Absent";
                         else if (checkedId == R.id.radioLate) status = "Late";
                         else if (checkedId == R.id.radioExcused) status = "Excused";

                         attendanceStates[pos] = status;
                     }
                });
            }

            void bindStatus(String status) {
                 if("Present".equals(status)) statusRadioGroup.check(R.id.radioPresent);
                 else if("Absent".equals(status)) statusRadioGroup.check(R.id.radioAbsent);
                 else if("Late".equals(status)) statusRadioGroup.check(R.id.radioLate);
                 else if("Excused".equals(status)) statusRadioGroup.check(R.id.radioExcused);
            }

            void bindRemark(String remark) {
                // Remove existing watcher to avoid loops or wrong updates during bind
                if (textWatcher != null) {
                    remarksInput.removeTextChangedListener(textWatcher);
                }

                remarksInput.setText(remark);

                textWatcher = new TextWatcher() {
                    @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
                    @Override public void onTextChanged(CharSequence s, int start, int before, int count) {}
                    @Override public void afterTextChanged(Editable s) {
                        int pos = getAdapterPosition();
                        if (pos != RecyclerView.NO_POSITION && remarks != null) {
                            remarks[pos] = s.toString();
                        }
                    }
                };
                remarksInput.addTextChangedListener(textWatcher);
            }
        }
    }
}
