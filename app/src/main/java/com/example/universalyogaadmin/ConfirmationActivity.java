package com.example.universalyogaadmin;

import android.content.Intent;
import android.os.Bundle;
import android.widget.Button;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;

public class ConfirmationActivity extends AppCompatActivity {
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_confirmation);

        // Initialize views
        TextView classNameTextView = findViewById(R.id.classNameTextView);
        TextView dayOfWeekTextView = findViewById(R.id.dayOfWeekTextView);
        TextView timeTextView = findViewById(R.id.timeTextView);
        TextView capacityTextView = findViewById(R.id.capacityTextView);
        TextView durationTextView = findViewById(R.id.durationTextView);
        TextView priceTextView = findViewById(R.id.priceTextView);
        TextView typeTextView = findViewById(R.id.typeTextView);
        TextView difficultyTextView = findViewById(R.id.difficultyTextView);
        TextView equipmentTextView = findViewById(R.id.equipmentTextView);
        TextView descriptionTextView = findViewById(R.id.descriptionTextView);
        Button editButton = findViewById(R.id.editButton);
        Button confirmButton = findViewById(R.id.confirmButton);

        // Get data from intent
        Intent intent = getIntent();
        String className = intent.getStringExtra("class_name");
        String dayOfWeek = intent.getStringExtra("day_of_week");
        String time = intent.getStringExtra("time");
        int capacity = intent.getIntExtra("capacity", 0);
        int duration = intent.getIntExtra("duration", 60); // Changed to int
        double price = intent.getDoubleExtra("price", 0.0);
        String type = intent.getStringExtra("type");
        String difficulty = intent.getStringExtra("difficulty");
        String equipment = intent.getStringExtra("equipment");
        String description = intent.getStringExtra("description");
        String classId = intent.getStringExtra("class_id");

        // Display data
        classNameTextView.setText("Class Name: " + className);
        dayOfWeekTextView.setText("Day: " + dayOfWeek);
        timeTextView.setText("Time: " + time);
        capacityTextView.setText("Capacity: " + capacity);
        durationTextView.setText("Duration: " + duration + " min");
        priceTextView.setText("Price: £" + price);
        typeTextView.setText("Type: " + type);
        difficultyTextView.setText("Difficulty: " + difficulty);
        equipmentTextView.setText("Equipment: " + (equipment != null ? equipment : "None"));
        descriptionTextView.setText("Description: " + (description != null ? description : "None"));

        // Edit button
        editButton.setOnClickListener(v -> {
            Intent editIntent = new Intent(this, AddEditClassActivity.class);
            editIntent.putExtra("class_id", classId);
            startActivity(editIntent);
            finish();
        });

        // Confirm button
        confirmButton.setOnClickListener(v -> {
            Intent mainIntent = new Intent(this, MainActivity.class);
            startActivity(mainIntent);
            finish();
        });
    }
}