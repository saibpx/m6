package com.example.project6;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DataBaseConn extends SQLiteOpenHelper {

    public static final String DATABASE_NAME = "Medicinedb";
    public static final String TABLE_NAME = "MDTable";
    public static final String COL_1 = "_id";
    public static final String COL_2 = "MedicineName";
    public static final String COL_3 = "med_date";
    public static final String COL_4 = "med_time";

    public DataBaseConn(Context context) {
        super(context, DATABASE_NAME, null, 1);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        db.execSQL("CREATE TABLE " + TABLE_NAME + " (_id INTEGER PRIMARY KEY AUTOINCREMENT, MedicineName TEXT, med_date TEXT, med_time TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS " + TABLE_NAME);
        onCreate(db);
    }

    public long insertvalues(String medname, String meddate, String medtime) {
        SQLiteDatabase db = this.getWritableDatabase();
        ContentValues contentValues = new ContentValues();
        contentValues.put(COL_2, medname);
        contentValues.put(COL_3, meddate);
        contentValues.put(COL_4, medtime);
        long rowId = db.insert(TABLE_NAME, null, contentValues);
        return rowId;
    }

    public Cursor FetchData(String date, String time) {
        SQLiteDatabase db = this.getReadableDatabase();
        String[] selectionArgs = {date, time};
        Cursor cursor = db.rawQuery("SELECT * FROM " + TABLE_NAME + " WHERE med_date = ? AND med_time = ?", selectionArgs);
        return cursor;
    }
}
