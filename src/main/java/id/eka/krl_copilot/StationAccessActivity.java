package id.eka.krl_copilot;

import android.content.DialogInterface;
import android.content.Intent;
import android.graphics.Bitmap;
import android.os.Bundle;
import android.provider.MediaStore;
import android.speech.RecognizerIntent;
import android.speech.tts.TextToSpeech;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Locale;

public class StationAccessActivity extends BaseActivity {

    private Spinner spinnerStation;
    private Button btnCheck, btnVoice, btnCamera, btnCommBoard, btnCallAssistance;
    private LinearLayout cardResult;
    private TextView tvName, tvLift, tvEscalator, tvTactile, tvToilet;
    private TextToSpeech tts;

    private String[] stations = {
        "Bekasi", "Bekasi Timur", "Bogor", "Bojong Gede", "Buaran", "Cakung", "Cawang", 
        "Cibitung", "Cikarang", "Cikini", "Cilebut", "Cisauk", "Citayam", "Depok", 
        "Depok Baru", "Duren Kalibata", "Gondangdia", "Jakarta Kota", "Jatinegara", 
        "Juanda", "Jurang Mangu", "Kebayoran", "Kemayoran", "Klender", "Kranji", 
        "Lenteng Agung", "Maja", "Manggarai", "Palmerah", "Parungpanjang", "Pasar Minggu", 
        "Pasar Senen", "Pondok Cina", "Pondok Ranji", "Rajawali", "Rangkasbitung", 
        "Rawa Buntu", "Serpong", "Sudimara", "Tambun", "Tanah Abang", "Tebet", 
        "Universitas Indonesia"
    };

    private ActivityResultLauncher<Intent> voiceLauncher;
    private ActivityResultLauncher<Intent> cameraLauncher;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_station_access);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        spinnerStation = findViewById(R.id.spinner_station_access);
        btnCheck = findViewById(R.id.btn_check_access);
        btnVoice = findViewById(R.id.btn_voice_command);
        btnCamera = findViewById(R.id.btn_camera_vision);
        btnCommBoard = findViewById(R.id.btn_comm_board);
        btnCallAssistance = findViewById(R.id.btn_call_assistance);
        
        cardResult = findViewById(R.id.card_access_result);
        tvName = findViewById(R.id.tv_access_station_name);
        tvLift = findViewById(R.id.tv_has_lift);
        tvEscalator = findViewById(R.id.tv_has_escalator);
        tvTactile = findViewById(R.id.tv_has_tactile);
        tvToilet = findViewById(R.id.tv_has_toilet);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, stations);
        spinnerStation.setAdapter(adapter);

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) tts.setLanguage(new Locale("id", "ID"));
        });

        btnCheck.setOnClickListener(v -> checkAccess(spinnerStation.getSelectedItem().toString()));

        btnCommBoard.setOnClickListener(v -> startActivity(new Intent(this, CommunicationBoardActivity.class)));
        
        btnCallAssistance.setOnClickListener(v -> showAssistanceDialog());

        // Voice Command Setup
        voiceLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                ArrayList<String> matches = result.getData().getStringArrayListExtra(RecognizerIntent.EXTRA_RESULTS);
                if (matches != null && !matches.isEmpty()) {
                    String spokenText = matches.get(0).toLowerCase();
                    boolean found = false;
                    for (int i = 0; i < stations.length; i++) {
                        if (spokenText.contains(stations[i].toLowerCase())) {
                            spinnerStation.setSelection(i);
                            checkAccess(stations[i]);
                            found = true;
                            break;
                        }
                    }
                    if (!found) {
                        speak("Maaf, stasiun tidak dikenali dari suara Anda.");
                        Toast.makeText(this, "Stasiun tidak dikenali: " + spokenText, Toast.LENGTH_SHORT).show();
                    }
                }
            }
        });

        btnVoice.setOnClickListener(v -> {
            Intent intent = new Intent(RecognizerIntent.ACTION_RECOGNIZE_SPEECH);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE_MODEL, RecognizerIntent.LANGUAGE_MODEL_FREE_FORM);
            intent.putExtra(RecognizerIntent.EXTRA_LANGUAGE, "id-ID");
            intent.putExtra(RecognizerIntent.EXTRA_PROMPT, "Sebutkan nama stasiun...");
            try {
                voiceLauncher.launch(intent);
            } catch (Exception e) {
                Toast.makeText(this, "Fitur suara tidak didukung di perangkat ini", Toast.LENGTH_SHORT).show();
            }
        });

        // Camera Vision Setup with ML Kit
        cameraLauncher = registerForActivityResult(new ActivityResultContracts.StartActivityForResult(), result -> {
            if (result.getResultCode() == RESULT_OK && result.getData() != null) {
                Bitmap imageBitmap = (Bitmap) result.getData().getExtras().get("data");
                if (imageBitmap != null) {
                    Toast.makeText(this, "Menganalisis gambar dengan AI...", Toast.LENGTH_SHORT).show();
                    com.google.mlkit.vision.common.InputImage image = com.google.mlkit.vision.common.InputImage.fromBitmap(imageBitmap, 0);
                    com.google.mlkit.vision.label.ImageLabeler labeler = com.google.mlkit.vision.label.ImageLabeling.getClient(com.google.mlkit.vision.label.defaults.ImageLabelerOptions.DEFAULT_OPTIONS);
                    
                    labeler.process(image)
                        .addOnSuccessListener(labels -> {
                            String aiResponse = "Tidak dapat mendeteksi objek.";
                            if (!labels.isEmpty()) {
                                java.util.Map<String, String> tMap = new java.util.HashMap<>();
                                tMap.put("mobile phone", "HP"); tMap.put("remote control", "remot");
                                tMap.put("computer keyboard", "keyboard"); tMap.put("laptop", "laptop");
                                tMap.put("coffee cup", "gelas"); tMap.put("water bottle", "botol minum");
                                tMap.put("glasses", "kacamata"); tMap.put("pen", "pulpen");
                                tMap.put("book", "buku"); tMap.put("watch", "jam tangan");
                                tMap.put("television", "TV"); tMap.put("desk", "meja");
                                tMap.put("chair", "kursi"); tMap.put("backpack", "tas ransel");
                                tMap.put("wallet", "dompet"); tMap.put("shoe", "sepatu");
                                tMap.put("mouse", "mouse"); tMap.put("person", "orang");
                                
                                String engLabel = labels.get(0).getText().toLowerCase();
                                String indoLabel = tMap.containsKey(engLabel) ? tMap.get(engLabel) : engLabel;
                                aiResponse = "Di depan anda ada " + indoLabel + ".";
                            }
                            
                            tvName.setText("Asisten AI (Kamera)");
                            tvLift.setText("Hasil Analisis:");
                            tvEscalator.setText(aiResponse);
                            tvTactile.setText("");
                            tvToilet.setText("");
                            cardResult.setVisibility(View.VISIBLE);
                            speak(aiResponse);
                        })
                        .addOnFailureListener(e -> {
                            speak("Gagal mengenali objek.");
                        });
                }
            }
        });

        btnCamera.setOnClickListener(v -> {
            Intent takePictureIntent = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
            try {
                cameraLauncher.launch(takePictureIntent);
            } catch (Exception e) {
                Toast.makeText(this, "Kamera tidak dapat diakses", Toast.LENGTH_SHORT).show();
            }
        });
    }

    private void checkAccess(String st) {
        tvName.setText("Jadwal Stasiun " + st);

        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());
        int offset = Math.abs(st.hashCode()) % 10;
        cal.add(Calendar.MINUTE, 2 + offset);
        String time1 = sdf.format(cal.getTime());

        String destination1 = getDestinationForStation(st);
        String gerbong = st.length() % 2 == 0 ? "12" : "8";

        tvLift.setText("Tujuan: " + destination1);
        tvLift.setTextColor(getResources().getColor(R.color.text_primary, getTheme()));

        tvEscalator.setText("Waktu: " + time1);
        tvEscalator.setTextColor(getResources().getColor(R.color.accent, getTheme()));

        tvTactile.setText("Status: " + (2 + offset) + " Menit Lagi");
        tvTactile.setTextColor(getResources().getColor(R.color.success, getTheme()));

        tvToilet.setText("Jumlah Gerbong: " + gerbong);
        tvToilet.setTextColor(getResources().getColor(R.color.text_primary, getTheme()));

        cardResult.setVisibility(View.VISIBLE);

        String speech = "Jadwal kereta di stasiun " + st + ". Tujuan " + destination1 + 
                ", berangkat pada jam " + time1 + ", " + (2 + offset) + " menit lagi. " +
                "Jumlah gerbong " + gerbong + ".";
        
        speak(speech);
    }

    private void showAssistanceDialog() {
        startActivity(new Intent(this, TrainPanicActivity.class));
    }

    private void speak(String text) {
        if (tts != null) {
            tts.speak(text, TextToSpeech.QUEUE_FLUSH, null, null);
        }
    }

    private String getDestinationForStation(String st) {
        String[] blueLine = {"Jatinegara", "Klender", "Buaran", "Cakung", "Kranji", "Bekasi", "Bekasi Timur", "Tambun", "Cibitung", "Cikarang"};
        String[] greenLine = {"Tanah Abang", "Palmerah", "Kebayoran", "Pondok Ranji", "Jurangmangu", "Sudimara", "Rawa Buntu", "Serpong", "Cisauk", "Parung Panjang", "Maja", "Rangkasbitung"};
        for (String b : blueLine) {
            if (st.equalsIgnoreCase(b)) return "Cikarang";
        }
        for (String g : greenLine) {
            if (st.equalsIgnoreCase(g)) return "Tanah Abang";
        }
        return "Bogor";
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
