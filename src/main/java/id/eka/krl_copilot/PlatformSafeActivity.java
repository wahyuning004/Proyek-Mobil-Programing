package id.eka.krl_copilot;

import android.content.Context;
import android.content.SharedPreferences;
import android.hardware.Sensor;
import android.hardware.SensorEvent;
import android.hardware.SensorEventListener;
import android.hardware.SensorManager;
import android.media.AudioManager;
import android.media.ToneGenerator;
import android.os.Bundle;
import android.os.VibrationEffect;
import android.os.Vibrator;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class PlatformSafeActivity extends BaseActivity implements SensorEventListener {

    private SensorManager sensorManager;
    private Sensor proximitySensor;
    private Vibrator vibrator;
    private TextToSpeech tts;
    private ToneGenerator toneGenerator;

    private TextView tvPlatformStatus, tvProximityValue, tvSensorStatusMain, tvSensorIcon;
    private Button btnStart, btnStop;
    private LinearLayout bannerWarning, layoutSensorIndicator;
    private View viewPulse;

    private boolean isSensorActive = false;
    private boolean isWarningActive = false;
    private boolean isDisabilityMode = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_platform_safe);

        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        isDisabilityMode = prefs.getBoolean("disability_mode", false);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        toolbar.setNavigationOnClickListener(v -> finish());

        sensorManager = (SensorManager) getSystemService(Context.SENSOR_SERVICE);
        proximitySensor = sensorManager.getDefaultSensor(Sensor.TYPE_PROXIMITY);
        vibrator = (Vibrator) getSystemService(Context.VIBRATOR_SERVICE);
        toneGenerator = new ToneGenerator(AudioManager.STREAM_ALARM, 100);

        if (isDisabilityMode) {
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("id", "ID"));
            });
        }

        initViews();

        if (proximitySensor == null) {
            Toast.makeText(this, R.string.no_sensor, Toast.LENGTH_LONG).show();
            btnStart.setEnabled(false);
            tvPlatformStatus.setText("Sensor Proximity Tidak Tersedia");
        }

        btnStart.setOnClickListener(v -> startSensor());
        btnStop.setOnClickListener(v -> stopSensor());

        setupBottomNav(R.id.nav_home); // Can stay at home since there's no sensor nav, or wait, sensor is not in bottom nav. 
        // Let's hide selection or select nothing. But nav_home is fine, or we can select nothing if we don't have it.
        // Actually bottom nav menu doesn't have sensor. I will select nothing by using 0.
        setupBottomNav(0);
    }

    private void initViews() {
        tvPlatformStatus = findViewById(R.id.tv_platform_status);
        tvProximityValue = findViewById(R.id.tv_proximity_value);
        tvSensorStatusMain = findViewById(R.id.tv_sensor_status_main);
        tvSensorIcon = findViewById(R.id.tv_sensor_icon);
        btnStart = findViewById(R.id.btn_start_sensor);
        btnStop = findViewById(R.id.btn_stop_sensor);
        bannerWarning = findViewById(R.id.banner_warning);
        layoutSensorIndicator = findViewById(R.id.layout_sensor_indicator);
        viewPulse = findViewById(R.id.view_pulse);
    }

    private void startSensor() {
        if (proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
            isSensorActive = true;
            btnStart.setVisibility(View.GONE);
            btnStop.setVisibility(View.VISIBLE);
            tvSensorStatusMain.setText("AKTIF");
            tvPlatformStatus.setText("Memantau Jarak Aman...");
            
            if (isDisabilityMode && tts != null) {
                tts.speak("Sensor aman peron diaktifkan.", TextToSpeech.QUEUE_FLUSH, null, null);
            }
        }
    }

    private void stopSensor() {
        if (isSensorActive) {
            sensorManager.unregisterListener(this);
            isSensorActive = false;
            btnStart.setVisibility(View.VISIBLE);
            btnStop.setVisibility(View.GONE);
            bannerWarning.setVisibility(View.GONE);
            tvSensorStatusMain.setText("NONAKTIF");
            tvPlatformStatus.setText("Sensor Proximity Nonaktif");
            tvProximityValue.setText("Jarak: -- cm");
            layoutSensorIndicator.setBackgroundResource(R.drawable.bg_circle);
            
            if (isDisabilityMode && tts != null) {
                tts.speak("Sensor dimatikan.", TextToSpeech.QUEUE_FLUSH, null, null);
            }
        }
    }

    @Override
    public void onSensorChanged(SensorEvent event) {
        if (event.sensor.getType() == Sensor.TYPE_PROXIMITY) {
            float distance = event.values[0];
            tvProximityValue.setText(String.format("Jarak: %.1f cm", distance));

            // Cek rintangan hingga batas 100 cm (jika hardware sensor mendukung)
            if (distance < proximitySensor.getMaximumRange() && distance < 100.0f) {
                // Too Close!
                if (!isWarningActive) {
                    isWarningActive = true;
                    tvPlatformStatus.setText(R.string.platform_warning);
                    tvPlatformStatus.setTextColor(getResources().getColor(R.color.danger, getTheme()));
                    bannerWarning.setVisibility(View.VISIBLE);
                    layoutSensorIndicator.setBackgroundTintList(android.content.res.ColorStateList.valueOf(getResources().getColor(R.color.danger, getTheme())));
                    
                    if (vibrator != null) {
                        long[] pattern = {0, 300, 100, 300};
                        vibrator.vibrate(pattern, -1);
                    }
                    if (toneGenerator != null) {
                        toneGenerator.startTone(ToneGenerator.TONE_CDMA_ALERT_NETWORK_LITE, 200);
                    }
                    if (isDisabilityMode && tts != null) {
                        tts.speak("Awas, ada rintangan di depan!", TextToSpeech.QUEUE_FLUSH, null, null);
                    }
                }
            } else {
                // Safe
                if (isWarningActive) {
                    isWarningActive = false;
                    bannerWarning.setVisibility(View.GONE);
                    layoutSensorIndicator.setBackgroundTintList(null);
                    layoutSensorIndicator.setBackgroundResource(R.drawable.bg_circle);
                }
            }
        }
    }

    @Override
    public void onAccuracyChanged(Sensor sensor, int accuracy) {}

    @Override
    protected void onPause() {
        super.onPause();
        if (isSensorActive) {
            sensorManager.unregisterListener(this);
        }
    }

    @Override
    protected void onResume() {
        super.onResume();
        if (isSensorActive && proximitySensor != null) {
            sensorManager.registerListener(this, proximitySensor, SensorManager.SENSOR_DELAY_NORMAL);
        }
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }
}
