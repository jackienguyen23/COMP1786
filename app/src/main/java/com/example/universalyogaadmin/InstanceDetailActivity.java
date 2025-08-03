package com.example.universalyogaadmin;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class InstanceDetailActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private String instanceId;
    private String classId;
    private boolean fromSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_instance_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        instanceId = getIntent().getStringExtra("instance_id");
        fromSearch = getIntent().getBooleanExtra("from_search", false);

        TextView classNameTextView = findViewById(R.id.classNameTextView);
        TextView dateTextView = findViewById(R.id.dateTextView);
        TextView teacherTextView = findViewById(R.id.teacherTextView);
        TextView commentsTextView = findViewById(R.id.commentsTextView);
        Button backButton = findViewById(R.id.backButton);
        Button editButton = findViewById(R.id.editButton);

        if (instanceId != null) {
            loadInstanceData(classNameTextView, dateTextView, teacherTextView, commentsTextView);
        }

        backButton.setOnClickListener(v -> navigateBack());
        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(InstanceDetailActivity.this, AddEditInstanceActivity.class);
            intent.putExtra("instance_id", instanceId);
            intent.putExtra("class_id", classId);
            startActivity(intent);
        });
    }

    private void loadInstanceData(TextView classNameTextView, TextView dateTextView, TextView teacherTextView, TextView commentsTextView) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT " + DatabaseHelper.TABLE_INSTANCES + ".*, " +
                        DatabaseHelper.TABLE_CLASSES + "." + DatabaseHelper.COLUMN_CLASS_NAME + ", " +
                        DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_CLASS_ID + ", " +
                        DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_FIRST_NAME + ", " +
                        DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_LAST_NAME +
                        " FROM " + DatabaseHelper.TABLE_INSTANCES +
                        " JOIN " + DatabaseHelper.TABLE_CLASSES +
                        " ON " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_CLASS_ID +
                        "=" + DatabaseHelper.TABLE_CLASSES + "." + DatabaseHelper.COLUMN_ID +
                        " JOIN " + DatabaseHelper.TABLE_TEACHERS +
                        " ON " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_TEACHER_ID_FK +
                        "=" + DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_TEACHER_ID +
                        " WHERE " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_INSTANCE_ID + "=?",
                new String[]{instanceId});
        if (cursor.moveToFirst()) {
            classNameTextView.setText("Class: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_NAME)));
            dateTextView.setText("Date: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DATE)));
            String teacherName = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_FIRST_NAME)) + " " +
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_LAST_NAME));
            teacherTextView.setText("Teacher: " + teacherName);
            commentsTextView.setText("Comments: " + (cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COMMENTS)) != null ?
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_COMMENTS)) : "None"));
            classId = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_ID));
        }
        cursor.close();
    }

    private void navigateBack() {
        Intent intent = new Intent(this, fromSearch ? SearchActivity.class : MainActivity.class);
        startActivity(intent);
        finish();
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        if (item.getItemId() == android.R.id.home) {
            navigateBack();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }
}