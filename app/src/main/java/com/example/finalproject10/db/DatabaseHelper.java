package com.example.finalproject10.db;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import com.example.finalproject10.utils.PasswordUtils;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Date;
import java.util.List;
import java.util.Locale;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "final_project.db";
    private static final int DATABASE_VERSION = 3;

    // Users table
    private static final String TABLE_USERS = "users";
    private static final String COLUMN_USER_ID = "id";
    private static final String COLUMN_USER_USERNAME = "username";
    private static final String COLUMN_USER_PASSWORD = "password";
    private static final String COLUMN_USER_SALT = "salt";
    private static final String COLUMN_USER_FULL_NAME = "full_name";
    private static final String COLUMN_USER_EMAIL = "email";
    private static final String COLUMN_USER_PHONE = "phone";
    private static final String COLUMN_USER_BIO = "bio";

    // Records table
    private static final String TABLE_RECORDS = "records";
    private static final String COLUMN_RECORD_ID = "id";
    private static final String COLUMN_RECORD_USER_ID = "user_id";
    private static final String COLUMN_RECORD_TITLE = "title";
    private static final String COLUMN_RECORD_CATEGORY = "category";
    private static final String COLUMN_RECORD_DETAIL = "detail";
    private static final String COLUMN_RECORD_DEADLINE = "deadline";
    private static final String COLUMN_RECORD_IMAGE_URI = "image_uri";
    private static final String COLUMN_RECORD_PRIORITY = "priority";
    private static final String COLUMN_RECORD_STATUS = "status";
    private static final String COLUMN_RECORD_DATE = "date_created";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onConfigure(SQLiteDatabase db) {
        super.onConfigure(db);
        db.setForeignKeyConstraintsEnabled(true);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String CREATE_USERS_TABLE = "CREATE TABLE " + TABLE_USERS + "("
                + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_USER_USERNAME + " TEXT UNIQUE NOT NULL,"
                + COLUMN_USER_PASSWORD + " TEXT NOT NULL,"
                + COLUMN_USER_SALT + " TEXT NOT NULL,"
                + COLUMN_USER_FULL_NAME + " TEXT,"
                + COLUMN_USER_EMAIL + " TEXT,"
                + COLUMN_USER_PHONE + " TEXT,"
                + COLUMN_USER_BIO + " TEXT" + ")";

        String CREATE_RECORDS_TABLE = "CREATE TABLE " + TABLE_RECORDS + "("
                + COLUMN_RECORD_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
                + COLUMN_RECORD_USER_ID + " INTEGER NOT NULL,"
                + COLUMN_RECORD_TITLE + " TEXT NOT NULL,"
                + COLUMN_RECORD_CATEGORY + " TEXT NOT NULL,"
                + COLUMN_RECORD_DETAIL + " TEXT,"
                + COLUMN_RECORD_DEADLINE + " TEXT,"
                + COLUMN_RECORD_IMAGE_URI + " TEXT,"
                + COLUMN_RECORD_PRIORITY + " TEXT,"
                + COLUMN_RECORD_STATUS + " TEXT,"
                + COLUMN_RECORD_DATE + " TEXT,"
                + "FOREIGN KEY(" + COLUMN_RECORD_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE" + ")";

        db.execSQL(CREATE_USERS_TABLE);
        db.execSQL(CREATE_RECORDS_TABLE);

        // Seed default user with hashed password
        String adminSalt = PasswordUtils.generateSalt();
        String adminHash = PasswordUtils.hashPassword("123456", adminSalt);

        ContentValues userValues = new ContentValues();
        userValues.put(COLUMN_USER_USERNAME, "admin");
        userValues.put(COLUMN_USER_PASSWORD, adminHash);
        userValues.put(COLUMN_USER_SALT, adminSalt);
        userValues.put(COLUMN_USER_FULL_NAME, "Administrator");
        userValues.put(COLUMN_USER_EMAIL, "admin@example.com");
        userValues.put(COLUMN_USER_PHONE, "13800138000");
        userValues.put(COLUMN_USER_BIO, "System Administrator & Lead Developer");
        long adminId = db.insert(TABLE_USERS, null, userValues);

        // Seed initial tasks with deadline, priority & details
        String currentDate = new SimpleDateFormat("yyyy-MM-dd", Locale.getDefault()).format(new Date());
        insertSampleRecord(db, (int) adminId, "Complete Android Final Project", "Academic", "Finish layout design, SQLite storage, PBKDF2 hashing, user isolation & testing.", "2025-12-20 23:59", "", "High", "In Progress", currentDate);
        insertSampleRecord(db, (int) adminId, "Study for OS Midterm Exam", "Academic", "Review Chapters 3-7 on process synchronization and deadlocks.", "2025-12-15 14:00", "", "High", "Pending", currentDate);
        insertSampleRecord(db, (int) adminId, "Morning 5K Jog & Exercise", "Health", "Cardio training at the university sports park.", "2025-12-10 08:00", "", "Medium", "Completed", currentDate);
        insertSampleRecord(db, (int) adminId, "Read System Architecture Book", "Personal", "Focus on microservices and cloud design patterns.", "2025-12-25 20:00", "", "Low", "In Progress", currentDate);
    }

    private void insertSampleRecord(SQLiteDatabase db, int userId, String title, String category, String detail, String deadline, String imageUri, String priority, String status, String date) {
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_USER_ID, userId);
        values.put(COLUMN_RECORD_TITLE, title);
        values.put(COLUMN_RECORD_CATEGORY, category);
        values.put(COLUMN_RECORD_DETAIL, detail);
        values.put(COLUMN_RECORD_DEADLINE, deadline);
        values.put(COLUMN_RECORD_IMAGE_URI, imageUri);
        values.put(COLUMN_RECORD_PRIORITY, priority);
        values.put(COLUMN_RECORD_STATUS, status);
        values.put(COLUMN_RECORD_DATE, date);
        db.insert(TABLE_RECORDS, null, values);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        if (oldVersion < 3) {
            db.beginTransaction();
            try {
                // Non-destructive upgrade: Add salt column if missing
                try (Cursor cursor = db.rawQuery("PRAGMA table_info(" + TABLE_USERS + ")", null)) {
                    boolean hasSalt = false;
                    while (cursor.moveToNext()) {
                        String name = cursor.getString(cursor.getColumnIndexOrThrow("name"));
                        if (COLUMN_USER_SALT.equals(name)) {
                            hasSalt = true;
                            break;
                        }
                    }
                    if (!hasSalt) {
                        db.execSQL("ALTER TABLE " + TABLE_USERS + " ADD COLUMN " + COLUMN_USER_SALT + " TEXT;");
                    }
                }

                // Migrate plaintext passwords to PBKDF2 hash & salt
                try (Cursor cursor = db.rawQuery("SELECT " + COLUMN_USER_ID + ", " + COLUMN_USER_PASSWORD + ", " + COLUMN_USER_SALT + " FROM " + TABLE_USERS, null)) {
                    while (cursor.moveToNext()) {
                        int id = cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
                        String pass = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
                        String salt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_SALT));

                        if (salt == null || salt.isEmpty()) {
                            String newSalt = PasswordUtils.generateSalt();
                            String newHash = PasswordUtils.hashPassword(pass, newSalt);

                            ContentValues cv = new ContentValues();
                            cv.put(COLUMN_USER_PASSWORD, newHash);
                            cv.put(COLUMN_USER_SALT, newSalt);
                            db.update(TABLE_USERS, cv, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(id)});
                        }
                    }
                }
                db.setTransactionSuccessful();
            } finally {
                db.endTransaction();
            }
        }
    }

    // --- USER MANAGEMENT ---

    public boolean registerUser(User user) {
        SQLiteDatabase db = this.getWritableDatabase();

        String salt = user.getSalt();
        if (salt == null || salt.isEmpty()) {
            salt = PasswordUtils.generateSalt();
        }
        String passwordHash = PasswordUtils.hashPassword(user.getPassword(), salt);

        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_USERNAME, user.getUsername());
        values.put(COLUMN_USER_PASSWORD, passwordHash);
        values.put(COLUMN_USER_SALT, salt);
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PHONE, user.getPhone());
        values.put(COLUMN_USER_BIO, user.getBio());

        long result = db.insert(TABLE_USERS, null, values);
        return result != -1;
    }

    public User checkUser(String username, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {
                COLUMN_USER_ID, COLUMN_USER_USERNAME, COLUMN_USER_PASSWORD, COLUMN_USER_SALT,
                COLUMN_USER_FULL_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PHONE, COLUMN_USER_BIO
        };
        String selection = COLUMN_USER_USERNAME + " = ?";
        String[] selectionArgs = {username};

        try (Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
                String storedSalt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_SALT));

                if (PasswordUtils.verifyPassword(password, storedHash, storedSalt)) {
                    return new User(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_USERNAME)),
                            storedHash,
                            storedSalt,
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_BIO))
                    );
                }
            }
        }
        return null;
    }

    public User getUserByUsername(String username) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] columns = {
                COLUMN_USER_ID, COLUMN_USER_USERNAME, COLUMN_USER_PASSWORD, COLUMN_USER_SALT,
                COLUMN_USER_FULL_NAME, COLUMN_USER_EMAIL, COLUMN_USER_PHONE, COLUMN_USER_BIO
        };
        String selection = COLUMN_USER_USERNAME + " = ?";
        String[] selectionArgs = {username};

        try (Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                return new User(
                        cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_USER_ID)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_USERNAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_SALT)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_FULL_NAME)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_EMAIL)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PHONE)),
                        cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_BIO))
                );
            }
        }
        return null;
    }

    public boolean updateUserProfile(User user) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_FULL_NAME, user.getFullName());
        values.put(COLUMN_USER_EMAIL, user.getEmail());
        values.put(COLUMN_USER_PHONE, user.getPhone());
        values.put(COLUMN_USER_BIO, user.getBio());

        int rows = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(user.getId())});
        return rows > 0;
    }

    public boolean updatePassword(int userId, String oldPassword, String newPassword) {
        SQLiteDatabase db = this.getWritableDatabase();
        String selection = COLUMN_USER_ID + " = ?";
        try (Cursor cursor = db.query(TABLE_USERS, new String[]{COLUMN_USER_PASSWORD, COLUMN_USER_SALT}, selection, new String[]{String.valueOf(userId)}, null, null, null)) {
            if (cursor != null && cursor.moveToFirst()) {
                String storedHash = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_PASSWORD));
                String storedSalt = cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_USER_SALT));

                if (PasswordUtils.verifyPassword(oldPassword, storedHash, storedSalt)) {
                    String newSalt = PasswordUtils.generateSalt();
                    String newHash = PasswordUtils.hashPassword(newPassword, newSalt);

                    ContentValues values = new ContentValues();
                    values.put(COLUMN_USER_PASSWORD, newHash);
                    values.put(COLUMN_USER_SALT, newSalt);

                    int rows = db.update(TABLE_USERS, values, COLUMN_USER_ID + " = ?", new String[]{String.valueOf(userId)});
                    return rows > 0;
                }
            }
        }
        return false;
    }

    // --- USER-SPECIFIC RECORD CRUD OPERATIONS ---

    public boolean insertRecord(RecordItem record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_USER_ID, record.getUserId());
        values.put(COLUMN_RECORD_TITLE, record.getTitle());
        values.put(COLUMN_RECORD_CATEGORY, record.getCategory());
        values.put(COLUMN_RECORD_DETAIL, record.getDetail());
        values.put(COLUMN_RECORD_DEADLINE, record.getDeadline());
        values.put(COLUMN_RECORD_IMAGE_URI, record.getImageUri());
        values.put(COLUMN_RECORD_PRIORITY, record.getPriority());
        values.put(COLUMN_RECORD_STATUS, record.getStatus());
        values.put(COLUMN_RECORD_DATE, record.getDateCreated());

        long result = db.insert(TABLE_RECORDS, null, values);
        return result != -1;
    }

    public List<RecordItem> getAllRecordsForUser(int userId) {
        List<RecordItem> recordList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_RECORDS + " WHERE " + COLUMN_RECORD_USER_ID + " = ? ORDER BY " + COLUMN_RECORD_ID + " DESC";

        try (Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId)})) {
            if (cursor.moveToFirst()) {
                do {
                    RecordItem record = new RecordItem(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_ID)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_USER_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_TITLE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_CATEGORY)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_DETAIL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_DEADLINE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_IMAGE_URI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_PRIORITY)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_STATUS)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_DATE))
                    );
                    recordList.add(record);
                } while (cursor.moveToNext());
            }
        }
        return recordList;
    }

    public List<RecordItem> searchRecordsForUser(int userId, String query) {
        List<RecordItem> recordList = new ArrayList<>();
        SQLiteDatabase db = this.getReadableDatabase();
        String selectQuery = "SELECT * FROM " + TABLE_RECORDS + " WHERE "
                + COLUMN_RECORD_USER_ID + " = ? AND ("
                + COLUMN_RECORD_TITLE + " LIKE ? OR "
                + COLUMN_RECORD_CATEGORY + " LIKE ? OR "
                + COLUMN_RECORD_DETAIL + " LIKE ? OR "
                + COLUMN_RECORD_PRIORITY + " LIKE ?) ORDER BY " + COLUMN_RECORD_ID + " DESC";

        String searchPattern = "%" + query + "%";
        try (Cursor cursor = db.rawQuery(selectQuery, new String[]{String.valueOf(userId), searchPattern, searchPattern, searchPattern, searchPattern})) {
            if (cursor.moveToFirst()) {
                do {
                    RecordItem record = new RecordItem(
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_ID)),
                            cursor.getInt(cursor.getColumnIndexOrThrow(COLUMN_RECORD_USER_ID)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_TITLE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_CATEGORY)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_DETAIL)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_DEADLINE)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_IMAGE_URI)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_PRIORITY)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_STATUS)),
                            cursor.getString(cursor.getColumnIndexOrThrow(COLUMN_RECORD_DATE))
                    );
                    recordList.add(record);
                } while (cursor.moveToNext());
            }
        }
        return recordList;
    }

    public boolean updateRecord(RecordItem record) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_RECORD_TITLE, record.getTitle());
        values.put(COLUMN_RECORD_CATEGORY, record.getCategory());
        values.put(COLUMN_RECORD_DETAIL, record.getDetail());
        values.put(COLUMN_RECORD_DEADLINE, record.getDeadline());
        values.put(COLUMN_RECORD_IMAGE_URI, record.getImageUri());
        values.put(COLUMN_RECORD_PRIORITY, record.getPriority());
        values.put(COLUMN_RECORD_STATUS, record.getStatus());

        int rows = db.update(TABLE_RECORDS, values, COLUMN_RECORD_ID + " = ? AND " + COLUMN_RECORD_USER_ID + " = ?",
                new String[]{String.valueOf(record.getId()), String.valueOf(record.getUserId())});
        return rows > 0;
    }

    public boolean deleteRecord(int id, int userId) {
        SQLiteDatabase db = this.getWritableDatabase();
        int rows = db.delete(TABLE_RECORDS, COLUMN_RECORD_ID + " = ? AND " + COLUMN_RECORD_USER_ID + " = ?",
                new String[]{String.valueOf(id), String.valueOf(userId)});
        return rows > 0;
    }
}
