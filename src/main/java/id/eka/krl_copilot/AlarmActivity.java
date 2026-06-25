package id.eka.krl_copilot;

import android.Manifest;
import android.app.NotificationChannel;
import android.app.NotificationManager;
import android.app.PendingIntent;
import android.content.Intent;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.os.Build;
import android.os.Bundle;
import android.view.View;
import android.app.AlarmManager;
import android.app.TimePickerDialog;
import android.content.Context;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;
import java.util.Calendar;

import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationRequest;
import com.google.android.gms.location.LocationServices;
import com.google.android.gms.location.Priority;

import java.util.HashMap;
import java.util.Map;

public class AlarmActivity extends BaseActivity {

    private Spinner spinnerStation;
    private TextView tvAlarmInfo;
    private Button btnSetAlarm, btnSetTimeAlarm, btnCancelAlarm;
    private LinearLayout cardAlarmStatus;

    private FusedLocationProviderClient fusedLocationClient;

    // Complete coordinate data for stations
    private final Map<String, double[]> stationCoordinates = new HashMap<String, double[]>() {{
        // Red Line
        put("Jakarta Kota", new double[]{-6.1376, 106.8146});
        put("Jayakarta", new double[]{-6.1415, 106.8206});
        put("Mangga Besar", new double[]{-6.1495, 106.8249});
        put("Sawah Besar", new double[]{-6.1606, 106.8276});
        put("Juanda", new double[]{-6.1667, 106.8282});
        put("Gondangdia", new double[]{-6.1860, 106.8326});
        put("Cikini", new double[]{-6.1985, 106.8403});
        put("Manggarai", new double[]{-6.2099, 106.8502});
        put("Tebet", new double[]{-6.2263, 106.8581});
        put("Cawang", new double[]{-6.2427, 106.8585});
        put("Duren Kalibata", new double[]{-6.2554, 106.8546});
        put("Pasar Minggu Baru", new double[]{-6.2644, 106.8496});
        put("Pasar Minggu", new double[]{-6.2842, 106.8443});
        put("Tanjung Barat", new double[]{-6.3051, 106.8398});
        put("Lenteng Agung", new double[]{-6.3314, 106.8335});
        put("Universitas Pancasila", new double[]{-6.3444, 106.8306});
        put("Universitas Indonesia", new double[]{-6.3607, 106.8285});
        put("Pondok Cina", new double[]{-6.3688, 106.8315});
        put("Depok Baru", new double[]{-6.3912, 106.8188});
        put("Depok", new double[]{-6.4045, 106.8166});
        put("Citayam", new double[]{-6.4485, 106.8024});
        put("Bojong Gede", new double[]{-6.4936, 106.7946});
        put("Cilebut", new double[]{-6.5332, 106.7997});
        put("Bogor", new double[]{-6.5950, 106.7881});
        // Blue Line
        put("Jatinegara", new double[]{-6.2150, 106.8687});
        put("Klender", new double[]{-6.2141, 106.8988});
        put("Buaran", new double[]{-6.2152, 106.9242});
        put("Klender Baru", new double[]{-6.2185, 106.9416});
        put("Cakung", new double[]{-6.2181, 106.9535});
        put("Kranji", new double[]{-6.2244, 106.9796});
        put("Bekasi", new double[]{-6.2361, 106.9994});
        put("Bekasi Timur", new double[]{-6.2443, 107.0189});
        put("Tambun", new double[]{-6.2575, 107.0673});
        put("Cibitung", new double[]{-6.2652, 107.0988});
        put("Cikarang", new double[]{-6.2559, 107.1448});
        // Green Line
        put("Tanah Abang", new double[]{-6.1855, 106.8105});
        put("Palmerah", new double[]{-6.2074, 106.7971});
        put("Kebayoran", new double[]{-6.2362, 106.7820});
        put("Pondok Ranji", new double[]{-6.2785, 106.7388});
        put("Jurangmangu", new double[]{-6.2891, 106.7288});
        put("Sudimara", new double[]{-6.2995, 106.7118});
        put("Rawa Buntu", new double[]{-6.3155, 106.6853});
        put("Serpong", new double[]{-6.3214, 106.6661});
        put("Cisauk", new double[]{-6.3262, 106.6432});
        put("Cicayur", new double[]{-6.3323, 106.6186});
        put("Parung Panjang", new double[]{-6.3456, 106.5683});
        put("Cilejit", new double[]{-6.3533, 106.5186});
        put("Daru", new double[]{-6.3541, 106.4957});
        put("Tenjo", new double[]{-6.3514, 106.4608});
        put("Tigaraksa", new double[]{-6.3432, 106.4357});
        put("Cikoya", new double[]{-6.3396, 106.4173});
        put("Maja", new double[]{-6.3315, 106.3888});
        put("Citeras", new double[]{-6.3424, 106.3218});
        put("Rangkasbitung", new double[]{-6.3524, 106.2519});
    }};
    private String[] stationNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_alarm);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);

        initViews();
        createNotificationChannel();

        stationNames = stationCoordinates.keySet().toArray(new String[0]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, stationNames);
        spinnerStation.setAdapter(adapter);

        btnSetAlarm.setOnClickListener(v -> setAlarm());
        btnCancelAlarm.setOnClickListener(v -> cancelAlarm());

        checkExistingAlarm();
        setupBottomNav(R.id.nav_alarm);
    }

    private void initViews() {
        spinnerStation = findViewById(R.id.spinner_alarm_station);
        tvAlarmInfo = findViewById(R.id.tv_alarm_info);
        btnSetAlarm = findViewById(R.id.btn_set_alarm);
        btnSetTimeAlarm = findViewById(R.id.btn_set_time_alarm);
        btnCancelAlarm = findViewById(R.id.btn_cancel_alarm);
        cardAlarmStatus = findViewById(R.id.card_alarm_status);
        
        btnSetTimeAlarm.setOnClickListener(v -> showTimePicker());

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            if (ActivityCompat.checkSelfPermission(this, Manifest.permission.POST_NOTIFICATIONS) != PackageManager.PERMISSION_GRANTED) {
                ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.POST_NOTIFICATIONS}, 1002);
            }
        }
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) {
            AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
            if (alarmManager != null && !alarmManager.canScheduleExactAlarms()) {
                Intent intent = new Intent(android.provider.Settings.ACTION_REQUEST_SCHEDULE_EXACT_ALARM);
                startActivity(intent);
            }
        }
    }

    private void showTimePicker() {
        Calendar calendar = Calendar.getInstance();
        int hour = calendar.get(Calendar.HOUR_OF_DAY);
        int minute = calendar.get(Calendar.MINUTE);

        TimePickerDialog timePickerDialog = new TimePickerDialog(this,
                (view, hourOfDay, minuteOfHour) -> setTimeAlarm(hourOfDay, minuteOfHour),
                hour, minute, true);
        timePickerDialog.show();
    }

    private void setTimeAlarm(int hourOfDay, int minute) {
        String station = spinnerStation.getSelectedItem().toString();
        
        Calendar calendar = Calendar.getInstance();
        calendar.set(Calendar.HOUR_OF_DAY, hourOfDay);
        calendar.set(Calendar.MINUTE, minute);
        calendar.set(Calendar.SECOND, 0);

        if (calendar.getTimeInMillis() <= System.currentTimeMillis()) {
            calendar.add(Calendar.DAY_OF_YEAR, 1);
        }

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.setAction("ACTION_TIME_ALARM");
        intent.putExtra("station_name", station);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags |= PendingIntent.FLAG_MUTABLE;
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 1, intent, flags);

        if (alarmManager != null) {
            alarmManager.setExactAndAllowWhileIdle(AlarmManager.RTC_WAKEUP, calendar.getTimeInMillis(), pendingIntent);
        }

        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        prefs.edit().putBoolean("alarm_set", true).putString("alarm_station", station + " (Jam " + String.format("%02d:%02d", hourOfDay, minute) + ")").apply();

        HistoryHelper.saveHistory(this, "Set Alarm Waktu", station);
        Toast.makeText(this, "Alarm waktu diaktifkan untuk jam " + String.format("%02d:%02d", hourOfDay, minute), Toast.LENGTH_LONG).show();
        updateUI(true, station + " (Jam " + String.format("%02d:%02d", hourOfDay, minute) + ")");
    }

    private void createNotificationChannel() {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            CharSequence name = getString(R.string.alarm_channel_name);
            String description = getString(R.string.alarm_channel_desc);
            int importance = NotificationManager.IMPORTANCE_HIGH;
            NotificationChannel channel = new NotificationChannel("station_alarm_v3", name, importance);
            channel.setDescription(description);
            // Enable vibration
            channel.enableVibration(true);
            channel.setVibrationPattern(new long[]{0, 1000, 500, 1000, 500, 1000});

            // Set sound
            android.media.AudioAttributes audioAttributes = new android.media.AudioAttributes.Builder()
                    .setContentType(android.media.AudioAttributes.CONTENT_TYPE_SONIFICATION)
                    .setUsage(android.media.AudioAttributes.USAGE_ALARM)
                    .build();
            channel.setSound(android.media.RingtoneManager.getDefaultUri(android.media.RingtoneManager.TYPE_ALARM), audioAttributes);

            NotificationManager notificationManager = getSystemService(NotificationManager.class);
            notificationManager.createNotificationChannel(channel);
        }
    }

    private void setAlarm() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION, Manifest.permission.ACCESS_COARSE_LOCATION}, 1001);
            return;
        } else if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.Q && ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_BACKGROUND_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_BACKGROUND_LOCATION}, 1003);
            return;
        }

        String station = spinnerStation.getSelectedItem().toString();
        double[] coords = stationCoordinates.get(station);

        LocationRequest locationRequest = new LocationRequest.Builder(Priority.PRIORITY_HIGH_ACCURACY, 15000)
                .setMinUpdateIntervalMillis(10000)
                .build();

        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.setAction("ACTION_PROCESS_LOCATION");
        intent.putExtra("station_name", station);
        intent.putExtra("station_lat", coords[0]);
        intent.putExtra("station_lon", coords[1]);

        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags |= PendingIntent.FLAG_MUTABLE;

        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, flags);
        fusedLocationClient.requestLocationUpdates(locationRequest, pendingIntent);

        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        prefs.edit().putBoolean("alarm_set", true).putString("alarm_station", station).apply();

        HistoryHelper.saveHistory(this, "Set Alarm GPS", station);
        Toast.makeText(this, "Alarm GPS diaktifkan untuk stasiun " + station, Toast.LENGTH_LONG).show();
        
        updateUI(true, station);
    }

    private void cancelAlarm() {
        Intent intent = new Intent(this, AlarmReceiver.class);
        intent.setAction("ACTION_PROCESS_LOCATION");
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags |= PendingIntent.FLAG_MUTABLE;
        
        PendingIntent pendingIntent = PendingIntent.getBroadcast(this, 0, intent, flags);
        fusedLocationClient.removeLocationUpdates(pendingIntent);

        AlarmManager alarmManager = (AlarmManager) getSystemService(Context.ALARM_SERVICE);
        Intent timeIntent = new Intent(this, AlarmReceiver.class);
        timeIntent.setAction("ACTION_TIME_ALARM");
        PendingIntent timePendingIntent = PendingIntent.getBroadcast(this, 1, timeIntent, flags);
        if (alarmManager != null) {
            alarmManager.cancel(timePendingIntent);
        }
        
        getSharedPreferences("KRLPrefs", MODE_PRIVATE).edit().putBoolean("alarm_set", false).apply();
        Toast.makeText(this, "Alarm dibatalkan", Toast.LENGTH_SHORT).show();
        updateUI(false, "");
    }

    private void checkExistingAlarm() {
        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        boolean isSet = prefs.getBoolean("alarm_set", false);
        if (isSet) {
            String station = prefs.getString("alarm_station", "");
            updateUI(true, station);
        } else {
            updateUI(false, "");
        }
    }

    private void updateUI(boolean isSet, String station) {
        if (isSet) {
            cardAlarmStatus.setVisibility(View.VISIBLE);
            btnCancelAlarm.setVisibility(View.VISIBLE);
            btnSetAlarm.setVisibility(View.GONE);
            btnSetTimeAlarm.setVisibility(View.GONE);
            tvAlarmInfo.setText("Memantau perjalanan ke Stasiun " + station);
        } else {
            cardAlarmStatus.setVisibility(View.GONE);
            btnCancelAlarm.setVisibility(View.GONE);
            btnSetAlarm.setVisibility(View.VISIBLE);
            btnSetTimeAlarm.setVisibility(View.VISIBLE);
        }
    }
}
