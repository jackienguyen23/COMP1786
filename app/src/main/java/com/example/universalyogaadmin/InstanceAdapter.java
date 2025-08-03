package com.example.universalyogaadmin;

import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.appcompat.app.AlertDialog;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import java.util.function.Consumer;

public class InstanceAdapter extends RecyclerView.Adapter<InstanceAdapter.InstanceViewHolder> {
    private final List<Instance> instances;
    private final Context context;
    private final Consumer<Instance> onInstanceClickListener;
    private final Consumer<Instance> onInstanceDeleteListener;
    private final FirestoreHelper firestoreHelper;

    public InstanceAdapter(List<Instance> instances, Context context, Consumer<Instance> onInstanceClickListener,
                           Consumer<Instance> onInstanceDeleteListener) {
        this.instances = instances;
        this.context = context;
        this.onInstanceClickListener = onInstanceClickListener;
        this.onInstanceDeleteListener = onInstanceDeleteListener;
        this.firestoreHelper = new FirestoreHelper();
    }

    @Override
    public InstanceViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_instance, parent, false);
        return new InstanceViewHolder(view);
    }

    @Override
    public void onBindViewHolder(InstanceViewHolder holder, int position) {
        Instance instance = instances.get(position);
        holder.dateTextView.setText(instance.getDate());
        holder.teacherTextView.setText("Teacher: " + instance.getTeacherName());

        // Handle instance click
        holder.itemView.setOnClickListener(v -> onInstanceClickListener.accept(instance));

        // Handle long-press to delete
        holder.itemView.setOnLongClickListener(v -> {
            new AlertDialog.Builder(context)
                    .setTitle("Delete Instance")
                    .setMessage("Are you sure you want to delete this instance on " + instance.getDate() + "?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        DatabaseHelper dbHelper = new DatabaseHelper(context);
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        db.delete(DatabaseHelper.TABLE_INSTANCES,
                                DatabaseHelper.COLUMN_INSTANCE_ID + "=?",
                                new String[]{instance.getId()});
                        db.close();
                        firestoreHelper.deleteInstance(instance.getId(), context);
                        instances.remove(position);
                        notifyItemRemoved(position);
                        onInstanceDeleteListener.accept(instance);
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        });
    }

    @Override
    public int getItemCount() {
        return instances.size();
    }

    static class InstanceViewHolder extends RecyclerView.ViewHolder {
        TextView dateTextView, teacherTextView, commentsTextView;

        InstanceViewHolder(View itemView) {
            super(itemView);
            dateTextView = itemView.findViewById(R.id.dateTextView);
            teacherTextView = itemView.findViewById(R.id.teacherTextView);
            commentsTextView = itemView.findViewById(R.id.commentsTextView);
        }
    }
}