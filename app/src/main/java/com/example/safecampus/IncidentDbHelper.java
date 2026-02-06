package com.example.safecampus;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

import java.util.ArrayList;

public class IncidentDbHelper extends SQLiteOpenHelper {

    private static final String DB_NAME = "safecampus.db";
    private static final int DB_VERSION = 1;

    public static final String TBL = "incidents";
    public static final String COL_ID = "id";
    public static final String COL_TYPE = "type";
    public static final String COL_DESC = "description";
    public static final String COL_LAT = "lat";
    public static final String COL_LNG = "lng";
    public static final String COL_TIME = "time";
    public static final String COL_USER = "user";
    public static final String COL_PHOTO = "photoUri";

    public IncidentDbHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        String sql = "CREATE TABLE " + TBL + " (" +
                COL_ID + " INTEGER PRIMARY KEY AUTOINCREMENT, " +
                COL_TYPE + " TEXT NOT NULL, " +
                COL_DESC + " TEXT NOT NULL, " +
                COL_LAT + " REAL, " +
                COL_LNG + " REAL, " +
                COL_TIME + " TEXT NOT NULL, " +
                COL_USER + " TEXT NOT NULL, " +
                COL_PHOTO + " TEXT" +
                ")";
        db.execSQL(sql);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) { }

    public long insertIncident(String type, String desc, double lat, double lng,
                               String time, String user, String photoUri) {
        SQLiteDatabase db = getWritableDatabase();
        ContentValues cv = new ContentValues();
        cv.put(COL_TYPE, type);
        cv.put(COL_DESC, desc);
        cv.put(COL_LAT, lat);
        cv.put(COL_LNG, lng);
        cv.put(COL_TIME, time);
        cv.put(COL_USER, user);
        cv.put(COL_PHOTO, photoUri);
        return db.insert(TBL, null, cv);
    }

    public ArrayList<Incident> getAllIncidentsNewestFirst() {
        ArrayList<Incident> list = new ArrayList<>();
        SQLiteDatabase db = getReadableDatabase();

        Cursor c = db.query(TBL, null, null, null, null, null, COL_ID + " DESC");

        while (c.moveToNext()) {
            long id = c.getLong(c.getColumnIndexOrThrow(COL_ID));
            String type = c.getString(c.getColumnIndexOrThrow(COL_TYPE));
            String desc = c.getString(c.getColumnIndexOrThrow(COL_DESC));
            double lat = c.getDouble(c.getColumnIndexOrThrow(COL_LAT));
            double lng = c.getDouble(c.getColumnIndexOrThrow(COL_LNG));
            String time = c.getString(c.getColumnIndexOrThrow(COL_TIME));
            String user = c.getString(c.getColumnIndexOrThrow(COL_USER));
            String photo = c.getString(c.getColumnIndexOrThrow(COL_PHOTO));

            list.add(new Incident(id, type, desc, time, user, lat, lng, photo));
        }

        c.close();
        return list;
    }
}
