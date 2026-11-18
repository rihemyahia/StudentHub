package com.example.spoonful;

import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;

import androidx.activity.EdgeToEdge;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowInsetsCompat;

public class AddSubjectActivity extends AppCompatActivity {
    EditText etSubjectName, etSubjectCode, etTeacher, etDescription;
    Button btnAddSubject;

    SubjectsPersistant subjectsPersistant;
    int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        EdgeToEdge.enable(this);
        setContentView(R.layout.activity_add_subject);
        etSubjectName = findViewById(R.id.etSubjectName);
etSubjectCode=findViewById(R.id.etSubjectCode);
        etTeacher = findViewById(R.id.etTeacher);
        etDescription = findViewById(R.id.etDescription);
        btnAddSubject = findViewById(R.id.btnAddSubject);

        subjectsPersistant = new SubjectsPersistant(this);

        userId = getIntent().getIntExtra("user_id", -1);
        btnAddSubject.setOnClickListener(v -> ajouter());

    }
    public void ajouter(){
        String name = etSubjectName.getText().toString().trim();
        String code = etSubjectCode.getText().toString().trim();
        String teacher = etTeacher.getText().toString().trim();
        String description = etDescription.getText().toString().trim();
        if (name.isEmpty() || code.isEmpty() || teacher.isEmpty() || description.isEmpty()) {
            Toast.makeText(this, "Veuillez remplir tous les champs", Toast.LENGTH_SHORT).show();
            return;
        }
        Subjects s = new Subjects(name, code, teacher, description, userId);
        long id = subjectsPersistant.ajouterSubjects(s);
        if (id > 0) {
            Toast.makeText(this, "Ajout réussi.", Toast.LENGTH_SHORT).show();
            finish();
        } else {
            Toast.makeText(this, "Echec de l'ajout d'un sujet", Toast.LENGTH_SHORT).show();
        }

    }
}