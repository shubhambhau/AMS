package com.attendance.app;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;
import java.util.List;

public class ManageDataActivity extends AppCompatActivity {

    // Lists to hold data for Spinners
    private List<ClassEntity> classList = new ArrayList<>();
    private List<Batch> batchListForStudent = new ArrayList<>();

    // Adapters
    private ArrayAdapter<ClassEntity> batchClassAdapter;
    private ArrayAdapter<ClassEntity> studentClassAdapter;
    private ArrayAdapter<Batch> studentBatchAdapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_manage_data);

        setupClassSection();
        setupBatchSection();
        setupSubjectSection();
        setupStudentSection();

        loadClasses();
    }

    private void loadClasses() {
        FirebaseHelper.getInstance().getClassesRef().get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    classList.clear();
                    List<ClassEntity> classes = queryDocumentSnapshots.toObjects(ClassEntity.class);
                    classList.addAll(classes);

                    if (batchClassAdapter != null) batchClassAdapter.notifyDataSetChanged();
                    if (studentClassAdapter != null) studentClassAdapter.notifyDataSetChanged();
                })
                .addOnFailureListener(e -> Toast.makeText(this, "Failed to load classes", Toast.LENGTH_SHORT).show());
    }

    private void loadBatchesForStudent(String classId) {
        FirebaseHelper.getInstance().getBatchesRef().whereEqualTo("classId", classId).get()
                .addOnSuccessListener(queryDocumentSnapshots -> {
                    batchListForStudent.clear();
                    List<Batch> batches = queryDocumentSnapshots.toObjects(Batch.class);
                    batchListForStudent.addAll(batches);
                    if (studentBatchAdapter != null) studentBatchAdapter.notifyDataSetChanged();
                });
    }

    private void setupClassSection() {
        EditText nameInput = findViewById(R.id.classNameInput);
        Button addBtn = findViewById(R.id.addClassBtn);

        addBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (!name.isEmpty()) {
                FirebaseHelper.getInstance().addClass(new ClassEntity(null, name))
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Class Added", Toast.LENGTH_SHORT).show();
                            nameInput.setText("");
                            loadClasses(); // Refresh lists
                        });
            }
        });
    }

    private void setupBatchSection() {
        Spinner classSpinner = findViewById(R.id.batchClassSpinner);
        EditText nameInput = findViewById(R.id.batchNameInput);
        Button addBtn = findViewById(R.id.addBatchBtn);

        batchClassAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
        batchClassAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        classSpinner.setAdapter(batchClassAdapter);

        addBtn.setOnClickListener(v -> {
            ClassEntity selectedClass = (ClassEntity) classSpinner.getSelectedItem();
            String name = nameInput.getText().toString().trim();

            if (selectedClass != null && !name.isEmpty()) {
                FirebaseHelper.getInstance().addBatch(new Batch(null, name, selectedClass.getId()))
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Batch Added", Toast.LENGTH_SHORT).show();
                            nameInput.setText("");
                        });
            } else {
                Toast.makeText(this, "Select Class and enter Batch Name", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void setupSubjectSection() {
        EditText nameInput = findViewById(R.id.subjectNameInput);
        Button addBtn = findViewById(R.id.addSubjectBtn);

        addBtn.setOnClickListener(v -> {
            String name = nameInput.getText().toString().trim();
            if (!name.isEmpty()) {
                FirebaseHelper.getInstance().addSubject(new Subject(null, name))
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Subject Added", Toast.LENGTH_SHORT).show();
                            nameInput.setText("");
                        });
            }
        });
    }

    private void setupStudentSection() {
        Spinner classSpinner = findViewById(R.id.studentClassSpinner);
        Spinner batchSpinner = findViewById(R.id.studentBatchSpinner);
        EditText nameInput = findViewById(R.id.studentNameInput);
        EditText rollInput = findViewById(R.id.studentRollInput);
        Button addBtn = findViewById(R.id.addStudentBtn);

        studentClassAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, classList);
        studentClassAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        classSpinner.setAdapter(studentClassAdapter);

        studentBatchAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, batchListForStudent);
        studentBatchAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        batchSpinner.setAdapter(studentBatchAdapter);

        classSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                ClassEntity selectedClass = classList.get(position);
                loadBatchesForStudent(selectedClass.getId());
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        });

        addBtn.setOnClickListener(v -> {
            ClassEntity selectedClass = (ClassEntity) classSpinner.getSelectedItem();
            Batch selectedBatch = (Batch) batchSpinner.getSelectedItem();
            String name = nameInput.getText().toString().trim();
            String roll = rollInput.getText().toString().trim();

            if (selectedClass != null && selectedBatch != null && !name.isEmpty() && !roll.isEmpty()) {
                Student student = new Student(null, name, roll, selectedClass.getId(), selectedBatch.getId());
                FirebaseHelper.getInstance().addStudent(student)
                        .addOnSuccessListener(aVoid -> {
                            Toast.makeText(this, "Student Added", Toast.LENGTH_SHORT).show();
                            nameInput.setText("");
                            rollInput.setText("");
                        });
            } else {
                Toast.makeText(this, "Please fill all fields", Toast.LENGTH_SHORT).show();
            }
        });
    }
}
