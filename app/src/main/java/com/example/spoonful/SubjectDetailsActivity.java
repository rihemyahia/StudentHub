
package com.example.spoonful;

import android.content.Intent;
import android.content.ContentResolver;
import android.database.Cursor;
import android.net.Uri;
import android.os.Bundle;
import android.provider.OpenableColumns;
import android.util.Patterns;
import android.view.LayoutInflater;
import android.widget.TextView;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Toast;
import android.view.View;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AlertDialog;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import com.google.android.material.button.MaterialButton;

public class SubjectDetailsActivity extends AppCompatActivity {

    private TextView tvName, tvCode, tvTeacher, tvDescription;
    private TextView tvNotesEmpty;
    private Button btnEditSubject, btnDeleteSubject, btnAddNote;
    private RecyclerView rvSubjectNotes;

    private SubjectsPersistant subjectsPersistant;
    private SubjectNotePersistant notePersistant;
    private SubjectNoteAdapter noteAdapter;
    private ActivityResultLauncher<String[]> attachmentPicker;
    private Uri selectedAttachmentUri;
    private String selectedAttachmentName;
    private TextView tvAttachmentSelection;
    private MaterialButton btnRemoveAttachment;

    private int subjectId;
    private int userId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        attachmentPicker = registerForActivityResult(new ActivityResultContracts.OpenDocument(), uri -> {
            if (uri == null) return;
            try {
                getContentResolver().takePersistableUriPermission(
                        uri, Intent.FLAG_GRANT_READ_URI_PERMISSION);
            } catch (SecurityException ignored) {
                // Some document providers do not grant persistable access.
            }
            selectedAttachmentUri = uri;
            selectedAttachmentName = getAttachmentName(uri);
            updateAttachmentSelection();
        });
        setContentView(R.layout.activity_subject_details);

        tvName = findViewById(R.id.tvSubjectName);
        tvCode = findViewById(R.id.tvSubjectCode);
        tvTeacher = findViewById(R.id.tvSubjectTeacher);
        tvDescription = findViewById(R.id.tvSubjectDescription);

        btnEditSubject = findViewById(R.id.btnEditSubject);
        btnDeleteSubject = findViewById(R.id.btnDeleteSubject);
        btnAddNote = findViewById(R.id.btnAddNote);
        rvSubjectNotes = findViewById(R.id.rvSubjectNotes);
        tvNotesEmpty = findViewById(R.id.tvNotesEmpty);

        subjectsPersistant = new SubjectsPersistant(this);
        notePersistant = new SubjectNotePersistant(this);
        noteAdapter = new SubjectNoteAdapter(this, new SubjectNoteAdapter.Listener() {
            @Override
            public void onDelete(SubjectNote note) {
                confirmDeleteNote(note);
            }

            @Override
            public void onEdit(SubjectNote note) {
                afficherDialogueNote(note);
            }

            @Override
            public void onTogglePin(SubjectNote note) {
                notePersistant.setPinned(note.getId(), subjectId, userId, !note.isPinned());
                chargerNotes();
            }
        });
        rvSubjectNotes.setLayoutManager(new LinearLayoutManager(this));
        rvSubjectNotes.setAdapter(noteAdapter);

        subjectId = getIntent().getIntExtra("subject_id", -1);
        userId = getIntent().getIntExtra("user_id", -1);

        afficherDetails(subjectId, userId);

        btnDeleteSubject.setOnClickListener(v -> supprimerSubject());
        btnAddNote.setOnClickListener(v -> afficherDialogueNouvelleNote());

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
        chargerNotes();
    }

    private void chargerNotes() {
        if (notePersistant == null || subjectId < 0 || userId < 0) return;
        java.util.ArrayList<SubjectNote> notes = notePersistant.getForSubject(subjectId, userId);
        noteAdapter.setNotes(notes);
        boolean empty = notes.isEmpty();
        tvNotesEmpty.setVisibility(empty ? View.VISIBLE : View.GONE);
        rvSubjectNotes.setVisibility(empty ? View.GONE : View.VISIBLE);
    }

    private void afficherDialogueNouvelleNote() {
        afficherDialogueNote(null);
    }

    private void afficherDialogueNote(SubjectNote existingNote) {
        View form = LayoutInflater.from(this).inflate(R.layout.dialog_add_subject_note, null);
        EditText etTitle = form.findViewById(R.id.etNoteTitle);
        EditText etContent = form.findViewById(R.id.etNoteContent);
        EditText etLink = form.findViewById(R.id.etNoteLink);
        tvAttachmentSelection = form.findViewById(R.id.tvAttachmentSelection);
        MaterialButton btnChooseAttachment = form.findViewById(R.id.btnChooseAttachment);
        btnRemoveAttachment = form.findViewById(R.id.btnRemoveAttachment);

        selectedAttachmentUri = existingNote == null || existingNote.getAttachmentUri() == null
                ? null : Uri.parse(existingNote.getAttachmentUri());
        selectedAttachmentName = existingNote == null ? null : existingNote.getAttachmentName();
        if (existingNote != null) {
            etTitle.setText(existingNote.getTitle());
            etContent.setText(existingNote.getContent());
            etLink.setText(existingNote.getLink());
        }
        updateAttachmentSelection();
        btnChooseAttachment.setOnClickListener(v -> attachmentPicker.launch(
                new String[]{"image/*", "application/pdf"}));
        btnRemoveAttachment.setOnClickListener(v -> {
            selectedAttachmentUri = null;
            selectedAttachmentName = null;
            updateAttachmentSelection();
        });

        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(existingNote == null ? R.string.note_add_title : R.string.note_edit_title)
                .setView(form)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(existingNote == null ? R.string.note_save : R.string.note_update, null)
                .create();
        dialog.setOnShowListener(ignored -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.bg_dialog_rounded);
            }
            dialog.getButton(AlertDialog.BUTTON_POSITIVE).setOnClickListener(v -> {
                    String title = etTitle.getText().toString().trim();
                    String content = etContent.getText().toString().trim();
                    String link = etLink.getText().toString().trim();

                    if (title.isEmpty()) {
                        etTitle.setError(getString(R.string.required_field));
                        etTitle.requestFocus();
                        return;
                    }
                    if (content.isEmpty()) {
                        etContent.setError(getString(R.string.required_field));
                        etContent.requestFocus();
                        return;
                    }

                    if (!link.isEmpty()) {
                        if (!link.matches("(?i)^https?://.*")) link = "https://" + link;
                        if (!Patterns.WEB_URL.matcher(link).matches()) {
                            etLink.setError(getString(R.string.note_invalid_url));
                            etLink.requestFocus();
                            return;
                        }
                    }

                    String attachmentUri = selectedAttachmentUri == null
                            ? null : selectedAttachmentUri.toString();
                    long result = existingNote == null
                            ? notePersistant.ajouter(subjectId, userId, title, content,
                                    link.isEmpty() ? null : link, attachmentUri, selectedAttachmentName)
                            : notePersistant.modifier(existingNote.getId(), subjectId, userId,
                                    title, content, link.isEmpty() ? null : link,
                                    attachmentUri, selectedAttachmentName);
                    if (result > 0) {
                        chargerNotes();
                        Toast.makeText(this, R.string.note_saved, Toast.LENGTH_SHORT).show();
                        dialog.dismiss();
                    } else {
                        Toast.makeText(this, R.string.note_save_failed, Toast.LENGTH_SHORT).show();
                    }
            });
        });
        dialog.setOnDismissListener(ignored -> {
            tvAttachmentSelection = null;
            btnRemoveAttachment = null;
        });
        dialog.show();
    }

    private void updateAttachmentSelection() {
        if (tvAttachmentSelection == null || btnRemoveAttachment == null) return;
        if (selectedAttachmentUri == null) {
            tvAttachmentSelection.setText(R.string.note_attachment_none);
            btnRemoveAttachment.setVisibility(View.GONE);
        } else {
            String name = selectedAttachmentName == null
                    ? selectedAttachmentUri.getLastPathSegment() : selectedAttachmentName;
            tvAttachmentSelection.setText(getString(R.string.note_attachment_added, name));
            btnRemoveAttachment.setVisibility(View.VISIBLE);
        }
    }

    private String getAttachmentName(Uri uri) {
        ContentResolver resolver = getContentResolver();
        try (Cursor cursor = resolver.query(uri,
                new String[]{OpenableColumns.DISPLAY_NAME}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                int nameColumn = cursor.getColumnIndex(OpenableColumns.DISPLAY_NAME);
                if (nameColumn >= 0) return cursor.getString(nameColumn);
            }
        } catch (Exception ignored) {
            // Fall back to the URI segment if the provider has no display name.
        }
        String fallback = uri.getLastPathSegment();
        return fallback == null ? getString(R.string.note_attachment_select) : fallback;
    }

    private void confirmDeleteNote(SubjectNote note) {
        AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle(R.string.note_delete_title)
                .setMessage(R.string.note_delete_message)
                .setNegativeButton(R.string.cancel, null)
                .setPositiveButton(R.string.delete, (confirmDialog, which) -> {
                    notePersistant.supprimer(note.getId(), subjectId, userId);
                    chargerNotes();
                    Toast.makeText(this, R.string.note_deleted, Toast.LENGTH_SHORT).show();
                })
                .create();
        dialog.setOnShowListener(ignored -> {
            if (dialog.getWindow() != null) {
                dialog.getWindow().setBackgroundDrawableResource(R.drawable.bg_dialog_rounded);
            }
        });
        dialog.show();
    }

    private void afficherDetails(int subjectId, int userId) {

        ArrayList<Subjects> subjectsList = subjectsPersistant.getAll(userId);

        for (Subjects s : subjectsList) {

            if (s.getId() == subjectId) {

                tvName.setText(s.getName());
                tvCode.setText(getString(R.string.subject_code_display, s.getCode()));
                String teacher = s.getTeacher() == null ? "" : s.getTeacher().trim();
                String description = s.getDescription() == null ? "" : s.getDescription().trim();
                tvTeacher.setText(getString(R.string.subject_teacher_display, teacher));
                tvTeacher.setVisibility(teacher.isEmpty() ? View.GONE : View.VISIBLE);
                tvDescription.setText(getString(R.string.subject_description_display, description));
                tvDescription.setVisibility(description.isEmpty() ? View.GONE : View.VISIBLE);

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
