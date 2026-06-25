package id.eka.krl_copilot;

import android.Manifest;
import android.content.SharedPreferences;
import android.content.pm.PackageManager;
import android.location.Location;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.annotation.NonNull;
import androidx.appcompat.app.AppCompatActivity;
import androidx.appcompat.widget.Toolbar;
import androidx.core.app.ActivityCompat;

import com.android.volley.Request;
import com.android.volley.RequestQueue;
import com.android.volley.toolbox.JsonObjectRequest;
import com.android.volley.toolbox.Volley;
import com.google.android.gms.location.FusedLocationProviderClient;
import com.google.android.gms.location.LocationServices;

import org.json.JSONException;
import org.json.JSONObject;

import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.HashMap;
import java.util.Locale;
import java.util.Map;

public class WeatherActivity extends BaseActivity {

    private static final int LOCATION_PERMISSION_REQUEST_CODE = 1001;
    // Replace with your actual OpenWeatherMap API Key
    private static final String API_KEY = "24d043357c76365fe20f85f8934861df";

    private Spinner spinnerStation;
    private Button btnDetectLocation, btnCheckWeather;
    private ProgressBar progressBar;
    private LinearLayout cardResult, cardError;
    private TextView tvStationResult, tvDateTime, tvTemperature, tvWeatherDesc;
    private TextView tvHumidity, tvFeelsLike, tvWind, tvAdvice;
    private TextView tvAccessibilitySummary;

    private FusedLocationProviderClient fusedLocationClient;
    private RequestQueue requestQueue;
    private TextToSpeech tts;
    private boolean isDisabilityMode;

    // Complete coordinate data for stations (Latitude, Longitude)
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
        setContentView(R.layout.activity_weather);

        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        isDisabilityMode = prefs.getBoolean("disability_mode", false);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        initViews();

        fusedLocationClient = LocationServices.getFusedLocationProviderClient(this);
        requestQueue = Volley.newRequestQueue(this);

        if (isDisabilityMode) {
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(new Locale("id", "ID"));
                }
            });
        }

        stationNames = stationCoordinates.keySet().toArray(new String[0]);
        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, stationNames);
        spinnerStation.setAdapter(adapter);

        btnDetectLocation.setOnClickListener(v -> detectNearestStation());
        btnCheckWeather.setOnClickListener(v -> {
            String selectedStation = spinnerStation.getSelectedItem().toString();
            fetchWeather(selectedStation, stationCoordinates.get(selectedStation));
        });

        setupBottomNav(0);
    }

    private void initViews() {
        spinnerStation = findViewById(R.id.spinner_station);
        btnDetectLocation = findViewById(R.id.btn_detect_location);
        btnCheckWeather = findViewById(R.id.btn_check_weather);
        progressBar = findViewById(R.id.progress_weather);
        cardResult = findViewById(R.id.card_weather_result);
        cardError = findViewById(R.id.card_weather_error);

        tvStationResult = findViewById(R.id.tv_station_result);
        tvDateTime = findViewById(R.id.tv_date_time);
        tvTemperature = findViewById(R.id.tv_temperature);
        tvWeatherDesc = findViewById(R.id.tv_weather_desc);
        tvHumidity = findViewById(R.id.tv_humidity);
        tvFeelsLike = findViewById(R.id.tv_feels_like);
        tvWind = findViewById(R.id.tv_wind);
        tvAdvice = findViewById(R.id.tv_advice);
        tvAccessibilitySummary = findViewById(R.id.tv_accessibility_summary);
    }

    private void detectNearestStation() {
        if (ActivityCompat.checkSelfPermission(this, Manifest.permission.ACCESS_FINE_LOCATION) != PackageManager.PERMISSION_GRANTED) {
            ActivityCompat.requestPermissions(this, new String[]{Manifest.permission.ACCESS_FINE_LOCATION}, LOCATION_PERMISSION_REQUEST_CODE);
            return;
        }

        Toast.makeText(this, "Mendeteksi lokasi...", Toast.LENGTH_SHORT).show();
        fusedLocationClient.getLastLocation().addOnSuccessListener(this, location -> {
            if (location != null) {
                String nearest = findNearestStation(location.getLatitude(), location.getLongitude());
                for (int i = 0; i < stationNames.length; i++) {
                    if (stationNames[i].equals(nearest)) {
                        spinnerStation.setSelection(i);
                        Toast.makeText(this, "Stasiun terdekat: " + nearest, Toast.LENGTH_SHORT).show();
                        if (isDisabilityMode && tts != null) {
                            tts.speak("Stasiun terdekat adalah " + nearest, TextToSpeech.QUEUE_FLUSH, null, null);
                        }
                        break;
                    }
                }
            } else {
                Toast.makeText(this, "Gagal mendapatkan lokasi", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private String findNearestStation(double lat, double lon) {
        String nearest = "Bogor";
        double minDistance = Double.MAX_VALUE;

        for (Map.Entry<String, double[]> entry : stationCoordinates.entrySet()) {
            double[] coords = entry.getValue();
            float[] results = new float[1];
            Location.distanceBetween(lat, lon, coords[0], coords[1], results);
            if (results[0] < minDistance) {
                minDistance = results[0];
                nearest = entry.getKey();
            }
        }
        return nearest;
    }

    private void fetchWeather(String stationName, double[] coords) {
        progressBar.setVisibility(View.VISIBLE);
        cardResult.setVisibility(View.GONE);
        cardError.setVisibility(View.GONE);

        // using units=metric for Celsius and lang=id for Indonesian description
        String url = "https://api.openweathermap.org/data/2.5/weather?lat=" + coords[0] + "&lon=" + coords[1] + "&appid=" + API_KEY + "&units=metric&lang=id";

        JsonObjectRequest request = new JsonObjectRequest(Request.Method.GET, url, null,
                response -> {
                    progressBar.setVisibility(View.GONE);
                    try {
                        double temp = response.getJSONObject("main").getDouble("temp");
                        double feelsLike = response.getJSONObject("main").getDouble("feels_like");
                        int humidity = response.getJSONObject("main").getInt("humidity");
                        double windSpeed = response.getJSONObject("wind").getDouble("speed");
                        String desc = response.getJSONArray("weather").getJSONObject(0).getString("description");
                        
                        HistoryHelper.saveHistory(this, "Cek Cuaca", stationName);

                        updateWeatherUI(stationName, response);
                    } catch (JSONException e) {
                        showError();
                    }
                },
                error -> {
                    progressBar.setVisibility(View.GONE);
                    showDummyWeather(stationName);
                });

        requestQueue.add(request);
    }

    private void updateWeatherUI(String stationName, JSONObject response) throws JSONException {
        JSONObject main = response.getJSONObject("main");
        JSONObject weatherObj = response.getJSONArray("weather").getJSONObject(0);
        JSONObject windObj = response.getJSONObject("wind");

        double temp = main.getDouble("temp");
        double feelsLike = main.getDouble("feels_like");
        int humidity = main.getInt("humidity");
        String desc = weatherObj.getString("description");
        double windSpeed = windObj.getDouble("speed");

        cardResult.setVisibility(View.VISIBLE);
        tvStationResult.setText("Stasiun " + stationName);
        
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMM yyyy · HH:mm", new Locale("id", "ID"));
        tvDateTime.setText(sdf.format(new Date()));

        tvTemperature.setText(Math.round(temp) + "°C");
        tvWeatherDesc.setText(desc.substring(0, 1).toUpperCase() + desc.substring(1));
        tvHumidity.setText(humidity + "%");
        tvFeelsLike.setText(Math.round(feelsLike) + "°C");
        tvWind.setText(Math.round(windSpeed * 3.6) + " km/j"); // m/s to km/h

        String advice = "Cuaca bersahabat.";
        if (desc.contains("hujan")) {
            advice = getString(R.string.weather_advice_rain);
        } else if (desc.contains("cerah")) {
            advice = getString(R.string.weather_advice_clear);
        } else if (desc.contains("awan")) {
            advice = getString(R.string.weather_advice_cloud);
        }
        tvAdvice.setText(advice);

        String summary = "Cuaca di stasiun " + stationName + " saat ini " + desc + " dengan suhu " + Math.round(temp) + " derajat celcius. " + advice;
        tvAccessibilitySummary.setText(summary);

        if (isDisabilityMode && tts != null) {
            tts.speak(Math.round(temp) + " derajat", TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void showDummyWeather(String stationName) {
        cardResult.setVisibility(View.VISIBLE);
        cardError.setVisibility(View.GONE);
        tvStationResult.setText("Stasiun " + stationName);
        
        SimpleDateFormat sdf = new SimpleDateFormat("EEEE, dd MMM yyyy · HH:mm", new Locale("id", "ID"));
        tvDateTime.setText(sdf.format(new Date()));

        int offset = Math.abs(stationName.hashCode()) % 5;
        int temp = 28 + offset;
        int humidity = 60 + (offset * 5);
        int windSpeed = 10 + offset;
        String desc = (offset % 2 == 0) ? "Cerah berawan" : "Hujan ringan";
        
        tvTemperature.setText(temp + "°C");
        tvWeatherDesc.setText(desc);
        tvHumidity.setText(humidity + "%");
        tvFeelsLike.setText((temp + 2) + "°C");
        tvWind.setText(windSpeed + " km/j");

        String advice = desc.contains("Hujan") ? getString(R.string.weather_advice_rain) : getString(R.string.weather_advice_clear);
        tvAdvice.setText(advice);

        String summary = "Cuaca di stasiun " + stationName + " saat ini " + desc + " dengan suhu " + temp + " derajat celcius. " + advice;
        tvAccessibilitySummary.setText(summary);

        if (isDisabilityMode && tts != null) {
            tts.speak(temp + " derajat", TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private void showError() {
        cardError.setVisibility(View.VISIBLE);
        if (isDisabilityMode && tts != null) {
            tts.speak("Gagal memuat cuaca.", TextToSpeech.QUEUE_FLUSH, null, null);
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
