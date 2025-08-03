package com.example.universalyogaadmin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.util.Log;
import com.google.firebase.firestore.FirebaseFirestore;
import java.util.HashMap;
import java.util.Map;
import java.util.concurrent.CountDownLatch;

public class FirestoreHelper {
    private static final String TAG = "FirestoreHelper";
    private final FirebaseFirestore db = FirebaseFirestore.getInstance();

    public boolean isNetworkAvailable() {
        try {
            CountDownLatch latch = new CountDownLatch(1);
            db.collection("classes").limit(1).get()
                    .addOnCompleteListener(task -> latch.countDown());
            latch.await(2, java.util.concurrent.TimeUnit.SECONDS);
            return true;
        } catch (Exception e) {
            Log.e(TAG, "Network check failed", e);
            return false;
        }
    }

    public void syncClass(String classId, ContentValues values, Context context) {
        Map<String, Object> classData = new HashMap<>();
        classData.put("className", values.getAsString(DatabaseHelper.COLUMN_CLASS_NAME));
        classData.put("dayOfWeek", values.getAsString(DatabaseHelper.COLUMN_DAY_OF_WEEK));
        classData.put("time", values.getAsString(DatabaseHelper.COLUMN_TIME));
        classData.put("capacity", values.getAsInteger(DatabaseHelper.COLUMN_CAPACITY));
        classData.put("duration", values.getAsInteger(DatabaseHelper.COLUMN_DURATION));
        classData.put("price", values.getAsDouble(DatabaseHelper.COLUMN_PRICE));
        classData.put("type", values.getAsString(DatabaseHelper.COLUMN_TYPE));
        classData.put("difficulty", values.getAsString(DatabaseHelper.COLUMN_DIFFICULTY));
        classData.put("equipment", values.getAsString(DatabaseHelper.COLUMN_EQUIPMENT));
        classData.put("description", values.getAsString(DatabaseHelper.COLUMN_DESCRIPTION));

        if (isNetworkAvailable()) {
            db.collection("classes").whereEqualTo("className", classData.get("className"))
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        boolean duplicateExists = !querySnapshot.isEmpty() &&
                                !querySnapshot.getDocuments().get(0).getId().equals(classId);
                        if (duplicateExists) {
                            Log.w(TAG, "Duplicate class name found: " + classData.get("className"));
                            updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "PENDING", context);
                        } else {
                            db.collection("classes").document(classId)
                                    .set(classData)
                                    .addOnSuccessListener(aVoid -> {
                                        Log.d(TAG, "Class synced to Firestore: " + classId);
                                        updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "SYNCED", context);
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e(TAG, "Error syncing class: " + classId, e);
                                        updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "PENDING", context);
                                    });
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error checking class uniqueness: " + classId, e);
                        updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "PENDING", context);
                    });
        } else {
            Log.d(TAG, "No network, marking class as PENDING: " + classId);
            updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "PENDING", context);
        }
    }

    public void syncInstance(String instanceId, ContentValues values, Context context) {
        Map<String, Object> instanceData = new HashMap<>();
        instanceData.put("classId", values.getAsString(DatabaseHelper.COLUMN_CLASS_ID));
        instanceData.put("date", values.getAsString(DatabaseHelper.COLUMN_DATE));
        instanceData.put("teacherId", values.getAsString(DatabaseHelper.COLUMN_TEACHER_ID_FK));
        instanceData.put("comments", values.getAsString(DatabaseHelper.COLUMN_COMMENTS));

        if (isNetworkAvailable()) {
            db.collection("instances")
                    .whereEqualTo("classId", instanceData.get("classId"))
                    .whereEqualTo("date", instanceData.get("date"))
                    .whereEqualTo("teacherId", instanceData.get("teacherId"))
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        boolean duplicateExists = !querySnapshot.isEmpty() &&
                                !querySnapshot.getDocuments().get(0).getId().equals(instanceId);
                        if (duplicateExists) {
                            Log.w(TAG, "Duplicate instance found: " + instanceId);
                            updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "PENDING", context);
                        } else {
                            db.collection("instances").document(instanceId)
                                    .set(instanceData)
                                    .addOnSuccessListener(aVoid -> {
                                        Log.d(TAG, "Instance synced to Firestore: " + instanceId);
                                        updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "SYNCED", context);
                                    })
                                    .addOnFailureListener(e -> {
                                        Log.e(TAG, "Error syncing instance: " + instanceId, e);
                                        updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "PENDING", context);
                                    });
                        }
                    })
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error checking instance uniqueness: " + instanceId, e);
                        updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "PENDING", context);
                    });
        } else {
            Log.d(TAG, "No network, marking instance as PENDING: " + instanceId);
            updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "PENDING", context);
        }
    }

    public void syncTeacher(String teacherId, ContentValues values, Context context) {
        Map<String, Object> teacherData = new HashMap<>();
        teacherData.put("firstName", values.getAsString(DatabaseHelper.COLUMN_FIRST_NAME));
        teacherData.put("lastName", values.getAsString(DatabaseHelper.COLUMN_LAST_NAME));
        teacherData.put("email", values.getAsString(DatabaseHelper.COLUMN_EMAIL));
        teacherData.put("phone", values.getAsString(DatabaseHelper.COLUMN_PHONE));

        if (isNetworkAvailable()) {
            db.collection("teachers").whereEqualTo("phone", teacherData.get("phone"))
                    .get()
                    .addOnSuccessListener(querySnapshot -> {
                        boolean duplicateExists = !querySnapshot.isEmpty() &&
                                !querySnapshot.getDocuments().get(0).getId().equals(teacherId);
                        if (!duplicateExists) {
                            db.collection("teachers").document(teacherId)
                                    .set(teacherData)
                                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Teacher synced to Firestore: " + teacherId))
                                    .addOnFailureListener(e -> Log.e(TAG, "Error syncing teacher: " + teacherId, e));
                        } else {
                            Log.w(TAG, "Duplicate teacher phone found: " + teacherData.get("phone"));
                        }
                    })
                    .addOnFailureListener(e -> Log.e(TAG, "Error checking teacher uniqueness: " + teacherId, e));
        } else {
            Log.d(TAG, "No network, skipping teacher sync: " + teacherId);
        }
    }

    public void deleteClass(String classId, Context context) {
        if (isNetworkAvailable()) {
            db.collection("classes").document(classId).delete()
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Class deleted from Firestore: " + classId))
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error deleting class: " + classId, e);
                        updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "PENDING", context);
                    });
        } else {
            Log.d(TAG, "No network, marking class deletion as PENDING: " + classId);
            updateSyncStatus(DatabaseHelper.TABLE_CLASSES, classId, "PENDING", context);
        }
    }

    public void deleteInstance(String instanceId, Context context) {
        if (isNetworkAvailable()) {
            db.collection("instances").document(instanceId).delete()
                    .addOnSuccessListener(aVoid -> Log.d(TAG, "Instance deleted from Firestore: " + instanceId))
                    .addOnFailureListener(e -> {
                        Log.e(TAG, "Error deleting instance: " + instanceId, e);
                        updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "PENDING", context);
                    });
        } else {
            Log.d(TAG, "No network, marking instance deletion as PENDING: " + instanceId);
            updateSyncStatus(DatabaseHelper.TABLE_INSTANCES, instanceId, "PENDING", context);
        }
    }

    public void syncAll(DatabaseHelper dbHelper, Context context, Runnable onComplete) {
        if (!isNetworkAvailable()) {
            Log.d(TAG, "No network available, skipping sync");
            onComplete.run();
            return;
        }

        SQLiteDatabase sqliteDb = dbHelper.getReadableDatabase();

        // Clear Firestore collections to overwrite with local data
        clearFirestore(() -> {
            // Upload teachers
            Cursor teacherCursor = sqliteDb.query(DatabaseHelper.TABLE_TEACHERS, null, null, null, null, null, null);
            while (teacherCursor.moveToNext()) {
                String teacherId = teacherCursor.getString(teacherCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_TEACHER_ID));
                ContentValues values = new ContentValues();
                for (int i = 0; i < teacherCursor.getColumnCount(); i++) {
                    String columnName = teacherCursor.getColumnName(i);
                    values.put(columnName, teacherCursor.getString(i));
                }
                syncTeacher(teacherId, values, context);
            }
            teacherCursor.close();

            // Upload classes
            Cursor classCursor = sqliteDb.query(DatabaseHelper.TABLE_CLASSES, null, null, null, null, null, null);
            while (classCursor.moveToNext()) {
                String classId = classCursor.getString(classCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_ID));
                ContentValues values = new ContentValues();
                for (int i = 0; i < classCursor.getColumnCount(); i++) {
                    String columnName = classCursor.getColumnName(i);
                    values.put(columnName, classCursor.getString(i));
                }
                syncClass(classId, values, context);
            }
            classCursor.close();

            // Upload instances
            Cursor instanceCursor = sqliteDb.query(DatabaseHelper.TABLE_INSTANCES, null, null, null, null, null, null);
            Log.d(TAG, "Instance cursor columns: " + String.join(", ", instanceCursor.getColumnNames()));
            while (instanceCursor.moveToNext()) {
                String instanceId = instanceCursor.getString(instanceCursor.getColumnIndexOrThrow(DatabaseHelper.COLUMN_INSTANCE_ID));
                ContentValues values = new ContentValues();
                for (int i = 0; i < instanceCursor.getColumnCount(); i++) {
                    String columnName = instanceCursor.getColumnName(i);
                    try {
                        if (instanceCursor.isNull(i)) {
                            values.put(columnName, (String) null);
                        } else {
                            values.put(columnName, instanceCursor.getString(i));
                        }
                    } catch (Exception e) {
                        Log.e(TAG, "Error reading column " + columnName + " at index " + i + " for instance " + instanceId, e);
                        values.put(columnName, (String) null);
                    }
                }
                Log.d(TAG, "Instance " + instanceId + " values: " + values.toString());
                syncInstance(instanceId, values, context);
            }
            instanceCursor.close();

            sqliteDb.close();
            Log.d(TAG, "Local data uploaded to Firestore");
            onComplete.run();
        });
    }

    private void updateSyncStatus(String table, String id, String status, Context context) {
        DatabaseHelper dbHelper = new DatabaseHelper(context);
        SQLiteDatabase sqliteDb = dbHelper.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(DatabaseHelper.COLUMN_SYNC_STATUS, status);
        sqliteDb.update(table, values,
                (table.equals(DatabaseHelper.TABLE_CLASSES) ? DatabaseHelper.COLUMN_ID : DatabaseHelper.COLUMN_INSTANCE_ID) + "=?",
                new String[]{id});
        sqliteDb.close();
    }

    public void clearFirestore(Runnable onComplete) {
        if (isNetworkAvailable()) {
            db.collection("classes").get().addOnSuccessListener(querySnapshot -> {
                for (var doc : querySnapshot) {
                    doc.getReference().delete();
                }
                db.collection("instances").get().addOnSuccessListener(querySnapshot2 -> {
                    for (var doc : querySnapshot2) {
                        doc.getReference().delete();
                    }
                    db.collection("teachers").get().addOnSuccessListener(querySnapshot3 -> {
                        for (var doc : querySnapshot3) {
                            doc.getReference().delete();
                        }
                        Log.d(TAG, "Firestore collections cleared");
                        onComplete.run();
                    });
                });
            }).addOnFailureListener(e -> {
                Log.e(TAG, "Error clearing Firestore", e);
                onComplete.run();
            });
        } else {
            Log.w(TAG, "No network, cannot clear Firestore");
            onComplete.run();
        }
    }
}