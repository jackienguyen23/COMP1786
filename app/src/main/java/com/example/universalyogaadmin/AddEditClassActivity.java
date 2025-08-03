package com.example.universalyogaadmin;

import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import androidx.appcompat.app.AppCompatActivity;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.List;

public class AddEditClassActivity extends AppCompatActivity {
    private EditText classNameEditText, timeEditText, capacityEditText, priceEditText, descriptionEditText;
    private Spinner dayOfWeekSpinner, typeSpinner, difficultySpinner;
    private RadioGroup durationRadioGroup;
    private RadioButton duration60, duration90, duration120;
    private CheckBox yogaMatCheckBox, strapCheckBox, blockCheckBox, bolsterCheckBox;
    private Button saveButton, cancelButton;
    private TextView classNameTitleTextView;
    private DatabaseHelper dbHelper;
    private FirestoreHelper firestoreHelper;
    private String classId;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_add_edit_class);

        dbHelper = new DatabaseHelper(this);
        firestoreHelper = new FirestoreHelper();
        classNameEditText = findViewById(R.id.classNameEditText);
        timeEditText = findViewById(R.id.timeEditText);
        capacityEditText = findViewById(R.id.capacityEditText);
        priceEditText = findViewById(R.id.priceEditText);
        descriptionEditText = findViewById(R.id.descriptionEditText);
        dayOfWeekSpinner = findViewById(R.id.dayOfWeekSpinner);
        typeSpinner = findViewById(R.id.typeSpinner);
        difficultySpinner = findViewById(R.id.difficultySpinner);
        durationRadioGroup = findViewById(R.id.durationRadioGroup);
        duration60 = findViewById(R.id.duration60);
        duration90 = findViewById(R.id.duration90);
        duration120 = findViewById(R.id.duration120);
        yogaMatCheckBox = findViewById(R.id.yogaMatCheckBox);
        strapCheckBox = findViewById(R.id.strapCheckBox);
        blockCheckBox = findViewById(R.id.blockCheckBox);
        bolsterCheckBox = findViewById(R.id.bolsterCheckBox);
        saveButton = findViewById(R.id.saveButton);
        cancelButton = findViewById(R.id.cancelButton);
        classNameTitleTextView = findViewById(R.id.classNameTitleTextView);

        ArrayAdapter<CharSequence> dayAdapter = ArrayAdapter.createFromResource(
                this, R.array.days_of_week, android.R.layout.simple_spinner_item);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dayOfWeekSpinner.setAdapter(dayAdapter);

        ArrayAdapter<CharSequence> typeAdapter = ArrayAdapter.createFromResource(
                this, R.array.class_types, android.R.layout.simple_spinner_item);
        typeAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        typeSpinner.setAdapter(typeAdapter);

        ArrayAdapter<CharSequence> difficultyAdapter = ArrayAdapter.createFromResource(
                this, R.array.difficulties, android.R.layout.simple_spinner_item);
        difficultyAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        difficultySpinner.setAdapter(difficultyAdapter);

        timeEditText.setOnClickListener(v -> {
            Calendar now = Calendar.getInstance();
            TimePickerDialog timePicker = new TimePickerDialog(this,
                    (view, hourOfDay, minute) -> {
                        String time = String.format("%02d:%02d", hourOfDay, minute);
                        timeEditText.setText(time);
                    }, now.get(Calendar.HOUR_OF_DAY), now.get(Calendar.MINUTE), true);
            timePicker.show();
        });

        classId = getIntent().getStringExtra("class_id");
        if (classId != null) {
            loadClassData();
            saveButton.setText(R.string.update);
            classNameTitleTextView.setVisibility(View.VISIBLE);
            classNameTitleTextView.setText("Class: " + classNameEditText.getText().toString());
        } else {
            duration60.setChecked(true);
        }

        saveButton.setOnClickListener(v -> saveClass());
        cancelButton.setOnClickListener(v -> finish());
    }

    private void loadClassData() {
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CLASSES, null,
                DatabaseHelper.COLUMN_ID + "=?", new String[]{classId},
                null, null, null);
        if (cursor.moveToFirst()) {
            classNameEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_NAME)));
            String day = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DAY_OF_WEEK));
            timeEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME)));
            capacityEditText.setText(String.valueOf(cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CAPACITY))));
            int duration = cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DURATION));
            priceEditText.setText(String.valueOf(cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE))));
            String type = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE));
            String difficulty = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY));
            String equipment = cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EQUIPMENT));
            descriptionEditText.setText(cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION)));

            ArrayAdapter<CharSequence> dayAdapter = (ArrayAdapter<CharSequence>) dayOfWeekSpinner.getAdapter();
            dayOfWeekSpinner.setSelection(dayAdapter.getPosition(day));

            ArrayAdapter<CharSequence> typeAdapter = (ArrayAdapter<CharSequence>) typeSpinner.getAdapter();
            typeSpinner.setSelection(typeAdapter.getPosition(type));

            ArrayAdapter<CharSequence> difficultyAdapter = (ArrayAdapter<CharSequence>) difficultySpinner.getAdapter();
            difficultySpinner.setSelection(difficultyAdapter.getPosition(difficulty));

            if (duration == 60) duration60.setChecked(true);
            else if (duration == 90) duration90.setChecked(true);
            else if (duration == 120) duration120.setChecked(true);

            if (equipment != null) {
                List<String> equipmentList = Arrays.asList(equipment.split(","));
                yogaMatCheckBox.setChecked(equipmentList.contains(getString(R.string.equipment_yoga_mat)));
                strapCheckBox.setChecked(equipmentList.contains(getString(R.string.equipment_strap)));
                blockCheckBox.setChecked(equipmentList.contains(getString(R.string.equipment_block)));
                bolsterCheckBox.setChecked(equipmentList.contains(getString(R.string.equipment_bolster)));
            }
        }
        cursor.close();
    }

    private void saveClass() {
        String className = classNameEditText.getText().toString().trim();
        String dayOfWeek = dayOfWeekSpinner.getSelectedItem().toString();
        String time = timeEditText.getText().toString().trim();
        String capacityStr = capacityEditText.getText().toString().trim();
        String priceStr = priceEditText.getText().toString().trim();
        String type = typeSpinner.getSelectedItem().toString();
        String difficulty = difficultySpinner.getSelectedItem().toString();
        String description = descriptionEditText.getText().toString().trim();

        List<String> equipmentList = new ArrayList<>();
        if (yogaMatCheckBox.isChecked()) equipmentList.add(getString(R.string.equipment_yoga_mat));
        if (strapCheckBox.isChecked()) equipmentList.add(getString(R.string.equipment_strap));
        if (blockCheckBox.isChecked()) equipmentList.add(getString(R.string.equipment_block));
        if (bolsterCheckBox.isChecked()) equipmentList.add(getString(R.string.equipment_bolster));
        String equipment = equipmentList.isEmpty() ? null : String.join(",", equipmentList);

        if (className.isEmpty()) {
            Toast.makeText(this, "Class name is required", Toast.LENGTH_SHORT).show();
            return;
        }

        if (time.isEmpty()) {
            Toast.makeText(this, "Time is required", Toast.LENGTH_SHORT).show();
            return;
        }

        int capacity;
        try {
            capacity = Integer.parseInt(capacityStr);
            if (capacity < 10 || capacity > 60) {
                Toast.makeText(this, "Capacity must be between 10 and 60", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid capacity", Toast.LENGTH_SHORT).show();
            return;
        }

        int duration;
        if (duration60.isChecked()) duration = 60;
        else if (duration90.isChecked()) duration = 90;
        else duration = 120;

        double price;
        try {
            price = Double.parseDouble(priceStr);
            if (price < 10 || price > 60) {
                Toast.makeText(this, "Price must be between £10 and £60", Toast.LENGTH_SHORT).show();
                return;
            }
        } catch (NumberFormatException e) {
            Toast.makeText(this, "Invalid price", Toast.LENGTH_SHORT).show();
            return;
        }

        // Check class_name uniqueness
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CLASSES, new String[]{DatabaseHelper.COLUMN_ID},
                DatabaseHelper.COLUMN_CLASS_NAME + "=? AND " + DatabaseHelper.COLUMN_ID + "!=?",
                new String[]{className, classId != null ? classId : ""}, null, null, null);
        if (cursor.moveToFirst()) {
            cursor.close();
            Toast.makeText(this, "Class name must be unique", Toast.LENGTH_SHORT).show();
            return;
        }
        cursor.close();

        if (firestoreHelper.isNetworkAvailable()) {
            FirebaseFirestore.getInstance().collection("classes")
                    .whereEqualTo("className", className)
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        if (!querySnapshot.isEmpty() && (classId == null || !querySnapshot.getDocuments().get(0).getId().equals(classId))) {
                            Toast.makeText(this, "Class name already exists in Firestore", Toast.LENGTH_SHORT).show();
                        } else {
                            saveClassToDb(className, dayOfWeek, time, capacity, duration, price, type, difficulty, equipment, description);
                        }
                    });
        } else {
            saveClassToDb(className, dayOfWeek, time, capacity, duration, price, type, difficulty, equipment, description);
        }
    }

    private void saveClassToDb(String className, String dayOfWeek, String time, int capacity, int duration,
                               double price, String type, String difficulty, String equipment, String description) {
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_CLASS_NAME, className);
        values.put(DatabaseHelper.COLUMN_DAY_OF_WEEK, dayOfWeek);
        values.put(DatabaseHelper.COLUMN_TIME, time);
        values.put(DatabaseHelper.COLUMN_CAPACITY, capacity);
        values.put(DatabaseHelper.COLUMN_DURATION, duration);
        values.put(DatabaseHelper.COLUMN_PRICE, price);
        values.put(DatabaseHelper.COLUMN_TYPE, type);
        values.put(DatabaseHelper.COLUMN_DIFFICULTY, difficulty);
        values.put(DatabaseHelper.COLUMN_EQUIPMENT, equipment);
        values.put(DatabaseHelper.COLUMN_DESCRIPTION, description.isEmpty() ? null : description);
        values.put(DatabaseHelper.COLUMN_SYNC_STATUS, firestoreHelper.isNetworkAvailable() ? "SYNCED" : "PENDING");

        SQLiteDatabase db = dbHelper.getWritableDatabase();
        if (classId == null) {
            classId = FirebaseFirestore.getInstance().collection("classes").document().getId();
            values.put(DatabaseHelper.COLUMN_ID, classId);
            db.insert(DatabaseHelper.TABLE_CLASSES, null, values);
            firestoreHelper.syncClass(classId, values, this);
            Toast.makeText(this, "Class added", Toast.LENGTH_SHORT).show();
        } else {
            db.update(DatabaseHelper.TABLE_CLASSES, values, DatabaseHelper.COLUMN_ID + "=?", new String[]{classId});
            firestoreHelper.syncClass(classId, values, this);
            Toast.makeText(this, "Class updated", Toast.LENGTH_SHORT).show();
        }

        Intent intent = new Intent(this, ConfirmationActivity.class);
        intent.putExtra("class_name", className);
        intent.putExtra("day_of_week", dayOfWeek);
        intent.putExtra("time", time);
        intent.putExtra("capacity", capacity);
        intent.putExtra("duration", duration);
        intent.putExtra("price", price);
        intent.putExtra("type", type);
        intent.putExtra("difficulty", difficulty);
        intent.putExtra("equipment", equipment);
        intent.putExtra("description", description);
        intent.putExtra("class_id", classId);
        startActivity(intent);
        finish();
    }
}