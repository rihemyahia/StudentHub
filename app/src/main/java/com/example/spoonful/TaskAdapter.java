package com.example.spoonful;

import android.content.Context;
import android.content.res.ColorStateList;
import android.graphics.Color;
import android.graphics.Paint;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.Locale;

public class TaskAdapter extends RecyclerView.Adapter<TaskAdapter.TaskViewHolder> {

    /** Callback de clic sur un item. */
    public interface OnTaskClickListener {
        void onTaskClick(Task task);
    }

    private final Context context;
    private ArrayList<Task> tasks;
    private OnTaskClickListener listener;

    public TaskAdapter(Context context, ArrayList<Task> tasks) {
        this.context = context;
        this.tasks = (tasks != null) ? tasks : new ArrayList<>();
    }

    public void setOnTaskClickListener(OnTaskClickListener listener) {
        this.listener = listener;
    }

    /** Remplace la liste et rafraîchit l'affichage. */
    public void setTasks(ArrayList<Task> newTasks) {
        this.tasks = (newTasks != null) ? newTasks : new ArrayList<>();
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public TaskViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context)
                .inflate(R.layout.item_task, parent, false);
        return new TaskViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull TaskViewHolder holder, int position) {
        Task task = tasks.get(position);

        holder.tvTitle.setText(task.getTitle());
        holder.tvSubject.setText(
                task.getSubjectName() != null ? task.getSubjectName() : "—");

        // Bonus 4: Identifier les tâches en retard
        if (estEnRetard(task.getDueDate(), task.getStatus())) {
            holder.tvDate.setTextColor(Color.parseColor("#E53935")); // Rouge
            holder.tvDate.setText(task.getDueDate() + "  ⚠️ En retard");
        } else {
            holder.tvDate.setTextColor(Color.parseColor("#858DA5"));
            holder.tvDate.setText(task.getDueDate());
        }

        // Priorité
        holder.tvPriority.setText(task.getLocalizedPriority(context));
        holder.tvPriority.setBackgroundTintList(ColorStateList.valueOf(getPriorityColor(task.getPriority())));
        holder.tvPriority.setTextColor(Color.WHITE);

        // Statut
        holder.tvStatus.setText(task.getLocalizedStatus(context));
        holder.tvStatus.setBackgroundTintList(ColorStateList.valueOf(getStatusColor(task.getStatus())));
        holder.tvStatus.setTextColor(Color.WHITE);

        // Tâche terminée → barrée + alpha
        if (estTerminee(task.getStatus())) {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() | Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(0.6f);
            holder.itemView.setAlpha(0.7f);
        } else {
            holder.tvTitle.setPaintFlags(
                    holder.tvTitle.getPaintFlags() & ~Paint.STRIKE_THRU_TEXT_FLAG);
            holder.tvTitle.setAlpha(1f);
            holder.itemView.setAlpha(1f);
        }

        // Clic
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) listener.onTaskClick(task);
        });
    }

    @Override
    public int getItemCount() {
        return tasks == null ? 0 : tasks.size();
    }

    private boolean estTerminee(String status) {
        if (status == null) return false;
        String s = status.trim().toLowerCase();
        return s.equals("terminée") || s.equals("terminee") || s.equals("done");
    }

    private boolean estEnRetard(String dueDateStr, String status) {
        if (dueDateStr == null || dueDateStr.isEmpty() || estTerminee(status)) return false;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd", Locale.ROOT);
            Date dueDate = sdf.parse(dueDateStr);
            Date today = new Date();
            return dueDate != null && dueDate.before(today);
        } catch (Exception e) {
            return false;
        }
    }

    private int getPriorityColor(String priority) {
        if (priority == null) return Color.GRAY;
        switch (priority.trim().toLowerCase()) {
            case "élevée":
            case "elevee":
            case "high":
                return Color.parseColor("#C62828");   // rouge
            case "moyenne":
            case "medium":
                return Color.parseColor("#E65100");   // orange
            case "faible":
            case "low":
                return Color.parseColor("#2E7D32");   // vert
            default:
                return Color.GRAY;
        }
    }

    private int getStatusColor(String status) {
        if (status == null) return Color.GRAY;
        switch (status.trim().toLowerCase()) {
            case "terminée":
            case "terminee":
            case "done":
                return Color.parseColor("#2E7D32");   // vert
            case "en cours":
            case "in progress":
                return Color.parseColor("#1565C0");   // bleu
            case "à faire":
            case "a faire":
            case "todo":
            default:
                return Color.parseColor("#616161");   // gris
        }
    }

    /** ViewHolder. */
    public static class TaskViewHolder extends RecyclerView.ViewHolder {
        TextView tvTitle, tvSubject, tvDate, tvPriority, tvStatus;

        public TaskViewHolder(@NonNull View itemView) {
            super(itemView);
            tvTitle    = itemView.findViewById(R.id.tvTitle);
            tvSubject  = itemView.findViewById(R.id.tvSubject);
            tvDate     = itemView.findViewById(R.id.tvDate);
            tvPriority = itemView.findViewById(R.id.tvPriority);
            tvStatus   = itemView.findViewById(R.id.tvStatus);
        }
    }
}
