package com.example.petrolpump;

import android.content.ContentValues;
import android.content.Context;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.util.Log;

import java.io.File;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.OutputStream;

public class MyDatabaseHelper extends SQLiteOpenHelper {
    private final String dbPath;
    private final Context context;
    private static final String DB_NAME="petrol.db";
    private static final int DB_VERSION=1;

    public static final String TABLE_SIGNUP = "signupData";
    public static final String COLUMN_ID = "id";
    public static final String COLUMN_USER_DATA_JSON = "jason_data";
    public static final String COLUMN_IMAGE_PATH = "image_path";

    public MyDatabaseHelper(Context context) {
        super(context, DB_NAME, null, DB_VERSION);
        this.context = context;

        this.dbPath = context.getDatabasePath(DB_NAME).getPath();
        copyDatabaseFromAssets();
    }

    @Override
    public void onCreate(SQLiteDatabase db) {
        Log.d("MyDatabaseHelper", "onCreate called. Database creation handled by asset copy.");
    }

    @Override
    public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        Log.w("MyDatabaseHelper", "Upgrading database from version " + oldVersion + " to " + newVersion + ". Deleting existing DB and recopying from assets.");
        File dbFile = new File(dbPath);
        if (dbFile.exists()) {

            db.close();
            context.deleteDatabase(DB_NAME);
        }
        copyDatabaseFromAssets();
    }

    public SQLiteDatabase openDatabase() {
        return SQLiteDatabase.openDatabase(dbPath, null, SQLiteDatabase.OPEN_READWRITE);
    }

    private void copyDatabaseFromAssets() {
        File file = new File(dbPath);
        if (!file.exists()) {
            try {
                InputStream is = context.getAssets().open(DB_NAME);
                File outFile = new File(dbPath);
                outFile.getParentFile().mkdirs(); // Ensure parent directories exist
                OutputStream os = new FileOutputStream(outFile);

                byte[] buffer = new byte[1024];
                int length;

                while ((length = is.read(buffer)) > 0) {
                    os.write(buffer, 0, length);
                }

                os.flush();
                os.close();
                is.close();
                Log.d("MyDatabaseHelper", "Database copied from assets to " + dbPath);
            } catch (IOException e) {
                Log.e("MyDatabaseHelper", "Error copying database from assets", e);
            }
        }
    }

    public long insertSignupData(String jasonData, String imagePath){
        SQLiteDatabase db=null;
        long newRowId=-1;
        try {
            db= openDatabase();
            ContentValues values = new ContentValues();
            values.put(COLUMN_USER_DATA_JSON, jasonData);
            values.put(COLUMN_IMAGE_PATH, imagePath);

            newRowId= db.insert(TABLE_SIGNUP, null, values);
            if (newRowId==-1){
                Log.e("MyDatabaseHelper","Failed to insert signup data into "+ TABLE_SIGNUP);
            }else{
                Log.d("MyDatabaseHelper", "Signup Data Saved with id " + newRowId);
            }

        } catch (Exception e) {
            Log.e("MyDatabaseHelper", "Error inserting signup data", e);
        }finally {
            if (db!=null){
                db.close();
            }
        }
        return newRowId;
    }
    public void deleteRecordById(int id) {
        SQLiteDatabase db = this.openDatabase();
        db.delete("signupData", "id = ?", new String[]{String.valueOf(id)});
        db.close();
    }

}
