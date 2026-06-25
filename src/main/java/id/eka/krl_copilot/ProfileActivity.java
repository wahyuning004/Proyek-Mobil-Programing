package id.eka.krl_copilot;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.RadioGroup;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.widget.Toolbar;

import java.util.Locale;

public class ProfileActivity extends BaseActivity {

    private EditText etName, etCard, etEmergency;
    private RadioGroup rgMode;
    private RadioButton rbNormal, rbDisability;
    private TextView tvNameDisplay, tvCardDisplay;
    private Button btnSave, btnApplyMode, btnLogout;
    private TextToSpeech tts;
    private SharedPreferences prefs;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_profile);

        prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        etName = findViewById(R.id.et_profile_name);
        etCard = findViewById(R.id.et_profile_card);
        etEmergency = findViewById(R.id.et_profile_emergency);
        rgMode = findViewById(R.id.rg_mode);
        rbNormal = findViewById(R.id.rb_mode_normal);
        rbDisability = findViewById(R.id.rb_mode_disability);
        tvNameDisplay = findViewById(R.id.tv_profile_name_display);
        tvCardDisplay = findViewById(R.id.tv_profile_card_display);
        btnSave = findViewById(R.id.btn_save_profile);
        btnApplyMode = findViewById(R.id.btn_apply_mode);
        btnLogout = findViewById(R.id.btn_logout);

        loadProfileData();

        tts = new TextToSpeech(this, status -> {
            if (status == TextToSpeech.SUCCESS) {
                tts.setLanguage(new Locale("id", "ID"));
            }
        });

        rbDisability.setOnClickListener(v -> {
            if (tts != null) {
                tts.speak("Mode Disabilitas dipilih. Tekan tombol Terapkan Mode di bawah untuk mengaktifkan.", TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });

        btnSave.setOnClickListener(v -> saveProfile());
        btnApplyMode.setOnClickListener(v -> {
            applyMode();
            if (rbDisability.isChecked() && tts != null) {
                tts.speak("Mode Disabilitas telah diaktifkan. Pembaca layar siap digunakan.", TextToSpeech.QUEUE_FLUSH, null, null);
            }
        });
        btnLogout.setOnClickListener(v -> confirmLogout());

        setupBottomNav(R.id.nav_profile);
    }

    private void loadProfileData() {
        String name = prefs.getString("user_name", "");
        String card = prefs.getString("user_card", "");
        String emergency = prefs.getString("user_emergency", "");
        boolean isDisabilityMode = prefs.getBoolean("disability_mode", false);

        etName.setText(name);
        etCard.setText(card);
        if (etEmergency != null) etEmergency.setText(emergency);

        tvNameDisplay.setText(name.isEmpty() ? "Komuter KRL" : name);
        tvCardDisplay.setText(card.isEmpty() ? "KMT: -" : "KMT: " + card);

        if (isDisabilityMode) rbDisability.setChecked(true);
        else rbNormal.setChecked(true);
    }

    private void saveProfile() {
        String name = etName.getText().toString().trim();
        String card = etCard.getText().toString().trim();
        String emergency = etEmergency != null ? etEmergency.getText().toString().trim() : "";

        prefs.edit()
            .putString("user_name", name)
            .putString("user_card", card)
            .putString("user_emergency", emergency)
            .apply();

        tvNameDisplay.setText(name.isEmpty() ? "Komuter KRL" : name);
        tvCardDisplay.setText(card.isEmpty() ? "KMT: -" : "KMT: " + card);

        Toast.makeText(this, "Profil berhasil disimpan!", Toast.LENGTH_SHORT).show();
    }

    private void applyMode() {
        boolean setDisability = rbDisability.isChecked();
        boolean currentDisability = prefs.getBoolean("disability_mode", false);

        if (setDisability != currentDisability) {
            prefs.edit().putBoolean("disability_mode", setDisability).apply();

            String modeLabel = setDisability ? "Mode Difabel (Kontras Tinggi + Suara)" : "Mode Normal";
            Toast.makeText(this, "✅ " + modeLabel + " diaktifkan. Memuat ulang...", Toast.LENGTH_LONG).show();

            Intent intent = new Intent(this, MainActivity.class);
            intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
            startActivity(intent);
        } else {
            String modeTxt = setDisability ? "Mode Difabel sudah aktif" : "Mode Normal sudah aktif";
            Toast.makeText(this, modeTxt, Toast.LENGTH_SHORT).show();
        }
    }

    private void confirmLogout() {
        new AlertDialog.Builder(this)
            .setTitle("Keluar Aplikasi")
            .setMessage("Yakin ingin keluar dan kembali ke halaman login?\nData profil Anda tetap tersimpan.")
            .setPositiveButton("Ya, Keluar", (dialog, which) -> {
                prefs.edit().putBoolean("is_logged_in", false).apply();
                Intent intent = new Intent(this, LoginActivity.class);
                intent.addFlags(Intent.FLAG_ACTIVITY_NEW_TASK | Intent.FLAG_ACTIVITY_CLEAR_TASK);
                startActivity(intent);
            })
            .setNegativeButton("Batal", null)
            .show();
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
