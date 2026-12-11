package com.example.spoonful;

import android.content.Context;
import android.content.Intent;
import android.net.Uri;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.google.android.material.button.MaterialButton;
import com.google.android.material.card.MaterialCardView;

import java.util.ArrayList;

public class SubjectNoteAdapter extends RecyclerView.Adapter<SubjectNoteAdapter.NoteViewHolder> {
    public interface Listener {
        void onDelete(SubjectNote note);
        void onEdit(SubjectNote note);
        void onTogglePin(SubjectNote note);
    }

    private final Context context;
    private final Listener listener;
    private final int[] stickerColors;
    private ArrayList<SubjectNote> notes = new ArrayList<>();

    public SubjectNoteAdapter(Context context, Listener listener) {
        this.context = context;
        this.listener = listener;
        stickerColors = new int[]{
                context.getColor(R.color.note_sticker_yellow),
                context.getColor(R.color.note_sticker_lilac),
                context.getColor(R.color.note_sticker_mint),
                context.getColor(R.color.note_sticker_peach)
        };
    }

    public void setNotes(ArrayList<SubjectNote> notes) {
        this.notes = notes == null ? new ArrayList<>() : notes;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public NoteViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject_note, parent, false);
        return new NoteViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull NoteViewHolder holder, int position) {
        SubjectNote note = notes.get(position);
        holder.card.setCardBackgroundColor(stickerColors[(note.getId() - 1) % stickerColors.length]);
        holder.title.setText(note.getTitle());
        holder.content.setText(note.getContent());
        holder.pinned.setVisibility(note.isPinned() ? View.VISIBLE : View.GONE);
        holder.pin.setText(note.isPinned() ? R.string.note_unpin : R.string.note_pin);

        String link = note.getLink();
        if (link == null || link.trim().isEmpty()) {
            holder.link.setVisibility(View.GONE);
            holder.link.setOnClickListener(null);
        } else {
            holder.link.setText(link);
            holder.link.setVisibility(View.VISIBLE);
            holder.link.setOnClickListener(v -> openLink(link));
        }

        String attachmentUri = note.getAttachmentUri();
        if (attachmentUri == null || attachmentUri.trim().isEmpty()) {
            holder.attachment.setVisibility(View.GONE);
            holder.attachment.setOnClickListener(null);
        } else {
            String attachmentName = note.getAttachmentName() == null
                    ? attachmentUri : note.getAttachmentName();
            holder.attachment.setText(context.getString(R.string.note_attachment_added, attachmentName));
            holder.attachment.setVisibility(View.VISIBLE);
            holder.attachment.setOnClickListener(v -> openAttachment(note));
        }

        holder.pin.setOnClickListener(v -> listener.onTogglePin(note));
        holder.edit.setOnClickListener(v -> listener.onEdit(note));
        holder.delete.setOnClickListener(v -> listener.onDelete(note));
    }

    private void openAttachment(SubjectNote note) {
        try {
            String name = note.getAttachmentName() == null ? "" : note.getAttachmentName().toLowerCase();
            String mimeType = name.endsWith(".pdf") ? "application/pdf" : "image/*";
            Intent intent = new Intent(Intent.ACTION_VIEW)
                    .setDataAndType(Uri.parse(note.getAttachmentUri()), mimeType)
                    .addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            context.startActivity(intent);
        } catch (Exception e) {
            Toast.makeText(context, R.string.note_attachment_open_error, Toast.LENGTH_SHORT).show();
        }
    }

    private void openLink(String link) {
        try {
            context.startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(link)));
        } catch (Exception e) {
            Toast.makeText(context, R.string.note_invalid_url, Toast.LENGTH_SHORT).show();
        }
    }

    @Override
    public int getItemCount() {
        return notes.size();
    }

    static class NoteViewHolder extends RecyclerView.ViewHolder {
        final TextView title;
        final TextView pinned;
        final TextView content;
        final TextView link;
        final TextView attachment;
        final MaterialButton delete;
        final MaterialButton edit;
        final MaterialButton pin;
        final MaterialCardView card;

        NoteViewHolder(@NonNull View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.tvNoteTitle);
            pinned = itemView.findViewById(R.id.tvNotePinned);
            card = itemView.findViewById(R.id.cardSubjectNote);
            content = itemView.findViewById(R.id.tvNoteContent);
            link = itemView.findViewById(R.id.tvNoteLink);
            attachment = itemView.findViewById(R.id.tvNoteAttachment);
            pin = itemView.findViewById(R.id.btnPinNote);
            edit = itemView.findViewById(R.id.btnEditNote);
            delete = itemView.findViewById(R.id.btnDeleteNote);
        }
    }
}
