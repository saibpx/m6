package com.example.project6;

import android.Manifest;
import android.app.AlarmManager;
import android.app.PendingIntent;
import android.content.Context;
import android.content.Intent;
import android.content.pm.PackageManager;
import android.database.Cursor;
import android.os.Build;
import android.os.Bundle;
import android.provider.Settings;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CompoundButton;
import android.widget.EditText;
import android.widget.Spinner;
import android.widget.Switch;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.app.ActivityCompat;

import java.text.ParseException;
import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;

public class MainActivity extends AppCompatActivity {

    private static final int NOTIFICATION_PERMISSION_REQUEST_CODE = 100;
    EditText medicinename, date;
    Spinner spinner;
    Switch switch1;
    Button insert, fetch;
    TextView medtext;
    DataBaseConn db;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        medicinename = findViewById(R.id.medicinename);
        date = findViewById(R.id.date);
        spinner = findViewById(R.id.spinner);
        switch1 = findViewById(R.id.switch1);
        insert = findViewById(R.id.insert);
        fetch = findViewById(R.id.fetch);
        medtext = findViewById(R.id.medtext);
        db = new DataBaseConn(this);

        ArrayAdapter<CharSequence> adapter = ArrayAdapter.createFromResource(this,
                R.array.times_of_day, android.R.layout.simple_spinner_item);
        adapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter(adapter);

        requestNotificationPermission();

        switch1.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() {
            @Override
            public void onCheckedChanged(CompoundButton buttonView, boolean isChecked) {
                if (isChecked) {
                    medicinename.setVisibility(View.GONE);
                    medtext.setVisibility(View.GONE);
                    insert.setVisibility(View.GONE);
                    fetch.setVisibility(View.VISIBLE);
                } else {
                    medicinename.setVisibility(View.VISIBLE);
                    medtext.setVisibility(View.VISIBLE);
                    insert.setVisibility(View.VISIBLE);
                    fetch.setVisibility(View.GONE);
                }
            }
        });

        insert.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String medName = medicinename.getText().toString();
                String medDate = date.getText().toString();
                String medTime = spinner.getSelectedItem().toString();

                if (medName.isEmpty() || !isValidDate(medDate)) {
                    Toast.makeText(MainActivity.this, "Please enter valid medicine name and date (DD/MM/YYYY)", Toast.LENGTH_SHORT).show();
                    return;
                }

                long rowId = db.insertvalues(medName, medDate, medTime);
                if (rowId != -1) {
                    scheduleAlarm(rowId, medName, medDate, medTime);
                } else {
                    Toast.makeText(MainActivity.this, "Failed to insert data", Toast.LENGTH_SHORT).show();
                }
            }
        });

        fetch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                String medDate = date.getText().toString();
                String medTime = spinner.getSelectedItem().toString();
                Cursor cursor = db.FetchData(medDate, medTime);

                if (cursor.getCount() == 0) {
                    Toast.makeText(MainActivity.this, "No Entries in Database", Toast.LENGTH_SHORT).show();
                    return;
                }

                StringBuilder stringBuilder = new StringBuilder();
                while (cursor.moveToNext()) {
                    stringBuilder.append("Medicine: ").append(cursor.getString(1)).append("\n");
                }
                Toast.makeText(MainActivity.this, stringBuilder.toString(), Toast.LENGTH_LONG).show();
            }
        });
    }

    private void requestNotificationPermission() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, NOTIFICATION_PERMISSION_REQUEST_CODE);
            }
        }
    }

    private boolean isValidDate(String date) {
        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy");
        sdf.setLenient(false);
        try {
            sdf.parse(date);
        } catch (ParseException e) {
            return false;
        }
        return true;
    }

    private void scheduleAlarm(long rowId, String medName, String medDate, String medTime) {
        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.putExtra("medicine_name", medName);
        intent.putExtra("notification_id", (int) rowId);
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, (int) rowId, intent, PendingIntent.FLAG_ONE_SHOT | PendingIntent.FLAG_IMMUTABLE);

        SimpleDateFormat sdf = new SimpleDateFormat("dd/MM/yyyy HH:mm");
        try {
            Date date = sdf.parse(medDate + " " + getTime(medTime));
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(date);

            if (calendar.getTimeInMillis() < System.currentTimeMillis()) {
                Toast.makeText(this, "Failed to schedule alarm (past time)", Toast.LENGTH_SHORT).show();
                return;
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
                if (!alarmManager.canScheduleExactAlarms()) {
                    Toast.makeText(this, "Please grant permission to schedule exact alarms", Toast.LENGTH_LONG).show();
                    Intent permissionIntent = new Intent(Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                    startActivity(permissionIntent);
                    return;
                }
            }

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
                alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            } else {
                alarmManager.setExact(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
            }

            Toast.makeText(this, "Data inserted and alarm scheduled", Toast.LENGTH_SHORT).show();

        } catch (ParseException e) {
            e.printStackTrace();
        }
    }

    private String getTime(String timeOfDay) {
        switch (timeOfDay) {
            case "MORNING":
                return "08:00";
            case "AFTERNOON":
                return "13:00";
            case "EVENING":
                return "18:00";
            case "NIGHT":
                return "22:00";
            default:
                return "";
        }
    }
}
