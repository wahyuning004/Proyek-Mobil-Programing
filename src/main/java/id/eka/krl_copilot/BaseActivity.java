package id.eka.krl_copilot;

import android.content.Intent;
import android.content.SharedPreferences;
import android.os.Bundle;
import android.speech.tts.TextToSpeech;
import android.view.MotionEvent;
import android.view.View;
import android.view.ViewGroup;
import java.util.Locale;

import androidx.appcompat.app.AppCompatActivity;

import com.google.android.material.bottomnavigation.BottomNavigationView;

public class BaseActivity extends AppCompatActivity {

    protected TextToSpeech tts;
    protected boolean isDisabilityMode;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        // Terapkan mode difabel jika aktif
        SharedPreferences prefs = getSharedPreferences("KRLPrefs", MODE_PRIVATE);
        isDisabilityMode = prefs.getBoolean("disability_mode", false);
        if (isDisabilityMode) {
            setTheme(R.style.Theme_KRLCoPilot_Disability);
            tts = new TextToSpeech(this, status -> {
                if (status == TextToSpeech.SUCCESS) {
                    tts.setLanguage(new Locale("id", "ID"));
                }
            });
        }
        super.onCreate(savedInstanceState);
        overridePendingTransition(0, 0); // Disable enter animation
    }

    @Override
    public boolean dispatchTouchEvent(MotionEvent ev) {
        if (ev.getAction() == MotionEvent.ACTION_UP && isDisabilityMode && tts != null) {
            View v = findViewAtPosition(getWindow().getDecorView(), (int) ev.getRawX(), (int) ev.getRawY());
            if (v != null) {
                String textToSpeak = "";
                if (v instanceof android.widget.TextView) {
                    textToSpeak = ((android.widget.TextView) v).getText().toString();
                } else if (v.getContentDescription() != null) {
                    textToSpeak = v.getContentDescription().toString();
                }
                
                // If it's a layout/button, try to find text inside it
                if (textToSpeak.isEmpty() && v instanceof ViewGroup) {
                    textToSpeak = extractTextFromViewGroup((ViewGroup) v);
                }

                if (!textToSpeak.isEmpty()) {
                    tts.speak(textToSpeak, TextToSpeech.QUEUE_FLUSH, null, null);
                }
            }
        }
        return super.dispatchTouchEvent(ev);
    }

    private String extractTextFromViewGroup(ViewGroup vg) {
        StringBuilder sb = new StringBuilder();
        for (int i = 0; i < vg.getChildCount(); i++) {
            View child = vg.getChildAt(i);
            if (child.getVisibility() == View.VISIBLE) {
                if (child instanceof android.widget.TextView) {
                    sb.append(((android.widget.TextView) child).getText().toString()).append(". ");
                } else if (child instanceof ViewGroup) {
                    sb.append(extractTextFromViewGroup((ViewGroup) child));
                }
            }
        }
        return sb.toString();
    }

    private View findViewAtPosition(View parent, int x, int y) {
        if (parent instanceof ViewGroup) {
            ViewGroup vg = (ViewGroup) parent;
            for (int i = vg.getChildCount() - 1; i >= 0; i--) {
                View child = vg.getChildAt(i);
                if (child.getVisibility() == View.VISIBLE && isViewContains(child, x, y)) {
                    View found = findViewAtPosition(child, x, y);
                    if (found != null) return found;
                }
            }
        }
        if (isViewContains(parent, x, y) && (parent.isClickable() || parent instanceof android.widget.TextView)) {
            return parent;
        }
        return null;
    }

    private boolean isViewContains(View view, int rx, int ry) {
        int[] l = new int[2];
        view.getLocationOnScreen(l);
        int x = l[0];
        int y = l[1];
        int w = view.getWidth();
        int h = view.getHeight();
        return rx >= x && rx <= x + w && ry >= y && ry <= y + h;
    }

    @Override
    protected void onDestroy() {
        if (tts != null) {
            tts.stop();
            tts.shutdown();
        }
        super.onDestroy();
    }

    @Override
    public void finish() {
        super.finish();
        overridePendingTransition(0, 0); // Disable exit animation
    }

    protected void setupBottomNav(int selectedItemId) {
        BottomNavigationView bottomNav = findViewById(R.id.bottom_nav);
        if (bottomNav != null) {
            bottomNav.setSelectedItemId(selectedItemId);
            bottomNav.setOnItemSelectedListener(item -> {
                int itemId = item.getItemId();
                if (itemId == selectedItemId) return true;

                Intent intent = null;
                if (itemId == R.id.nav_home) {
                    intent = new Intent(this, MainActivity.class);
                } else if (itemId == R.id.nav_schedule) {
                    intent = new Intent(this, ScheduleActivity.class);
                } else if (itemId == R.id.nav_alarm) {
                    intent = new Intent(this, AlarmActivity.class);
                } else if (itemId == R.id.nav_route) {
                    intent = new Intent(this, RouteNotesActivity.class);
                } else if (itemId == R.id.nav_profile) {
                    intent = new Intent(this, ProfileActivity.class);
                }

                if (intent != null) {
                    // Mencegah pembuatan activity yang bertumpuk-tumpuk
                    intent.setFlags(Intent.FLAG_ACTIVITY_REORDER_TO_FRONT);
                    startActivity(intent);
                    // Hilangkan animasi bawaan sistem agar terlihat seperti pindah tab
                    overridePendingTransition(0, 0);
                }
                return false;
            });
        }
    }
}
