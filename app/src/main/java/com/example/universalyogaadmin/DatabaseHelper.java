package com.example.universalyogaadmin;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import com.google.firebase.firestore.FirebaseFirestore;

public class DatabaseHelper extends SQLiteOpenHelper {
    private static final String DATABASE_NAME = "yoga.db";
    private static final int DATABASE_VERSION = 4;

    // Classes table
    public static final String TABLE_CLASSES = "classes";
    public static final String COLUMN_ID = "_id";
    public static final String COLUMN_CLASS_NAME = "class_name";
    public static final String COLUMN_DAY_OF_WEEK = "day_of_week";
    public static final String COLUMN_TIME = "time";
    public static final String COLUMN_CAPACITY = "capacity";
    public static final String COLUMN_DURATION = "duration";
    public static final String COLUMN_PRICE = "price";
    public static final String COLUMN_TYPE = "type";
    public static final String COLUMN_DIFFICULTY = "difficulty";
    public static final String COLUMN_EQUIPMENT = "equipment";
    public static final String COLUMN_DESCRIPTION = "description";
    public static final String COLUMN_SYNC_STATUS = "sync_status";

    // Instances table
    public static final String TABLE_INSTANCES = "instances";
    public static final String COLUMN_INSTANCE_ID = "_id";
    public static final String COLUMN_CLASS_ID = "class_id";
    public static final String COLUMN_DATE = "date";
    public static final String COLUMN_TEACHER_ID_FK = "teacher_id";
    public static final String COLUMN_COMMENTS = "comments";

    // Teachers table
    public static final String TABLE_TEACHERS = "teachers";
    public static final String COLUMN_TEACHER_ID = "_id";
    public static final String COLUMN_FIRST_NAME = "first_name";
    public static final String COLUMN_LAST_NAME = "last_name";
    public static final String COLUMN_EMAIL = "email";
    public static final String COLUMN_PHONE = "phone";

    private static final String CREATE_TABLE_CLASSES = "CREATE TABLE " + TABLE_CLASSES + " (" +
            COLUMN_ID + " TEXT PRIMARY KEY, " +
            COLUMN_CLASS_NAME + " TEXT NOT NULL UNIQUE, " +
            COLUMN_DAY_OF_WEEK + " TEXT NOT NULL, " +
            COLUMN_TIME + " TEXT NOT NULL, " +
            COLUMN_CAPACITY + " INTEGER NOT NULL, " +
            COLUMN_DURATION + " INTEGER NOT NULL, " +
            COLUMN_PRICE + " REAL NOT NULL, " +
            COLUMN_TYPE + " TEXT NOT NULL, " +
            COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
            COLUMN_EQUIPMENT + " TEXT, " +
            COLUMN_DESCRIPTION + " TEXT, " +
            COLUMN_SYNC_STATUS + " TEXT DEFAULT 'SYNCED');";

    private static final String CREATE_TABLE_INSTANCES = "CREATE TABLE " + TABLE_INSTANCES + " (" +
            COLUMN_INSTANCE_ID + " TEXT PRIMARY KEY, " +
            COLUMN_CLASS_ID + " TEXT NOT NULL, " +
            COLUMN_DATE + " TEXT NOT NULL, " +
            COLUMN_TEACHER_ID_FK + " TEXT NOT NULL, " +
            COLUMN_COMMENTS + " TEXT, " +
            COLUMN_SYNC_STATUS + " TEXT DEFAULT 'SYNCED', " +
            "FOREIGN KEY(" + COLUMN_CLASS_ID + ") REFERENCES " + TABLE_CLASSES + "(" + COLUMN_ID + ") ON DELETE CASCADE, " +
            "FOREIGN KEY(" + COLUMN_TEACHER_ID_FK + ") REFERENCES " + TABLE_TEACHERS + "(" + COLUMN_TEACHER_ID + ") ON DELETE RESTRICT, " +
            "UNIQUE(" + COLUMN_CLASS_ID + ", " + COLUMN_DATE + ", " + COLUMN_TEACHER_ID_FK + "));";

    private static final String CREATE_TABLE_TEACHERS = "CREATE TABLE " + TABLE_TEACHERS + " (" +
            COLUMN_TEACHER_ID + " TEXT PRIMARY KEY, " +
            COLUMN_FIRST_NAME + " TEXT NOT NULL, " +
            COLUMN_LAST_NAME + " TEXT NOT NULL, " +
            COLUMN_EMAIL + " TEXT, " +
            COLUMN_PHONE + " TEXT UNIQUE);";

    private final Context context;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
        this.context = context;
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_TABLE_TEACHERS);
        db.execSQL(CREATE_TABLE_CLASSES);
        db.execSQL(CREATE_TABLE_INSTANCES);

        // Insert dummy teacher data with UUIDs
        FirebaseFirestore firestore = FirebaseFirestore.getInstance();
        FirestoreHelper firestoreHelper = new FirestoreHelper();

        ContentValues teacher1 = new ContentValues();
        String teacher1Id = firestore.collection("teachers").document().getId();
        teacher1.put(COLUMN_TEACHER_ID, teacher1Id);
        teacher1.put(COLUMN_FIRST_NAME, "Jane");
        teacher1.put(COLUMN_LAST_NAME, "Doe");
        teacher1.put(COLUMN_EMAIL, "jane.doe@example.com");
        teacher1.put(COLUMN_PHONE, "1234567890");
        db.insert(TABLE_TEACHERS, null, teacher1);
        firestoreHelper.syncTeacher(teacher1Id, teacher1, context);

        ContentValues teacher2 = new ContentValues();
        String teacher2Id = firestore.collection("teachers").document().getId();
        teacher2.put(COLUMN_TEACHER_ID, teacher2Id);
        teacher2.put(COLUMN_FIRST_NAME, "John");
        teacher2.put(COLUMN_LAST_NAME, "Smith");
        teacher2.put(COLUMN_EMAIL, "john.smith@example.com");
        teacher2.put(COLUMN_PHONE, "0987654321");
        db.insert(TABLE_TEACHERS, null, teacher2);
        firestoreHelper.syncTeacher(teacher2Id, teacher2, context);

        ContentValues teacher3 = new ContentValues();
        String teacher3Id = firestore.collection("teachers").document().getId();
        teacher3.put(COLUMN_TEACHER_ID, teacher3Id);
        teacher3.put(COLUMN_FIRST_NAME, "Alice");
        teacher3.put(COLUMN_LAST_NAME, "Brown");
        teacher3.put(COLUMN_EMAIL, "alice.brown@example.com");
        teacher3.put(COLUMN_PHONE, "1122334455");
        db.insert(TABLE_TEACHERS, null, teacher3);
        firestoreHelper.syncTeacher(teacher3Id, teacher3, context);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            // Create temporary tables
            db.execSQL("CREATE TABLE temp_teachers (" +
                    COLUMN_TEACHER_ID + " TEXT PRIMARY KEY, " +
                    COLUMN_FIRST_NAME + " TEXT NOT NULL, " +
                    COLUMN_LAST_NAME + " TEXT NOT NULL, " +
                    COLUMN_EMAIL + " TEXT, " +
                    COLUMN_PHONE + " TEXT UNIQUE)");
            db.execSQL("CREATE TABLE temp_classes (" +
                    COLUMN_ID + " TEXT PRIMARY KEY, " +
                    COLUMN_CLASS_NAME + " TEXT NOT NULL UNIQUE, " +
                    COLUMN_DAY_OF_WEEK + " TEXT NOT NULL, " +
                    COLUMN_TIME + " TEXT NOT NULL, " +
                    COLUMN_CAPACITY + " INTEGER NOT NULL, " +
                    COLUMN_DURATION + " INTEGER NOT NULL, " +
                    COLUMN_PRICE + " REAL NOT NULL, " +
                    COLUMN_TYPE + " TEXT NOT NULL, " +
                    COLUMN_DIFFICULTY + " TEXT NOT NULL, " +
                    COLUMN_EQUIPMENT + " TEXT, " +
                    COLUMN_DESCRIPTION + " TEXT)");
            db.execSQL("CREATE TABLE temp_instances (" +
                    COLUMN_INSTANCE_ID + " TEXT PRIMARY KEY, " +
                    COLUMN_CLASS_ID + " TEXT NOT NULL, " +
                    COLUMN_DATE + " TEXT NOT NULL, " +
                    COLUMN_TEACHER_ID_FK + " TEXT NOT NULL, " +
                    COLUMN_COMMENTS + " TEXT, " +
                    "FOREIGN KEY(" + COLUMN_CLASS_ID + ") REFERENCES temp_classes(" + COLUMN_ID + ") ON DELETE CASCADE, " +
                    "FOREIGN KEY(" + COLUMN_TEACHER_ID_FK + ") REFERENCES temp_teachers(" + COLUMN_TEACHER_ID + ") ON DELETE RESTRICT)");

            // Migrate data with UUIDs
            FirebaseFirestore firestore = FirebaseFirestore.getInstance();
            Cursor cursor;
            ContentValues values = new ContentValues();

            // Migrate teachers
            cursor = db.query(TABLE_TEACHERS, null, null, null, null, null, null);
            while (cursor.moveToNext()) {
                values.clear();
                String newId = firestore.collection("teachers").document().getId();
                values.put(COLUMN_TEACHER_ID, newId);
                values.put(COLUMN_FIRST_NAME, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_FIRST_NAME)));
                values.put(COLUMN_LAST_NAME, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_LAST_NAME)));
                values.put(COLUMN_EMAIL, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EMAIL)));
                values.put(COLUMN_PHONE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_PHONE)));
                db.insert("temp_teachers", null, values);
            }
            cursor.close();

            // Migrate classes
            cursor = db.query(TABLE_CLASSES, null, null, null, null, null, null);
            while (cursor.moveToNext()) {
                values.clear();
                String newId = firestore.collection("classes").document().getId();
                values.put(COLUMN_ID, newId);
                values.put(COLUMN_CLASS_NAME, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_CLASS_NAME)));
                values.put(COLUMN_DAY_OF_WEEK, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DAY_OF_WEEK)));
                values.put(COLUMN_TIME, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TIME)));
                values.put(COLUMN_CAPACITY, cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_CAPACITY)));
                values.put(COLUMN_DURATION, cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_DURATION)));
                values.put(COLUMN_PRICE, cursor.getDouble(cursor.getColumnIndexOrThrow(COLUMN_PRICE)));
                values.put(COLUMN_TYPE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_TYPE)));
                values.put(COLUMN_DIFFICULTY, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DIFFICULTY)));
                values.put(COLUMN_EQUIPMENT, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_EQUIPMENT)));
                values.put(COLUMN_DESCRIPTION, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DESCRIPTION)));
                db.insert("temp_classes", null, values);
            }
            cursor.close();

            // Migrate instances
            cursor = db.query(TABLE_INSTANCES, null, null, null, null, null, null);
            while (cursor.moveToNext()) {
                values.clear();
                String newId = firestore.collection("instances").document().getId();
                values.put(COLUMN_INSTANCE_ID, newId);
                long oldClassId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_CLASS_ID));
                Cursor classCursor = db.query("temp_classes", new String[]{COLUMN_ID}, null, null, null, null, null, String.valueOf(oldClassId));
                String newClassId = classCursor.moveToFirst() ? classCursor.getString(0) : firestore.collection("classes").document().getId();
                classCursor.close();
                values.put(COLUMN_CLASS_ID, newClassId);

                long oldTeacherId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_TEACHER_ID_FK));
                Cursor teacherCursor = db.query("temp_teachers", new String[]{COLUMN_TEACHER_ID}, null, null, null, null, null, String.valueOf(oldTeacherId));
                String newTeacherId = teacherCursor.moveToFirst() ? teacherCursor.getString(0) : firestore.collection("teachers").document().getId();
                teacherCursor.close();
                values.put(COLUMN_TEACHER_ID_FK, newTeacherId);

                values.put(COLUMN_DATE, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_DATE)));
                values.put(COLUMN_COMMENTS, cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_COMMENTS)));
                db.insert("temp_instances", null, values);
            }
            cursor.close();

            // Drop old tables and rename temp tables
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_INSTANCES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_CLASSES);
            db.execSQL("DROP TABLE IF EXISTS " + TABLE_TEACHERS);
            db.execSQL("ALTER TABLE temp_teachers RENAME TO " + TABLE_TEACHERS);
            db.execSQL("ALTER TABLE temp_classes RENAME TO " + TABLE_CLASSES);
            db.execSQL("ALTER TABLE temp_instances RENAME TO " + TABLE_INSTANCES);
        }
        if (oldVersion < 4) {
            // Add sync_status and UNIQUE constraint
            db.execSQL("ALTER TABLE " + TABLE_CLASSES + " ADD COLUMN " + COLUMN_SYNC_STATUS + " TEXT DEFAULT 'SYNCED'");
            db.execSQL("ALTER TABLE " + TABLE_INSTANCES + " ADD COLUMN " + COLUMN_SYNC_STATUS + " TEXT DEFAULT 'SYNCED'");
            db.execSQL("CREATE UNIQUE INDEX idx_instances_unique ON " + TABLE_INSTANCES + "(" +
                    COLUMN_CLASS_ID + ", " + COLUMN_DATE + ", " + COLUMN_TEACHER_ID_FK + ")");
        }
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        db.setForeignKeyConstraintsEnabled(true);
    }

    public void resetDatabase() {
        SQLiteDatabase db = getWritableDatabase();
        db.close();
        FirestoreHelper firestoreHelper = new FirestoreHelper();
        firestoreHelper.clearFirestore(() -> {});
        getContext().deleteDatabase(DATABASE_NAME);
        db = getWritableDatabase();
        db.close();
    }

    private Context getContext() {
        return context;
    }
}