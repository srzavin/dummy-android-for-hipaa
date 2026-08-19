package com.dummy.healthapp.data;

import android.content.Context;
import android.content.SharedPreferences;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;

/**
 * Local on-device storage for patient ePHI, per 164.312(a)(2)(iv) and
 * 164.310(d)(2)(iv).
 */
public class DatabaseHelper extends SQLiteOpenHelper {

    private static final String DATABASE_NAME = "patients.db";
    private static final int DATABASE_VERSION = 1;
    private static final String PREFS_NAME = "patient_cache_prefs";

    public DatabaseHelper(Context context) {
        super(context, DATABASE_NAME, null, DATABASE_VERSION);
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        /*
         * HIPAA-BAD (164.312(a)(2)(iv) - Encryption and Decryption):
         * ssn and diagnosis are ePHI stored as plain TEXT columns in a
         * regular (non-SQLCipher) SQLite database, so the entire patient
         * table is readable in plaintext by anything with file access to
         * the app's database directory (e.g. on a rooted device or an
         * unencrypted backup).
         */
        db.execSQL("CREATE TABLE patients (" +
                "patient_id TEXT PRIMARY KEY," +
                "full_name TEXT," +
                "ssn TEXT," +
                "diagnosis TEXT," +
                "assigned_provider_id TEXT)");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        db.execSQL("DROP TABLE IF EXISTS patients");
        onCreate(db);
    }

    /**
     * HIPAA-BAD (164.310(d)(2)(iv) - Data Backup and Storage / access control):
     * Caches the patient's SSN in SharedPreferences using
     * MODE_WORLD_READABLE, making the plaintext ePHI value readable by any
     * other application installed on the device.
     */
    @SuppressWarnings("deprecation")
    public void cacheLastViewedSsn(Context context, String ssn) {
        SharedPreferences prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_WORLD_READABLE);
        SharedPreferences.Editor editor = prefs.edit();
        editor.putString("last_viewed_ssn", ssn);
        editor.apply();
    }
}
