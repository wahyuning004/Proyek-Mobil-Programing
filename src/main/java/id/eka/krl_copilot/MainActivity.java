package id.eka.krl_copilot;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.LinearLayout;
import android.widget.TextView;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.app.AppCompatDelegate;
import com.google.android.material.bottomnavigation.BottomNavigationView;

import android.os.Handler;
import android.os.Looper;
import android.widget.Toast;

public class MainActivity extends BaseActivity {

    private boolean doubleBackToExitPressedOnce = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);

        // Greeting
        TextView tvGreeting = findViewById(R.id.tv_greeting);
        String name = prefs.getString("user_name", "Komuter");
        tvGreeting.setText("Selamat datang, " + name + "!");

        // Setup Feature Cards
        LinearLayout cardWeather = findViewById(R.id.card_weather);
        LinearLayout cardAlarm = findViewById(R.id.card_alarm);
        LinearLayout cardAccess = findViewById(R.id.card_access);
        LinearLayout cardPlatform = findViewById(R.id.card_platform);
        LinearLayout cardPanic = findViewById(R.id.card_panic);
        LinearLayout cardRoute = findViewById(R.id.card_route);

        cardWeather.setOnClickListener(v -> startActivity(new Intent(this, WeatherActivity.class)));
        cardAlarm.setOnClickListener(v -> startActivity(new Intent(this, AlarmActivity.class)));
        cardAccess.setOnClickListener(v -> startActivity(new Intent(this, StationAccessActivity.class)));
        cardPlatform.setOnClickListener(v -> startActivity(new Intent(this, ScheduleActivity.class)));
        cardPanic.setOnClickListener(v -> startActivity(new Intent(this, TrainPanicActivity.class)));
        cardRoute.setOnClickListener(v -> startActivity(new Intent(this, RouteNotesActivity.class)));

        // Setup Bottom Navigation
        setupBottomNav(R.id.nav_home);
    }

    @Override
    public void onBackPressed() {
        if (doubleBackToExitPressedOnce) {
            super.onBackPressed();
            return;
        }

        this.doubleBackToExitPressedOnce = true;
        Toast.makeText(this, "Tekan sekali lagi untuk keluar aplikasi", Toast.LENGTH_SHORT).show();

        new Handler(Looper.getMainLooper()).postDelayed(() -> doubleBackToExitPressedOnce = false, 2000);
    }
}