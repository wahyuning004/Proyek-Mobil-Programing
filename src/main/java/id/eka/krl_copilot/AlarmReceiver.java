package id.eka.krl_copilot;

import android.app.PendingIntent;
import android.content.BroadcastReceiver;
import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.location.Location;
import android.os.Build;
import android.os.Vibrator;
import android.widget.Toast;

import androidx.core.app.NotificationCompat;
import androidx.core.app.NotificationManagerCompat;

import com.google.android.gms.location.LocationResult;
import com.google.android.gms.location.LocationServices;

public class AlarmReceiver extends BroadcastReceiver {

    @Override
    public void onReceive(Context context, Intent intent) {
        if ("ACTION_PROCESS_LOCATION".equals(intent.getAction())) {
            LocationResult result = LocationResult.extractResult(intent);
            if (result != null) {
                Location loc = result.getLastLocation();
                if (loc != null) {
                    String stationName = intent.getStringExtra("station_name");
                    double targetLat = intent.getDoubleExtra("station_lat", 0);
                    double targetLon = intent.getDoubleExtra("station_lon", 0);

                    Location targetLoc = new Location("");
                    targetLoc.setLatitude(targetLat);
                    targetLoc.setLongitude(targetLon);

                    float distanceInMeters = loc.distanceTo(targetLoc);

                    // Jika jarak kurang dari 2 km (2000 meter)
                    if (distanceInMeters < 2000) {
                        triggerAlarm(context, stationName);
                        
                        // Cancel future updates since we arrived
                        Intent cancelIntent = new Intent(context, AlarmReceiver.class);
                        cancelIntent.setAction("ACTION_PROCESS_LOCATION");
                        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags |= PendingIntent.FLAG_MUTABLE;
                        PendingIntent pendingIntent = PendingIntent.getBroadcast(context, 0, cancelIntent, flags);
                        LocationServices.getFusedLocationProviderClient(context).removeLocationUpdates(pendingIntent);
                        
                        context.getSharedPreferences("KRLPrefs", Context.MODE_PRIVATE).edit().putBoolean("alarm_set", false).apply();
                    }
                }
            }
        } else if ("ACTION_TIME_ALARM".equals(intent.getAction())) {
            String stationName = intent.getStringExtra("station_name");
            triggerAlarm(context, stationName);
            context.getSharedPreferences("KRLPrefs", Context.MODE_PRIVATE).edit().putBoolean("alarm_set", false).apply();
        }
    }

    private void triggerAlarm(Context context, String stationName) {
        Intent fullScreenIntent = new Intent(context, FullScreenAlarmActivity.class);
        fullScreenIntent.putExtra("station_name", stationName);
        fullScreenIntent.setFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
        int flags = PendingIntent.FLAG_UPDATE_CURRENT;
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.S) flags |= PendingIntent.FLAG_MUTABLE;
        PendingIntent fullScreenPendingIntent = PendingIntent.getActivity(context, 0, fullScreenIntent, flags);

        NotificationCompat.Builder builder = new NotificationCompat.Builder(context, "station_alarm_v3")
                .setSmallIcon(android.R.drawable.ic_dialog_alert)
                .setContentTitle("Waktunya Turun!")
                .setContentText("Anda sudah berada di dekat Stasiun " + stationName)
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setCategory(NotificationCompat.CATEGORY_ALARM)
                .setFullScreenIntent(fullScreenPendingIntent, true)
                .setAutoCancel(true);

        NotificationManagerCompat notificationManager = NotificationManagerCompat.from(context);
        try {
            notificationManager.notify(1001, builder.build());
        } catch (SecurityException e) {
            // Permission missing
        }
        
        try {
            context.startActivity(fullScreenIntent);
        } catch (Exception e) {
            // Background start restricted on Android 10+ without full screen intent, but we try anyway just in case.
        }

        Toast.makeText(context, "Mendekati " + stationName + "!", Toast.LENGTH_LONG).show();
    }
}
