package com.example.universalyogaadmin;

import android.app.DatePickerDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.text.Editable;
import android.text.TextWatcher;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.EditText;
import android.widget.Spinner;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;

public class SearchActivity extends AppCompatActivity {
    private EditText teacherSearchEditText, dateFilterEditText;
    private Spinner dayFilterSpinner;
    private Button searchButton;
    private RecyclerView searchResultsRecyclerView;
    private DatabaseHelper dbHelper;
    private ClassAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_search);

        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle(R.string.search);
        }

        teacherSearchEditText = findViewById(R.id.teacherSearchEditText);
        dateFilterEditText = findViewById(R.id.dateFilterEditText);
        dayFilterSpinner = findViewById(R.id.dayFilterSpinner);
        searchButton = findViewById(R.id.searchButton);
        searchResultsRecyclerView = findViewById(R.id.searchResultsRecyclerView);
        dbHelper = new DatabaseHelper(this);

        ArrayAdapter<CharSequence> dayAdapter = ArrayAdapter.createFromResource(
                this, R.array.days_of_week, android.R.layout.simple_spinner_item);
        dayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        dayFilterSpinner.setAdapter(dayAdapter);
        dayFilterSpinner.setSelection(0);

        dateFilterEditText.setOnClickListener(v -> {
            Calendar today = Calendar.getInstance();
            DatePickerDialog datePicker = new DatePickerDialog(this,
                    (view, year, month, dayOfMonth) -> {
                        String date = String.format("%04d-%02d-%02d", year, month + 1, dayOfMonth);
                        dateFilterEditText.setText(date);
                    }, today.get(Calendar.YEAR), today.get(Calendar.MONTH), today.get(Calendar.DAY_OF_MONTH));
            datePicker.show();
        });

        searchResultsRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClassAdapter(new ArrayList<>(), this,
                yogaClass -> adapter.toggleInstanceVisibility(yogaClass.getId()),
                yogaClass -> {
                    Intent intent = new Intent(this, ClassDetailActivity.class);
                    intent.putExtra("class_id", yogaClass.getId());
                    intent.putExtra("from_search", true);
                    startActivity(intent);
                },
                instance -> {
                    Intent intent = new Intent(this, InstanceDetailActivity.class);
                    intent.putExtra("instance_id", instance.getId());
                    intent.putExtra("from_search", true);
                    startActivity(intent);
                });
        searchResultsRecyclerView.setAdapter(adapter);

        searchButton.setOnClickListener(v -> performSearch());

        teacherSearchEditText.addTextChangedListener(new TextWatcher() {
            @Override
            public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override
            public void onTextChanged(CharSequence s, int start, int before, int count) {}
            @Override
            public void afterTextChanged(Editable s) {
                performSearch();
            }
        });
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem bulkDeleteItem = menu.findItem(R.id.action_bulk_delete);
        bulkDeleteItem.setVisible(!adapter.selectedClasses.isEmpty());
        menu.findItem(R.id.action_search).setVisible(false);
        menu.findItem(R.id.action_reset_database).setVisible(false);
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == android.R.id.home) {
            Intent intent = new Intent(this, MainActivity.class);
            startActivity(intent);
            finish();
            return true;
        } else if (itemId == R.id.action_bulk_delete) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Selected Classes")
                    .setMessage("Are you sure you want to delete " + adapter.selectedClasses.size() + " classes?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        for (String id : adapter.selectedClasses) {
                            db.delete(DatabaseHelper.TABLE_CLASSES, DatabaseHelper.COLUMN_ID + "=?", new String[]{id});
                        }
                        adapter.selectedClasses.clear();
                        adapter.updateClasses(performSearchQuery());
                        invalidateOptionsMenu();
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    private List<YogaClass> performSearchQuery() {
        String teacherQuery = teacherSearchEditText.getText().toString().trim();
        String dateFilter = dateFilterEditText.getText().toString().trim();
        String dayFilter = dayFilterSpinner.getSelectedItem().toString();

        List<YogaClass> results = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();

        String selection = "";
        List<String> selectionArgs = new ArrayList<>();
        if (!teacherQuery.isEmpty()) {
            selection += DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_FIRST_NAME + " || ' ' || " +
                    DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_LAST_NAME + " LIKE ?";
            selectionArgs.add("%" + teacherQuery + "%");
        }
        if (!dateFilter.isEmpty()) {
            if (!selection.isEmpty()) selection += " AND ";
            selection += DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_DATE + "=?";
            selectionArgs.add(dateFilter);
        }
        if (!dayFilter.equals("Any")) {
            if (!selection.isEmpty()) selection += " AND ";
            selection += DatabaseHelper.TABLE_CLASSES + "." + DatabaseHelper.COLUMN_DAY_OF_WEEK + "=?";
            selectionArgs.add(dayFilter);
        }

        String query = "SELECT DISTINCT " + DatabaseHelper.TABLE_CLASSES + ".* FROM " +
                DatabaseHelper.TABLE_CLASSES + " LEFT JOIN " + DatabaseHelper.TABLE_INSTANCES +
                " ON " + DatabaseHelper.TABLE_CLASSES + "." + DatabaseHelper.COLUMN_ID +
                "=" + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_CLASS_ID +
                " LEFT JOIN " + DatabaseHelper.TABLE_TEACHERS +
                " ON " + DatabaseHelper.TABLE_INSTANCES + "." + DatabaseHelper.COLUMN_TEACHER_ID_FK +
                "=" + DatabaseHelper.TABLE_TEACHERS + "." + DatabaseHelper.COLUMN_TEACHER_ID;
        if (!selection.isEmpty()) {
            query += " WHERE " + selection;
        }
        Cursor cursor = db.rawQuery(query, selectionArgs.toArray(new String[0]));
        while (cursor.moveToNext()) {
            results.add(new YogaClass(
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CLASS_NAME)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DAY_OF_WEEK)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TIME)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_CAPACITY)),
                    cursor.getInt(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DURATION)),
                    cursor.getDouble(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_PRICE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TYPE)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DIFFICULTY)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_EQUIPMENT)),
                    cursor.getString(cursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_DESCRIPTION))
            ));
        }
        cursor.close();
        return results;
    }

    private void performSearch() {
        adapter.updateClasses(performSearchQuery());
    }
}