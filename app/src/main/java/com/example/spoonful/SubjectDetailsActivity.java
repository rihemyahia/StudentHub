
package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.widget.TextView;
import android.widget.Button;
import android.widget.Toast;
import android.content.DialogInterface;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;

import java.util.ArrayList;

public class SubjectDetailsActivity extends AppCompatActivity {

    private TextView tvName, tvCode, tvTeacher, tvDescription;
    private Button btnEditSubject, btnDeleteSubject;

    private SubjectsPersistant subjectsPersistant;

    private int subjectId;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subject_details);

        tvName = findViewById(R.id.tvSubjectName);
        tvCode = findViewById(R.id.tvSubjectCode);
        tvTeacher = findViewById(R.id.tvSubjectTeacher);
        tvDescription = findViewById(R.id.tvSubjectDescription);

        btnEditSubject = findViewById(R.id.btnEditSubject);
        btnDeleteSubject = findViewById(R.id.btnDeleteSubject);

        subjectsPersistant = new SubjectsPersistant(this);

        subjectId = getIntent().getIntExtra("subject_id", -1);
        userId = getIntent().getIntExtra("user_id", -1);

        afficherDetails(subjectId, userId);

        btnDeleteSubject.setOnClickListener(v -> supprimerSubject());

        btnEditSubject.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectDetailsActivity.this, EditSubjectActivity.class);
            intent.putExtra("subject_id", subjectId);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherDetails(subjectId, userId);
    }

    private void afficherDetails(int subjectId, int userId) {

        ArrayList<Subjects> subjectsList = subjectsPersistant.getAll(userId);

        for (Subjects s : subjectsList) {

            if (s.getId() == subjectId) {

                tvName.setText(s.getName());
                tvCode.setText(getString(R.string.subject_code_label, s.getCode()));
                tvTeacher.setText(getString(R.string.subject_teacher_label, s.getTeacher()));
                tvDescription.setText(getString(R.string.subject_description_label, s.getDescription()));

                return;
            }
        }

        Toast.makeText(this, R.string.subject_not_found,
                Toast.LENGTH_SHORT).show();
        finish();
    }

    private void supprimerSubject() {

        new AlertDialog.Builder(this)
                .setTitle("Supprimer la matière")
                .setMessage("Voulez-vous vraiment supprimer cette matière ?")
                .setPositiveButton("Oui", (dialog, which) -> {

                    subjectsPersistant.supprimer(subjectId, userId);

                    Toast.makeText(this, "Matière supprimée avec succès",
                            Toast.LENGTH_SHORT).show();

                    finish();
                })
                .setNegativeButton("Non", null)
                .show();
    }
}
