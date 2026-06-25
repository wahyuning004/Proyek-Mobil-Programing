package id.eka.krl_copilot;

import android.content.Context;
import android.content.Intent;
import android.content.SharedPreferences;
import android.net.Uri;
import android.os.Bundle;
import android.widget.TextView;

import androidx.appcompat.widget.Toolbar;

public class TrainPanicActivity extends BaseActivity {

    private TextView tvEmergencyNum;
    private String emergencyNumber = "119";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_train_panic);

        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        emergencyNumber = prefs.getString("user_emergency", "119");
        if (emergencyNumber.isEmpty()) emergencyNumber = "119";

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setDisplayShowTitleEnabled(false);
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        initViews();

        // Show emergency number
        if (tvEmergencyNum != null) {
            tvEmergencyNum.setText("📞 Kontak Darurat: " + emergencyNumber);
        }

        setupListeners();

        setupBottomNav(0);
    }

    private void initViews() {
        tvEmergencyNum = findViewById(R.id.tv_emergency_num);
    }

    private void setupListeners() {

        // Call family/emergency
        findViewById(R.id.btn_call_family).setOnClickListener(v -> callNumber(emergencyNumber));
        // KCI
        findViewById(R.id.btn_call_kci).setOnClickListener(v -> callNumber("021121"));
        // Health
        findViewById(R.id.btn_call_health).setOnClickListener(v -> callNumber("119"));
        // Police
        findViewById(R.id.btn_call_police).setOnClickListener(v -> callNumber("110"));
        // WhatsApp SOS
        findViewById(R.id.btn_wa_sos).setOnClickListener(v -> sendWhatsAppLocation());
    }

    private void sendWhatsAppLocation() {
        Intent sendIntent = new Intent();
        sendIntent.setAction(Intent.ACTION_SEND);
        sendIntent.putExtra(Intent.EXTRA_TEXT, "Darurat! Saya membutuhkan bantuan. Lokasi saya saat ini: https://maps.google.com/?q=-6.2099,106.8502 (Stasiun Manggarai). Harap segera hubungi saya.");
        sendIntent.setType("text/plain");
        sendIntent.setPackage("com.whatsapp");
        try {
            startActivity(sendIntent);
        } catch (Exception e) {
            // Fallback if WA is not installed
            startActivity(Intent.createChooser(sendIntent, "Kirim SOS via:"));
        }
    }



    private void callNumber(String number) {
        Intent intent = new Intent(Intent.ACTION_DIAL);
        intent.setData(Uri.parse("tel:" + number));
        startActivity(intent);
    }

}
