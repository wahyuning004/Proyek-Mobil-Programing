package id.eka.krl_copilot;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.widget.Button;
import android.widget.EditText;
import android.widget.RadioButton;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

public class LoginActivity extends AppCompatActivity {

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        boolean isLoggedIn = prefs.getBoolean("is_logged_in", false);

        if (isLoggedIn) {
            startActivity(new Intent(this, MainActivity.class));
            finish();
            return;
        }

        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);

        EditText etName = findViewById(R.id.et_login_name);
        EditText etKmt = findViewById(R.id.et_login_kmt);
        EditText etEmergency = findViewById(R.id.et_login_emergency);
        RadioButton rbDisability = findViewById(R.id.rb_login_disability);
        Button btnLogin = findViewById(R.id.btn_login);

        btnLogin.setOnClickListener(v -> {
            String name = etName.getText().toString().trim();
            String emergency = etEmergency.getText().toString().trim();

            if (name.isEmpty() || emergency.isEmpty()) {
                Toast.makeText(this, "Nama dan No HP Darurat harus diisi!", Toast.LENGTH_SHORT).show();
                return;
            }

            prefs.edit()
                .putString("user_name", name)
                .putString("user_card", etKmt.getText().toString().trim())
                .putString("user_emergency", emergency)
                .putBoolean("disability_mode", rbDisability.isChecked())
                .putBoolean("is_logged_in", true)
                .apply();

            startActivity(new Intent(this, MainActivity.class));
            finish();
        });
    }
}
