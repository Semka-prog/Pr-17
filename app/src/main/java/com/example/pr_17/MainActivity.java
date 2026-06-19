package com.example.pr_17;

import android.content.ContentValues;
import android.content.Context;
import android.database.Cursor;
import android.database.sqlite.SQLiteDatabase;
import android.database.sqlite.SQLiteOpenHelper;
import android.os.Bundle;
import android.util.Log;
import android.view.View;
import android.widget.Button;
import android.widget.EditText;
import android.widget.TextView;

import androidx.appcompat.app.AppCompatActivity;

public class MainActivity extends AppCompatActivity implements View.OnClickListener {

    final String LOG_TAG = "myLogs";

    EditText etName, etSurname, etAge, etScore;
    Button btnAdd, btnRead, btnClear;
    TextView tvResult;

    DBHelper dbHelper;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        etName = findViewById(R.id.etName);
        etSurname = findViewById(R.id.etSurname);
        etAge = findViewById(R.id.etAge);
        etScore = findViewById(R.id.etScore);
        tvResult = findViewById(R.id.tvResult);

        btnAdd = findViewById(R.id.btnAdd);
        btnRead = findViewById(R.id.btnRead);
        btnClear = findViewById(R.id.btnClear);

        btnAdd.setOnClickListener(this);
        btnRead.setOnClickListener(this);
        btnClear.setOnClickListener(this);

        dbHelper = new DBHelper(this);
    }

    @Override
    public void onClick(View v) {
        ContentValues cv = new ContentValues();

        String name = etName.getText().toString();
        String surname = etSurname.getText().toString();
        String ageStr = etAge.getText().toString();
        String scoreStr = etScore.getText().toString();

        SQLiteDatabase db = dbHelper.getWritableDatabase();

        int id = v.getId();
        if (id == R.id.btnAdd) {
            Log.d(LOG_TAG, "--- Добавление записи ---");
            cv.put("name", name);
            cv.put("surname", surname);
            cv.put("age", ageStr.isEmpty() ? 0 : Integer.parseInt(ageStr));
            cv.put("score", scoreStr.isEmpty() ? 0 : Integer.parseInt(scoreStr));
            long rowID = db.insert("mytable", null, cv);
            Log.d(LOG_TAG, "row inserted, ID = " + rowID);
            tvResult.setText("Запись добавлена, ID = " + rowID);

        } else if (id == R.id.btnRead) {
            Log.d(LOG_TAG, "--- Строки в mytable ---");
            Cursor c = db.query("mytable", null, null, null, null, null, null);
            StringBuilder sb = new StringBuilder();
            if (c.moveToFirst()) {
                int idColIndex = c.getColumnIndex("id");
                int nameColIndex = c.getColumnIndex("name");
                int surnameColIndex = c.getColumnIndex("surname");
                int ageColIndex = c.getColumnIndex("age");
                int scoreColIndex = c.getColumnIndex("score");
                do {
                    String row = "ID=" + c.getInt(idColIndex)
                            + ", name=" + c.getString(nameColIndex)
                            + ", surname=" + c.getString(surnameColIndex)
                            + ", age=" + c.getInt(ageColIndex)
                            + ", score=" + c.getInt(scoreColIndex);
                    Log.d(LOG_TAG, row);
                    sb.append(row).append("\n");
                } while (c.moveToNext());
            } else {
                Log.d(LOG_TAG, "0 rows");
                sb.append("Нет записей");
            }
            c.close();
            tvResult.setText(sb.toString());

        } else if (id == R.id.btnClear) {
            Log.d(LOG_TAG, "--- Очистка mytable ---");
            int clearCount = db.delete("mytable", null, null);
            Log.d(LOG_TAG, "deleted rows count = " + clearCount);
            tvResult.setText("Удалено записей: " + clearCount);
        }

        dbHelper.close();
    }

    class DBHelper extends SQLiteOpenHelper {

        public DBHelper(Context context) {
            super(context, "myDB", null, 1);
        }

        @Override
        public void onCreate(SQLiteDatabase db) {
            Log.d(LOG_TAG, "--- onCreate database ---");
            db.execSQL("create table mytable ("
                    + "id integer primary key autoincrement,"
                    + "name text,"
                    + "surname text,"
                    + "age integer,"
                    + "score integer"
                    + ");");
        }

        @Override
        public void onUpgrade(SQLiteDatabase db, int oldVersion, int newVersion) {
        }
    }
}
