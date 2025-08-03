package com.example.universalyogaadmin;

import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.MenuItem;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ClassDetailActivity extends AppCompatActivity {
    private DatabaseHelper dbHelper;
    private String classId;
    private boolean fromSearch;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_class_detail);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }

        dbHelper = new DatabaseHelper(this);
        classId = getIntent().getStringExtra("class_id");
        fromSearch = getIntent().getBooleanExtra("from_search", false);

        TextView classNameTextView = findViewById(R.id.classNameTextView);
        TextView dayTimeTextView = findViewById(R.id.dayTimeTextView);
        TextView capacityTextView = findViewById(R.id.capacityTextView);
        TextView durationTextView = findViewById(R.id.durationTextView);
        TextView priceTextView = findViewById(R.id.priceTextView);
        TextView typeTextView = findViewById(R.id.typeTextView);
        TextView difficultyTextView = findViewById(R.id.difficultyTextView);
        TextView equipmentTextView = findViewById(R.id.equipmentTextView);
        TextView descriptionTextView = findViewById(R.id.descriptionTextView);
        Button backButton = findViewById(R.id.backButton);
        Button editButton = findViewById(R.id.editButton);
        Button addInstanceButton = findViewById(R.id.addInstanceButton);

        if (classId != null) {
            loadClassData(classNameTextView, dayTimeTextView, capacityTextView, durationTextView,
                    priceTextView, typeTextView, difficultyTextView, equipmentTextView, descriptionTextView);
        }

        backButton.setOnClickListener(v -> navigateBack());
        editButton.setOnClickListener(v -> {
            Intent intent = new Intent(ClassDetailActivity.this, AddEditClassActivity.class);
            intent.putExtra("class_id", classId);
            startActivity(intent);
        });
        addInstanceButton.setOnClickListener(v -> {
            Intent intent = new Intent(ClassDetailActivity.this, AddEditInstanceActivity.class);
            intent.putExtra("class_id", classId);
            startActivity(intent);
        });
    }

    private void loadClassData(TextView classNameTextView, TextView dayTimeTextView, TextView capacityTextView,
                               TextView durationTextView, TextView priceTextView, TextView typeTextView,
                               TextView difficultyTextView, TextView equipmentTextView, TextView descriptionTextView) {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CLASSES, null,
                DatabaseHelper.COLUMN_ID + "=?", new String[]{classId},
                null, null, null);
        if (cursor.moveToFirst()) {
            classNameTextView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_NAME)));
            dayTimeTextView.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DAY_OF_WEEK)) + ", " +
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME)));
            capacityTextView.setText("Capacity: " + cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CAPACITY)));
            durationTextView.setText("Duration: " + cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DURATION)) + " min");
            priceTextView.setText("Price: £" + cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE)));
            typeTextView.setText("Type: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)));
            difficultyTextView.setText("Difficulty: " + cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY)));
            equipmentTextView.setText("Equipment: " + (cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EQUIPMENT)) != null ?
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EQUIPMENT)) : "None"));
            descriptionTextView.setText("Description: " + (cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)) != null ?
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)) : "None"));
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