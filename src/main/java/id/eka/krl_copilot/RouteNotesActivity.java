package id.eka.krl_copilot;

import android.location.Location;
import android.os.Bundle;
import android.view.View;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.widget.Toolbar;

import java.util.HashMap;
import java.util.Map;

public class RouteNotesActivity extends BaseActivity {

    private Spinner spinnerOrigin, spinnerDest;
    private Button btnCalculate;
    private LinearLayout layoutResult;
    private TextView tvDist, tvTime, tvPrice;

    // All stations with coordinates - full 3 lines
    private final Map<String, double[]> stationCoords = new HashMap<String, double[]>() {{
        // Red Line
        put("Jakarta Kota", new double[]{-6.1376, 106.8146});
        put("Gambir", new double[]{-6.1764, 106.8325});
        put("Juanda", new double[]{-6.1665, 106.8310});
        put("Gondangdia", new double[]{-6.1865, 106.8333});
        put("Cikini", new double[]{-6.1948, 106.8395});
        put("Manggarai", new double[]{-6.2099, 106.8502});
        put("Tebet", new double[]{-6.2263, 106.8581});
        put("Cawang", new double[]{-6.2414, 106.8671});
        put("Duren Kalibata", new double[]{-6.2618, 106.8549});
        put("Pasar Minggu Baru", new double[]{-6.2795, 106.8483});
        put("Pasar Minggu", new double[]{-6.2842, 106.8443});
        put("Tanjung Barat", new double[]{-6.3185, 106.8397});
        put("Lenteng Agung", new double[]{-6.3368, 106.8380});
        put("UI", new double[]{-6.3617, 106.8329});
        put("Pondok Cina", new double[]{-6.3793, 106.8308});
        put("Depok Baru", new double[]{-6.3857, 106.8200});
        put("Depok", new double[]{-6.3912, 106.8188});
        put("Citayam", new double[]{-6.4361, 106.8167});
        put("Bogor", new double[]{-6.5950, 106.7881});
        // Blue Line
        put("Rajawali", new double[]{-6.1352, 106.8362});
        put("Kemayoran", new double[]{-6.1570, 106.8536});
        put("Pasar Senen", new double[]{-6.1774, 106.8461});
        put("Gang Sentiong", new double[]{-6.1869, 106.8535});
        put("Kramat", new double[]{-6.1944, 106.8600});
        put("Pondok Jati", new double[]{-6.2039, 106.8663});
        put("Jatinegara", new double[]{-6.2150, 106.8687});
        put("Klender", new double[]{-6.2236, 106.8910});
        put("Buaran", new double[]{-6.2258, 106.9078});
        put("Klender Baru", new double[]{-6.2275, 106.9243});
        put("Cakung", new double[]{-6.2288, 106.9464});
        put("Kranji", new double[]{-6.2305, 106.9749});
        put("Bekasi", new double[]{-6.2361, 106.9994});
        put("Bekasi Timur", new double[]{-6.2429, 107.0208});
        put("Tambun", new double[]{-6.2476, 107.0680});
        put("Cikarang", new double[]{-6.2559, 107.1448});
        // Green Line
        put("Tanah Abang", new double[]{-6.1855, 106.8105});
        put("Palmerah", new double[]{-6.2074, 106.7971});
        put("Kebayoran", new double[]{-6.2362, 106.7820});
        put("Pondok Ranji", new double[]{-6.2684, 106.7452});
        put("Jurang Mangu", new double[]{-6.2907, 106.7283});
        put("Sudimara", new double[]{-6.3066, 106.7142});
        put("Rawa Buntu", new double[]{-6.3157, 106.6849});
        put("Serpong", new double[]{-6.3214, 106.6661});
        put("Cisauk", new double[]{-6.3284, 106.6334});
        put("Cicayur", new double[]{-6.3354, 106.6104});
        put("Parungpanjang", new double[]{-6.3456, 106.5683});
        put("Tenjo", new double[]{-6.3524, 106.4219});
        put("Daru", new double[]{-6.3524, 106.3619});
        put("Maja", new double[]{-6.3524, 106.2919});
        put("Rangkasbitung", new double[]{-6.3524, 106.2519});
    }};
    private String[] stationNames;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_route_notes);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        getSupportActionBar().setDisplayShowTitleEnabled(false);
        toolbar.setNavigationOnClickListener(v -> finish());

        stationNames = stationCoords.keySet().toArray(new String[0]);
        java.util.Arrays.sort(stationNames);

        spinnerOrigin = findViewById(R.id.spinner_origin);
        spinnerDest = findViewById(R.id.spinner_dest);
        btnCalculate = findViewById(R.id.btn_calculate);
        layoutResult = findViewById(R.id.layout_result);
        tvDist = findViewById(R.id.tv_result_dist);
        tvTime = findViewById(R.id.tv_result_time);
        tvPrice = findViewById(R.id.tv_result_price);

        ArrayAdapter<String> adapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, stationNames);
        spinnerOrigin.setAdapter(adapter);
        spinnerDest.setAdapter(adapter);

        btnCalculate.setOnClickListener(v -> calculate());
        setupBottomNav(R.id.nav_route);
    }

    private void calculate() {
        String origin = spinnerOrigin.getSelectedItem().toString();
        String dest = spinnerDest.getSelectedItem().toString();

        if (origin.equals(dest)) {
            Toast.makeText(this, "Stasiun awal dan tujuan sama!", Toast.LENGTH_SHORT).show();
            return;
        }

        double[] c1 = stationCoords.get(origin);
        double[] c2 = stationCoords.get(dest);
        if (c1 == null || c2 == null) return;

        Location loc1 = new Location("");
        loc1.setLatitude(c1[0]); loc1.setLongitude(c1[1]);
        Location loc2 = new Location("");
        loc2.setLatitude(c2[0]); loc2.setLongitude(c2[1]);

        float distMeters = loc1.distanceTo(loc2);
        float distKm = distMeters / 1000f;
        // Average KRL speed ~60 km/h + 1.5 min per station stop, rough estimate
        int minutes = (int) (distKm / 60f * 60f) + 10;

        int price = 3000;
        if (distKm > 10) {
            int extraDist = (int) Math.ceil(distKm - 10);
            price += ((extraDist / 10) + 1) * 1000;
        }

        tvDist.setText(String.format("%.1f km", distKm));
        tvTime.setText("~" + minutes + " menit");
        tvPrice.setText("Rp " + String.format("%,d", price).replace(',', '.'));
        layoutResult.setVisibility(View.VISIBLE);
    }
}
