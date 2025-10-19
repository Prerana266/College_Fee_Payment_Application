package com.example.collegefeepaymentapp;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final int DATABASE_VERSION = 3; // Increment database version to 3
    private static final String DATABASE_NAME = "CollegeFeeApp.db";

    // User table name
    private static final String TABLE_USERS = "users";

    // User Table Columns names
    public static final String COLUMN_USER_ID = "user_id"; // Made public for access
    private static final String COLUMN_USER_EMAIL = "user_email";
    private static final String COLUMN_USER_PASSWORD = "user_password";

    // create user table sql query
    private String CREATE_USER_TABLE = "CREATE TABLE " + TABLE_USERS + "("
            + COLUMN_USER_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_USER_EMAIL + " TEXT,"
            + COLUMN_USER_PASSWORD + " TEXT)";

    // drop user table sql query
    private String DROP_USER_TABLE = "DROP TABLE IF EXISTS " + TABLE_USERS;

    // Payment table name
    private static final String TABLE_PAYMENTS = "payments";

    // Payment Table Columns names
    public static final String COLUMN_PAYMENT_ID = "payment_id";
    public static final String COLUMN_PAYMENT_USER_ID = "payment_user_id"; // New column for user ID
    public static final String COLUMN_STUDENT_NAME = "student_name";
    public static final String COLUMN_PAYMENT_AMOUNT = "payment_amount";
    public static final String COLUMN_PAYMENT_DATE = "payment_date";

    // create payment table sql query (now includes user ID)
    private String CREATE_PAYMENTS_TABLE = "CREATE TABLE " + TABLE_PAYMENTS + "("
            + COLUMN_PAYMENT_ID + " INTEGER PRIMARY KEY AUTOINCREMENT,"
            + COLUMN_PAYMENT_USER_ID + " INTEGER,"
            + COLUMN_STUDENT_NAME + " TEXT,"
            + COLUMN_PAYMENT_AMOUNT + " REAL,"
            + COLUMN_PAYMENT_DATE + " TEXT,"
            + "FOREIGN KEY(" + COLUMN_PAYMENT_USER_ID + ") REFERENCES " + TABLE_USERS + "(" + COLUMN_USER_ID + ") ON DELETE CASCADE)";

    // drop payment table sql query
    private String DROP_PAYMENTS_TABLE = "DROP TABLE IF EXISTS " + TABLE_PAYMENTS;

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL(CREATE_USER_TABLE);
        db.execSQL(CREATE_PAYMENTS_TABLE);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Drop older tables if existed
        db.execSQL(DROP_USER_TABLE);
        db.execSQL(DROP_PAYMENTS_TABLE);
        // Create tables again
        onCreate(db);
    }

    /**
     * This method is to add new user record
     *
     * @param email
     * @param password
     */
    public void addUser(String email, String password) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_USER_EMAIL, email);
        values.put(COLUMN_USER_PASSWORD, password);
        db.insert(TABLE_USERS, null, values);
        db.close();
    }

    /**
     * This method is to retrieve the user ID for a given email.
     *
     * @param email The email of the user.
     * @return The user ID, or -1 if not found.
     */
    public long getUserId(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        long userId = -1;
        String[] columns = {COLUMN_USER_ID};
        String selection = COLUMN_USER_EMAIL + " = ?";
        String[] selectionArgs = {email};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);

        if (cursor != null && cursor.moveToFirst()) {
            userId = cursor.getLong(cursor.getColumnIndexOrThrow(COLUMN_USER_ID));
            cursor.close();
        }
        db.close();
        return userId;
    }

    /**
     * This method is to check user login
     *
     * @param email
     * @param password
     * @return true if credentials match, false otherwise
     */
    public boolean checkUser(String email, String password) {
        String[] columns = {COLUMN_USER_ID};
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_USER_EMAIL + " = ?" + " AND " + COLUMN_USER_PASSWORD + " = ?";
        String[] selectionArgs = {email, password};

        Cursor cursor = db.query(TABLE_USERS, columns, selection, selectionArgs, null, null, null);

        int cursorCount = cursor.getCount();
        cursor.close();
        db.close();

        return cursorCount > 0;
    }

    /**
     * This method is to add a new payment record
     *
     * @param userId The ID of the user making the payment.
     * @param studentName
     * @param amount
     * @param date
     */
    public void addPayment(long userId, String studentName, double amount, String date) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues values = new ContentValues();
        values.put(COLUMN_PAYMENT_USER_ID, userId);
        values.put(COLUMN_STUDENT_NAME, studentName);
        values.put(COLUMN_PAYMENT_AMOUNT, amount);
        values.put(COLUMN_PAYMENT_DATE, date);
        db.insert(TABLE_PAYMENTS, null, values);
        db.close();
    }

    /**
     * This method is to get all payment records for a specific user.
     *
     * @param userId The ID of the user whose payments to retrieve.
     * @return Cursor containing payment records for the specified user.
     */
    public Cursor getPaymentsForUser(long userId) {
        SQLiteDatabase db = this.getReadableDatabase();
        String selection = COLUMN_PAYMENT_USER_ID + " = ?";
        String[] selectionArgs = {String.valueOf(userId)};
        return db.query(TABLE_PAYMENTS,
                null, // all columns
                selection,
                selectionArgs,
                null, // no GROUP BY
                null, // no HAVING
                COLUMN_PAYMENT_DATE + " DESC"); // order by date descending
    }

    /**
     * This method is to delete a specific payment record
     *
     * @param paymentId The ID of the payment to delete
     */
    public void deletePayment(long paymentId) {
        SQLiteDatabase db = this.getWritableDatabase();
        db.delete(TABLE_PAYMENTS, COLUMN_PAYMENT_ID + " = ?",
                new String[]{String.valueOf(paymentId)});
        db.close();
    }
}
