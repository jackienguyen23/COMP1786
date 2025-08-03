package com.example.universalyogaadmin;

import android.app.DatePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class AddEditInstanceActivity extends AppCompatActivity {
    private TextView classNameTextView;
    private EditText dateEditText, commentsEditText;
    private Spinner teacherSpinner;
    private Button saveButton, cancelButton;
    private DatabaseHelper dbHelper;
    private FirestoreHelper firestoreHelper;
    private String classId;
    private String instanceId;
    private String classDayOfWeek;
    private List<String> teacherIds;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_instance);

        dbHelper = new DatabaseHelper(this);
        firestoreHelper = new FirestoreHelper();

        classNameTextView = findViewById(R.id.classNameTextView);
        dateEditText = findViewById(R.id.dateEditText);
        teacherSpinner = findViewById(R.id.teacherSpinner);
        commentsEditText = findViewById(R.id.commentsEditText);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);

        classId = getIntent().getStringExtra("class_id");
        instanceId = getIntent().getStringExtra("instance_id");

        if (classId != null) {
            loadClassData();
        }

        teacherIds = new ArrayList<>();
        List<String> teachers = getTeachers();
        ArrayAdapter<String> teacherAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_item, teachers);
        teacherAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        teacherSpinner.setAdapter(teacherAdapter);

        dateEditText.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();
            DatePickerDialog datePicker = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        Calendar selectedDate = Calendar.getInstance();
                        selectedDate.set(year, month, dayOfMonth);
                        String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);

                        SimpleDateFormat sdf = new SimpleDateFormat("EEEE", Locale.getDefault());
                        String selectedDay = sdf.format(selectedDate.getTime());
                        if (!selectedDay.equals(classDayOfWeek)) {
                            Toast.makeText(this, "Selected date must be a " + classDayOfWeek, Toast.LENGTH_SHORT).show();
                            return;
                        }

                        dateEditText.setText(date);
                    }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
            datePicker.getDatePicker().setMinDate(today.getTimeInMillis());
            datePicker.show();
        });

        if (instanceId != null) {
            loadInstanceData();
            saveButton.setText(R.string.update);
        }

        saveButton.setOnClickListener(v -> saveInstance());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void loadClassData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CLASSES,
                new String[]{DatabaseHelper.COLUMN_CLASS_NAME, DatabaseHelper.COLUMN_DAY_OF_WEEK},
                DatabaseHelper.COLUMN_ID + "=?", new String[]{classId},
                null, null, null);
        if (cursor.moveToFirst()) {
            classNameTextView.setText("Class: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_NAME)));
            classDayOfWeek = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DAY_OF_WEEK));
        }
        cursor.close();
    }

    private List<String> getTeachers() {
        List<String> teachers = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_TEACHERS,
                new String[]{DatabaseHelper.COLUMN_TEACHER_ID, DatabaseHelper.COLUMN_FIRST_NAME, DatabaseHelper.COLUMN_LAST_NAME},
                null, null, null, null, DatabaseHelper.COLUMN_FIRST_NAME);
        while (cursor.moveToNext()) {
            String teacherId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEACHER_ID));
            String teacherName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIRST_NAME)) + " " +
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_NAME));
            teachers.add(teacherName);
            teacherIds.add(teacherId);
        }
        cursor.close();
        if (teachers.isEmpty()) {
            teachers.add("No teachers available");
            teacherIds.add("");
        }
        return teachers;
    }

    private void loadInstanceData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + DatabaseHelper.TABLE_INSTANCES + ".*, " +
                        DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_FIRST_NAME + ", " +
                        DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_LAST_NAME +
                        " FROM " + DatabaseHelper.TABLE_INSTANCES +
                        " JOIN " + DatabaseHelper.TABLE_TEACHERS +
                        " ON " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_TEACHER_ID_FK +
                        "=" + DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_TEACHER_ID +
                        " WHERE " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_INSTANCE_ID + "=?",
                new String[]{instanceId});
        if (cursor.moveToFirst()) {
            dateEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
            String teacherId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEACHER_ID_FK));
            String teacherName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIRST_NAME)) + " " +
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_NAME));
            commentsEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COMMENTS)));

            int teacherPosition = teacherIds.indexOf(teacherId);
            if (teacherPosition >= 0) {
                teacherSpinner.setSelection(teacherPosition);
            }
        }
        cursor.close();
    }

    private void saveInstance() {
        String date = dateEditText.getText().toString().trim();
        String comments = commentsEditText.getText().toString().trim();
        int teacherPosition = teacherSpinner.getSelectedItemPosition();

        if (date.isEmpty()) {
            Toast.makeText(this, "Date is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (teacherPosition < 0 || teacherIds.get(teacherPosition).isEmpty()) {
            Toast.makeText(this, "Please select a teacher", Toast.LENGTH_SHORT).show();
            return;
        }

        String teacherId = teacherIds.get(teacherPosition);

        // Check uniqueness
        SQLiteDatabase db = dbHelper.getWritableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_INSTANCES,
                new String[]{DatabaseHelper.COLUMN_INSTANCE_ID},
                DatabaseHelper.COLUMN_CLASS_ID + "=? AND " + DatabaseHelper.COLUMN_DATE + "=? AND " +
                        DatabaseHelper.COLUMN_TEACHER_ID_FK + "=? AND " + DatabaseHelper.COLUMN_INSTANCE_ID + "!=?",
                new String[]{classId, date, teacherId, instanceId != null ? instanceId : ""}, null, null, null);
        if (cursor.moveToFirst()) {
            cursor.close();
            Toast.makeText(this, "Teacher is already scheduled for this class on this date", Toast.LENGTH_SHORT).show();
            return;
        }
        cursor.close();

        if (firestoreHelper.isNetworkAvailable()) {
            FirebaseFirestore.getInstance().collection("instances")
                    .whereEqualTo("classId", classId)
                    .whereEqualTo("date", date)
                    .whereEqualTo("teacherId", teacherId)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (!querySnapshot.isEmpty() && (instanceId == null || !querySnapshot.getDocuments().get(0).getId().equals(instanceId))) {
                            Toast.makeText(this, "Teacher is already scheduled in Firestore", Toast.LENGTH_SHORT).show();
                        } else {
                            saveInstanceToDb(date, comments, teacherId);
                        }
                    });
        } else {
            saveInstanceToDb(date, comments, teacherId);
        }
    }

    private void saveInstanceToDb(String date, String comments, String teacherId) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CLASS_ID, classId);
        values.put(DatabaseHelper.COLUMN_DATE, date);
        values.put(DatabaseHelper.COLUMN_TEACHER_ID_FK, teacherId);
        values.put(DatabaseHelper.COLUMN_COMMENTS, comments.isEmpty() ? null : comments);
        values.put(DatabaseHelper.COLUMN_SYNC_STATUS, firestoreHelper.isNetworkAvailable() ? "SYNCED" : "PENDING");

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (instanceId == null) {
            instanceId = FirebaseFirestore.getInstance().collection("instances").document().getId();
            values.put(DatabaseHelper.COLUMN_INSTANCE_ID, instanceId);
            db.insert(DatabaseHelper.TABLE_INSTANCES, null, values);
            firestoreHelper.syncInstance(instanceId, values, this);
            Toast.makeText(this, "Instance added", Toast.LENGTH_SHORT).show();
        } else {
            db.update(DatabaseHelper.TABLE_INSTANCES, values,
                    DatabaseHelper.COLUMN_INSTANCE_ID + "=?", new String[]{instanceId});
            firestoreHelper.syncInstance(instanceId, values, this);
            Toast.makeText(this, "Instance updated", Toast.LENGTH_SHORT).show();
        }

        Intent intent = new Intent(this, ClassDetailActivity.class);
        intent.putExtra("class_id", classId);
        startActivity(intent);
        finish();
    }
}