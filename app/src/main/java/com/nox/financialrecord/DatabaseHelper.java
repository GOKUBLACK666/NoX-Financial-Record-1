
package com.nox.financialrecord;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "nox_financial.db";
    private static final int DATABASE_VERSION = 1;

    private static final String TABLE_NAME = "transaction_records";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {

        String query = "CREATE TABLE " + TABLE_NAME + " (" +
                "id INTEGER PRIMARY KEY AUTOINCREMENT, " +
                "type TEXT NOT NULL, " +
                "amount_paise INTEGER NOT NULL, " +
                "description TEXT NOT NULL, " +
                "timestamp INTEGER NOT NULL" +
                ")";

        db.execSQL(query);
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        // Preserve existing financial records during upgrades.
    }

    public long addTransaction(
            String type,
            long amountPaise,
            String description,
            long timestamp) {

        if (!"ADD".equals(type) && !"SPEND".equals(type)) {
            return -1;
        }

        if (amountPaise <= 0 ||
                description == null ||
                description.trim().isEmpty() ||
                timestamp <= 0) {
            return -1;
        }

        SQLiteDatabase db = getWritableDatabase();
        long result = -1;

        db.beginTransaction();

        try {
            ContentValues values = new ContentValues();

            values.put("type", type);
            values.put("amount_paise", amountPaise);
            values.put("description", description.trim());
            values.put("timestamp", timestamp);

            result = db.insert(TABLE_NAME, null, values);

            if (result != -1) {
                db.setTransactionSuccessful();
            }

        } finally {
            db.endTransaction();
        }

        return result;
    }

    public long getBalancePaise() {

        SQLiteDatabase db = getReadableDatabase();

        String query =
                "SELECT COALESCE(SUM(" +
                "CASE WHEN type = 'ADD' THEN amount_paise " +
                "ELSE -amount_paise END), 0) " +
                "FROM " + TABLE_NAME;

        try (Cursor cursor = db.rawQuery(query, null)) {

            if (cursor.moveToFirst()) {
                return cursor.getLong(0);
            }
        }

        return 0;
    }
  }
                  
