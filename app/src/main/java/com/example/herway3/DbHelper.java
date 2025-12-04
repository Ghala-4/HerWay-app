package com.example.herway3;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DbHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "HerWay.db";
    private static final int DATABASE_VERSION = 5; // زدنا الإصدار بسبب تعديل الجدول

    public static final String TABLE_USER = "User";
    public static final String TABLE_DRIVER = "Driver";
    public static final String TABLE_ADMIN = "Admin";
    public static final String TABLE_SUBSCRIPTION = "Subscription";
    public static final String TABLE_RATE = "Rate";

    public DbHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        // جدول المستخدمين
        db.execSQL("CREATE TABLE " + TABLE_USER + " (" +
                "UserID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Name TEXT NOT NULL, " +
                "Email TEXT UNIQUE NOT NULL, " +
                "Password TEXT NOT NULL, " +
                "Neighborhood TEXT)");

        // جدول السائقين — كامل
        db.execSQL("CREATE TABLE " + TABLE_DRIVER + " (" +
                "DriverID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Name TEXT NOT NULL, " +
                "Email TEXT UNIQUE NOT NULL, " +
                "Phone TEXT NOT NULL, " +
                "Password TEXT NOT NULL, " +
                "CarModel TEXT NOT NULL, " +
                "PlateNumber TEXT NOT NULL, " +
                "Passengers INTEGER NOT NULL, " +
                "Area TEXT NOT NULL)");

        // جدول الأدمن
        db.execSQL("CREATE TABLE " + TABLE_ADMIN + " (" +
                "AdminID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "Name TEXT NOT NULL, " +
                "Email TEXT UNIQUE NOT NULL, " +
                "Password TEXT NOT NULL)");

        // جدول الاشتراكات
        db.execSQL("CREATE TABLE " + TABLE_SUBSCRIPTION + " (" +
                "BookingID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "UserID INTEGER, " +
                "DriverID INTEGER, " +
                "BookingDate TEXT, " +
                "Status TEXT, " +
                "FOREIGN KEY(UserID) REFERENCES " + TABLE_USER + "(UserID), " +
                "FOREIGN KEY(DriverID) REFERENCES " + TABLE_DRIVER + "(DriverID))");

        // جدول التقييم
        db.execSQL("CREATE TABLE " + TABLE_RATE + " (" +
                "RateID INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "DriverID INTEGER, " +
                "StarRating REAL, " +
                "Comment TEXT, " +
                "FOREIGN KEY(DriverID) REFERENCES " + TABLE_DRIVER + "(DriverID))");

        // أدمن افتراضي
        db.execSQL("INSERT INTO " + TABLE_ADMIN + " (Name, Email, Password) VALUES ('Admin', 'admin@herway.com', '1234')");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_RATE);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_SUBSCRIPTION);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_USER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_DRIVER);
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_ADMIN);
        onCreate(db);
    }

    // ************************************************************
    //                     المستخدم (User)
    // ************************************************************

    public boolean insertUser(String name, String email, String password, String neighborhood) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("Name", name);
        cv.put("Email", email);
        cv.put("Password", password);
        cv.put("Neighborhood", neighborhood);

        long result = db.insert(TABLE_USER, null, cv);
        return result != -1;
    }

    public boolean isUserExists(String email) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_USER + " WHERE Email=?",
                new String[]{email});
        boolean exists = cursor.getCount() > 0;
        cursor.close();
        return exists;
    }

    public boolean checkUserLogin(String userOrEmail, String password) {
        SQLiteDatabase db = this.getReadableDatabase();

        Cursor cursor = db.rawQuery(
                "SELECT * FROM " + TABLE_USER +
                        " WHERE (Email=? OR Name=?) AND Password=?",
                new String[]{userOrEmail, userOrEmail, password});

        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }

    // ************************************************************
    //                     السائق (Driver)
    // ************************************************************

    // إدخال سائق كامل
    public boolean insertDriverFull(String name, String email, String phone, String password,
                                    String carModel, String plateNumber, int passengers, String area) {

        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();

        cv.put("Name", name);
        cv.put("Email", email);
        cv.put("Phone", phone);
        cv.put("Password", password);
        cv.put("CarModel", carModel);
        cv.put("PlateNumber", plateNumber);
        cv.put("Passengers", passengers);
        cv.put("Area", area);

        long result = db.insert(TABLE_DRIVER, null, cv);
        return result != -1;
    }

    public Cursor getAllDrivers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_DRIVER, null);
    }

    // ************************************************************
    //                     الأدمن + اشتراكات + تقييم
    // ************************************************************

    public boolean checkAdminLogin(String email, String password) {
        SQLiteDatabase db = this.getReadableDatabase();
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_ADMIN +
                        " WHERE Email=? AND Password=?",
                new String[]{email, password});
        boolean valid = cursor.getCount() > 0;
        cursor.close();
        return valid;
    }

    public boolean insertSubscription(int userID, int driverID, String bookingDate, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("UserID", userID);
        cv.put("DriverID", driverID);
        cv.put("BookingDate", bookingDate);
        cv.put("Status", status);

        long result = db.insert(TABLE_SUBSCRIPTION, null, cv);
        return result != -1;
    }

    public boolean updateBookingStatus(int bookingID, String status) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("Status", status);

        int result = db.update(TABLE_SUBSCRIPTION, cv,
                "BookingID=?",
                new String[]{String.valueOf(bookingID)});

        return result > 0;
    }

    public boolean insertRating(int driverID, float rating, String comment) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put("DriverID", driverID);
        cv.put("StarRating", rating);
        cv.put("Comment", comment);

        long result = db.insert(TABLE_RATE, null, cv);
        return result != -1;
    }

    public Cursor getAllUsers() {
        SQLiteDatabase db = this.getReadableDatabase();
        return db.rawQuery("SELECT * FROM " + TABLE_USER, null);
    }
}

