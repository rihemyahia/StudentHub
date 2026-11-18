
package com.example.spoonful;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;

public class SubjectsAdapter extends RecyclerView.Adapter<SubjectsAdapter.SubjectViewHolder> {

    private ArrayList<Subjects> subjectsList;

    public SubjectsAdapter(ArrayList<Subjects> subjectsList) {
        this.subjectsList = subjectsList;
    }

    public static class SubjectViewHolder extends RecyclerView.ViewHolder {

        TextView tvName, tvCode, tvTeacher, tvDescription;

        public SubjectViewHolder(@NonNull View itemView) {
            super(itemView);

            tvName = itemView.findViewById(R.id.tvSubjectName);
            tvCode = itemView.findViewById(R.id.tvSubjectCode);
            tvTeacher = itemView.findViewById(R.id.tvSubjectTeacher);
            tvDescription = itemView.findViewById(R.id.tvSubjectDescription);
        }
    }

    @NonNull
    @Override
    public SubjectViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_subject, parent, false);

        return new SubjectViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull SubjectViewHolder holder, int position) {

        Subjects subject = subjectsList.get(position);

        holder.tvName.setText(subject.getName());
        holder.tvCode.setText(subject.getCode());
        holder.tvTeacher.setText(subject.getTeacher());
        holder.tvDescription.setText(subject.getDescription());
    }

    @Override
    public int getItemCount() {
        return subjectsList.size();
    }
}
