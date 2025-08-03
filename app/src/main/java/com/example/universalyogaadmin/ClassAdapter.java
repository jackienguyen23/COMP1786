package com.example.universalyogaadmin;

import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.CheckBox;
import android.widget.ImageView;
import android.widget.TextView;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.Consumer;

public class ClassAdapter extends RecyclerView.Adapter<ClassAdapter.ClassViewHolder> {
    private List<YogaClass> classes;
    private final Context context;
    private final Consumer<YogaClass> onClassClickListener;
    private final Consumer<YogaClass> onClassLongClickListener;
    private final Consumer<Instance> onInstanceClickListener;
    private final Set<String> expandedClasses = new HashSet<>();
    public final Set<String> selectedClasses;

    public ClassAdapter(List<YogaClass> classes, Context context, Consumer<YogaClass> onClassClickListener,
                        Consumer<YogaClass> onClassLongClickListener, Consumer<Instance> onInstanceClickListener) {
        this.classes = classes;
        this.context = context;
        this.onClassClickListener = onClassClickListener;
        this.onClassLongClickListener = onClassLongClickListener;
        this.onInstanceClickListener = onInstanceClickListener != null ? onInstanceClickListener : instance -> {};
        this.selectedClasses = new HashSet<>();
    }

    @Override
    public ClassViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_class, parent, false);
        return new ClassViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ClassViewHolder holder, int position) {
        YogaClass yogaClass = classes.get(position);
        holder.classNameTextView.setText(yogaClass.getClassName());
        holder.dayTimeTextView.setText(yogaClass.getDayOfWeek() + ", " + yogaClass.getTime());
        holder.selectionCheckBox.setVisibility(selectedClasses.isEmpty() ? View.GONE : View.VISIBLE);
        holder.selectionCheckBox.setChecked(selectedClasses.contains(yogaClass.getId()));

        holder.itemView.setBackgroundResource(selectedClasses.contains(yogaClass.getId()) ?
                R.color.selected_item_background : android.R.color.transparent);

        boolean isExpanded = expandedClasses.contains(yogaClass.getId());
        holder.dropdownIndicator.setImageResource(isExpanded ?
                android.R.drawable.arrow_up_float : android.R.drawable.arrow_down_float);

        holder.itemView.setOnClickListener(v -> onClassClickListener.accept(yogaClass));
        holder.itemView.setOnLongClickListener(v -> {
            onClassLongClickListener.accept(yogaClass);
            return true;
        });

        holder.selectionCheckBox.setOnClickListener(v -> {
            if (holder.selectionCheckBox.isChecked()) {
                selectedClasses.add(yogaClass.getId());
            } else {
                selectedClasses.remove(yogaClass.getId());
            }
            notifyDataSetChanged();
            if (context instanceof MainActivity) {
                ((MainActivity) context).invalidateOptionsMenu();
            } else if (context instanceof SearchActivity) {
                ((SearchActivity) context).invalidateOptionsMenu();
            }
        });

        holder.instanceRecyclerView.setVisibility(isExpanded ? View.VISIBLE : View.GONE);
        if (isExpanded) {
            List<Instance> instances = getInstances(yogaClass.getId());
            InstanceAdapter instanceAdapter = new InstanceAdapter(instances, context, onInstanceClickListener, instance -> {
                notifyItemChanged(position);
            });
            holder.instanceRecyclerView.setLayoutManager(new LinearLayoutManager(context));
            holder.instanceRecyclerView.setAdapter(instanceAdapter);
        }
    }

    @Override
    public int getItemCount() {
        return classes.size();
    }

    public void updateClasses(List<YogaClass> newClasses) {
        this.classes = newClasses;
        notifyDataSetChanged();
    }

    public YogaClass getYogaClass(int position) {
        return classes.get(position);
    }

    public void toggleInstanceVisibility(String classId) {
        if (expandedClasses.contains(classId)) {
            expandedClasses.remove(classId);
        } else {
            expandedClasses.add(classId);
        }
        notifyDataSetChanged();
    }

    private List<Instance> getInstances(String classId) {
        List<Instance> instances = new ArrayList<>();
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + DatabaseHelper.TABLE_INSTANCES + ".*, " +
                        DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_FIRST_NAME + ", " +
                        DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_LAST_NAME +
                        " FROM " + DatabaseHelper.TABLE_INSTANCES +
                        " JOIN " + DatabaseHelper.TABLE_TEACHERS +
                        " ON " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_TEACHER_ID_FK +
                        "=" + DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_TEACHER_ID +
                        " WHERE " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_CLASS_ID + "=?",
                new String[]{classId});
        while (cursor.moveToNext()) {
            String teacherName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIRST_NAME)) + " " +
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_NAME));
            instances.add(new Instance(
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEACHER_ID_FK)),
                    teacherName,
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COMMENTS))
            ));
        }
        cursor.close();
        return instances;
    }

    static class ClassViewHolder extends RecyclerView.ViewHolder {
        TextView classNameTextView, dayTimeTextView;
        CheckBox selectionCheckBox;
        ImageView dropdownIndicator;
        RecyclerView instanceRecyclerView;

        ClassViewHolder(View itemView) {
            super(itemView);
            classNameTextView = itemView.findViewById(R.id.classNameTextView);
            dayTimeTextView = itemView.findViewById(R.id.dayTimeTextView);
            selectionCheckBox = itemView.findViewById(R.id.selectionCheckBox);
            dropdownIndicator = itemView.findViewById(R.id.dropdownIndicator);
            instanceRecyclerView = itemView.findViewById(R.id.instanceRecyclerView);
        }
    }
}