package com.example.spoonful;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import java.util.ArrayList;

public class EditSubjectActivity extends AppCompatActivity {

    EditText etSubjectName, etSubjectCode, etTeacher, etDescription;
    Button btnSaveSubject;

    SubjectsPersistant subjectsPersistant;

    int subjectId;
    int userId;

    Subjects subject;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_edit_subject);

        etSubjectName = findViewById(R.id.etSubjectName);
        etSubjectCode = findViewById(R.id.etSubjectCode);
        etTeacher = findViewById(R.id.etTeacher);
        etDescription = findViewById(R.id.etDescription);
        btnSaveSubject = findViewById(R.id.btnSaveSubject);

        subjectsPersistant = new SubjectsPersistant(this);

        subjectId = getIntent().getIntExtra("subject_id", -1);
        userId = getIntent().getIntExtra("user_id", -1);

        chargerSubject();

        btnSaveSubject.setOnClickListener(v -> modifierSubject());
    }

    private void chargerSubject() {

        ArrayList<Subjects> subjectsList = subjectsPersistant.getAll(userId);

        for (Subjects s : subjectsList) {
            if (s.getId() == subjectId) {
                subject = s;

                etSubjectName.setText(s.getName());
                etSubjectCode.setText(s.getCode());
                etTeacher.setText(s.getTeacher());
                etDescription.setText(s.getDescription());

                return;
            }
        }

        Toast.makeText(this, "Matière introuvable", Toast.LENGTH_SHORT).show();
        finish();
    }

    private void modifierSubject() {

        String name = etSubjectName.getText().toString().trim();
        String code = etSubjectCode.getText().toString().trim();
        String teacher = etTeacher.getText().toString().trim();
        String description = etDescription.getText().toString().trim();

        if (name.isEmpty()) {
            etSubjectName.setError("Saisir le nom");
            return;
        }

        if (code.isEmpty()) {
            etSubjectCode.setError("Saisir le code");
            return;
        }

        subject.setName(name);
        subject.setCode(code);
        subject.setTeacher(teacher);
        subject.setDescription(description);

        subjectsPersistant.modifier(subject, userId);

        Toast.makeText(this, "Matière modifiée avec succès",
                Toast.LENGTH_SHORT).show();

        finish();
    }
}