package com.example.universalyogaadmin;

import android.app.ProgressDialog;
import android.content.Intent;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.os.Bundle;
import android.util.Log;
import android.view.Menu;
import android.view.MenuItem;
import android.widget.Toast;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.recyclerview.widget.ItemTouchHelper;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import com.google.android.gms.common.GooglePlayServicesNotAvailableException;
import com.google.android.gms.common.GooglePlayServicesRepairableException;
import com.google.android.gms.security.ProviderInstaller;
import com.google.firebase.FirebaseApp;
import com.google.android.material.floatingactionbutton.FloatingActionButton;
import java.util.ArrayList;
import java.util.List;

public class MainActivity extends AppCompatActivity {
    private RecyclerView classListRecyclerView;
    private FloatingActionButton fabAddClass, fabSync;
    private DatabaseHelper dbHelper;
    private FirestoreHelper firestoreHelper;
    private ClassAdapter adapter;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        // Initialize Firebase
        try {
            FirebaseApp.initializeApp(this);
        } catch (Exception e) {
            Log.e("MainActivity", "Firebase initialization failed", e);
            Toast.makeText(this, "Failed to initialize Firebase", Toast.LENGTH_LONG).show();
        }

        // Install Google Play Services security provider
        try {
            ProviderInstaller.installIfNeeded(this);
        } catch (GooglePlayServicesRepairableException | GooglePlayServicesNotAvailableException e) {
            Log.e("MainActivity", "Google Play Services error", e);
            Toast.makeText(this, "Google Play Services unavailable", Toast.LENGTH_LONG).show();
        }

        dbHelper = new DatabaseHelper(this);
        firestoreHelper = new FirestoreHelper();
        classListRecyclerView = findViewById(R.id.classListRecyclerView);
        fabAddClass = findViewById(R.id.fabAddClass);
        fabSync = findViewById(R.id.fabSync);

        classListRecyclerView.setLayoutManager(new LinearLayoutManager(this));
        adapter = new ClassAdapter(getClasses(), this, this::onClassClick, this::onClassLongClick, this::onInstanceClick);
        classListRecyclerView.setAdapter(adapter);

        fabAddClass.setOnClickListener(v -> {
            Intent intent = new Intent(MainActivity.this, AddEditClassActivity.class);
            startActivity(intent);
        });

        fabSync.setOnClickListener(v -> {
            if (firestoreHelper.isNetworkAvailable()) {
                ProgressDialog progressDialog = ProgressDialog.show(this, "Uploading", "Uploading all data to Firestore...", true);
                new Thread(() -> {
                    firestoreHelper.syncAll(dbHelper, this, () -> runOnUiThread(() -> {
                        progressDialog.dismiss();
                        adapter.updateClasses(getClasses());
                        Toast.makeText(MainActivity.this, "Data uploaded to Firestore", Toast.LENGTH_SHORT).show();
                    }));
                }).start();
            } else {
                Toast.makeText(this, "No connection, cannot upload", Toast.LENGTH_SHORT).show();
            }
        });

        ItemTouchHelper itemTouchHelper = new ItemTouchHelper(new ItemTouchHelper.SimpleCallback(0, ItemTouchHelper.LEFT | ItemTouchHelper.RIGHT) {
            @Override
            public boolean onMove(RecyclerView recyclerView, RecyclerView.ViewHolder viewHolder, RecyclerView.ViewHolder target) {
                return false;
            }

            @Override
            public void onSwiped(RecyclerView.ViewHolder viewHolder, int direction) {
                int position = viewHolder.getAdapterPosition();
                YogaClass yogaClass = adapter.getYogaClass(position);

                if (direction == ItemTouchHelper.LEFT) {
                    new AlertDialog.Builder(MainActivity.this)
                            .setTitle("Delete Class")
                            .setMessage("Are you sure you want to delete " + yogaClass.getClassName() + "?")
                            .setPositiveButton("Yes", (dialog, which) -> {
                                SQLiteDatabase db = dbHelper.getWritableDatabase();
                                db.delete(DatabaseHelper.TABLE_CLASSES, DatabaseHelper.COLUMN_ID + "=?", new String[]{yogaClass.getId()});
                                db.close();
                                firestoreHelper.deleteClass(yogaClass.getId(), MainActivity.this);
                                adapter.updateClasses(getClasses());
                            })
                            .setNegativeButton("No", (dialog, which) -> adapter.notifyItemChanged(position))
                            .show();
                } else if (direction == ItemTouchHelper.RIGHT) {
                    if (adapter.selectedClasses.contains(yogaClass.getId())) {
                        adapter.selectedClasses.remove(yogaClass.getId());
                    } else {
                        adapter.selectedClasses.add(yogaClass.getId());
                    }
                    adapter.notifyDataSetChanged();
                    invalidateOptionsMenu();
                }
            }
        });
        itemTouchHelper.attachToRecyclerView(classListRecyclerView);

        // Load local data on start
        adapter.updateClasses(getClasses());
    }

    private List<YogaClass> getClasses() {
        List<YogaClass> classes = new ArrayList<>();
        SQLiteDatabase db = dbHelper.getReadableDatabase();
        Cursor cursor = db.query(DatabaseHelper.TABLE_CLASSES, null, null, null, null, null, DatabaseHelper.COLUMN_CLASS_NAME);
        while (cursor.moveToNext()) {
            classes.add(new YogaClass(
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
        db.close();
        return classes;
    }

    private void onClassClick(YogaClass yogaClass) {
        adapter.toggleInstanceVisibility(yogaClass.getId());
    }

    private void onClassLongClick(YogaClass yogaClass) {
        Intent intent = new Intent(this, ClassDetailActivity.class);
        intent.putExtra("class_id", yogaClass.getId());
        startActivity(intent);
    }

    private void onInstanceClick(Instance instance) {
        Intent intent = new Intent(this, InstanceDetailActivity.class);
        intent.putExtra("instance_id", instance.getId());
        startActivity(intent);
    }

    @Override
    public boolean onCreateOptionsMenu(Menu menu) {
        getMenuInflater().inflate(R.menu.main_menu, menu);
        MenuItem bulkDeleteItem = menu.findItem(R.id.action_bulk_delete);
        bulkDeleteItem.setVisible(!adapter.selectedClasses.isEmpty());
        return true;
    }

    @Override
    public boolean onOptionsItemSelected(MenuItem item) {
        int itemId = item.getItemId();
        if (itemId == R.id.action_search) {
            Intent intent = new Intent(this, SearchActivity.class);
            startActivity(intent);
            return true;
        } else if (itemId == R.id.action_reset_database) {
            new AlertDialog.Builder(this)
                    .setTitle("Reset Database")
                    .setMessage("Are you sure you want to reset the database? All data will be lost.")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        firestoreHelper.clearFirestore(() -> {});
                        dbHelper.resetDatabase();
                        adapter.updateClasses(getClasses());
                        Toast.makeText(this, "Database reset", Toast.LENGTH_SHORT).show();
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        } else if (itemId == R.id.action_bulk_delete) {
            new AlertDialog.Builder(this)
                    .setTitle("Delete Selected Classes")
                    .setMessage("Are you sure you want to delete " + adapter.selectedClasses.size() + " classes?")
                    .setPositiveButton("Yes", (dialog, which) -> {
                        SQLiteDatabase db = dbHelper.getWritableDatabase();
                        for (String id : adapter.selectedClasses) {
                            db.delete(DatabaseHelper.TABLE_CLASSES, DatabaseHelper.COLUMN_ID + "=?", new String[]{id});
                            firestoreHelper.deleteClass(id, this);
                        }
                        db.close();
                        adapter.selectedClasses.clear();
                        adapter.updateClasses(getClasses());
                        invalidateOptionsMenu();
                    })
                    .setNegativeButton("No", null)
                    .show();
            return true;
        }
        return super.onOptionsItemSelected(item);
    }

    @Override
    protected void onResume() {
        super.onResume();
        adapter.updateClasses(getClasses());
    }
}