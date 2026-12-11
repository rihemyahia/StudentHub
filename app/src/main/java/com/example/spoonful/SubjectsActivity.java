
package com.example.spoonful;

import android.content.Intent;
import android.os.Bundle;
import android.view.View;
import android.widget.Button;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SubjectsActivity extends AppCompatActivity {

    private RecyclerView rvSubjects;
    private View tvEmpty;
    private TextView tvCount;
    private Button btnAddSubject;

    private SubjectsPersistant subjectsPersistant;
    private ArrayList<Subjects> subjectsList;
    private SubjectsAdapter adapter;

    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_subjects);

        rvSubjects = findViewById(R.id.rvSubjects);
        tvEmpty = findViewById(R.id.tvEmpty);
        tvCount = findViewById(R.id.tvCount);
        btnAddSubject = findViewById(R.id.btnAddSubject);

        userId = getIntent().getIntExtra("user_id", -1);

        subjectsPersistant = new SubjectsPersistant(this);

        // Setup Bottom Navigation Bar
        NavigationHelper.setupBottomNav(this, R.id.nav_subjects, userId);

        rvSubjects.setLayoutManager(new LinearLayoutManager(this));

        btnAddSubject.setOnClickListener(v -> {
            Intent intent = new Intent(SubjectsActivity.this, AddSubjectActivity.class);
            intent.putExtra("user_id", userId);
            startActivity(intent);
        });
    }

    @Override
    protected void onResume() {
        super.onResume();
        afficherSubjects();
    }

    private void afficherSubjects() {

        subjectsList = subjectsPersistant.getAll(userId);

        if (tvCount != null) {
            tvCount.setText(String.valueOf(subjectsList.size()));
        }

        if (subjectsList.isEmpty()) {
            tvEmpty.setVisibility(View.VISIBLE);
            rvSubjects.setVisibility(View.GONE);
        } else {
            tvEmpty.setVisibility(View.GONE);
            rvSubjects.setVisibility(View.VISIBLE);

            adapter = new SubjectsAdapter(subjectsList);
            rvSubjects.setAdapter(adapter);
        }
    }
}
