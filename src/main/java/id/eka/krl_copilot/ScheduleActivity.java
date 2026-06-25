package id.eka.krl_copilot;

import android.os.Bundle;
import android.view.View;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Spinner;
import androidx.appcompat.widget.Toolbar;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import androidx.swiperefreshlayout.widget.SwipeRefreshLayout;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.List;
import java.util.Locale;

public class ScheduleActivity extends BaseActivity {

    private RecyclerView rvSchedule;
    private ScheduleAdapter adapter;
    private List<ScheduleModel> scheduleList;
    private SwipeRefreshLayout swipeRefresh;
    private String currentStation = "Manggarai";

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_schedule);

        Toolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("Jadwal Kereta");
        }
        toolbar.setNavigationOnClickListener(v -> finish());

        rvSchedule = findViewById(R.id.rv_schedule);
        rvSchedule.setLayoutManager(new LinearLayoutManager(this));
        
        swipeRefresh = findViewById(R.id.swipe_refresh_schedule);
        swipeRefresh.setOnRefreshListener(() -> updateSchedule(currentStation));

        Spinner spinnerStation = findViewById(R.id.spinner_schedule_station);

        // Include all stations per user request
        String[] stations = new String[]{
            "Jakarta Kota", "Jayakarta", "Mangga Besar", "Sawah Besar", "Juanda", "Gondangdia", 
            "Cikini", "Manggarai", "Tebet", "Cawang", "Duren Kalibata", "Pasar Minggu Baru", 
            "Pasar Minggu", "Tanjung Barat", "Lenteng Agung", "Universitas Pancasila", 
            "Universitas Indonesia", "Pondok Cina", "Depok Baru", "Depok", "Citayam", 
            "Bojong Gede", "Cilebut", "Bogor", "Rajawali", "Kemayoran", "Pasar Senen", 
            "Gang Sentiong", "Kramat", "Pondok Jati", "Jatinegara", "Klender", "Buaran", 
            "Klender Baru", "Cakung", "Kranji", "Bekasi", "Bekasi Timur", "Tambun", 
            "Cibitung", "Cikarang", "Tanah Abang", "Palmerah", "Kebayoran", "Pondok Ranji", 
            "Jurang Mangu", "Sudimara", "Rawa Buntu", "Serpong", "Cisauk", "Cicayur", 
            "Parung Panjang", "Cilejit", "Daru", "Tenjo", "Tigaraksa", "Cikoya", "Maja", 
            "Citeras", "Rangkasbitung"
        };
        java.util.Arrays.sort(stations);

        ArrayAdapter<String> stationAdapter = new ArrayAdapter<>(this, android.R.layout.simple_spinner_dropdown_item, stations);
        spinnerStation.setAdapter(stationAdapter);

        scheduleList = new ArrayList<>();
        adapter = new ScheduleAdapter(scheduleList);
        rvSchedule.setAdapter(adapter);

        spinnerStation.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() {
            @Override
            public void onItemSelected(AdapterView<?> parent, View view, int position, long id) {
                currentStation = stations[position];
                updateSchedule(currentStation);
            }
            @Override
            public void onNothingSelected(AdapterView<?> parent) {}
        });

        // Set default selection
        int defaultPos = java.util.Arrays.binarySearch(stations, "Manggarai");
        if (defaultPos >= 0) spinnerStation.setSelection(defaultPos);
        
        setupBottomNav(R.id.nav_schedule);
    }

    private void updateSchedule(String stationName) {
        scheduleList.clear();
        Calendar cal = Calendar.getInstance();
        SimpleDateFormat sdf = new SimpleDateFormat("HH:mm", Locale.getDefault());

        int offset = Math.abs(stationName.hashCode()) % 15;

        // Tentukan Line berdasarkan stasiun
        boolean isRed = false, isBlue = false, isGreen = false;
        
        String lower = stationName.toLowerCase();
        if (lower.contains("kota") || lower.contains("mangga") || lower.contains("sawah") || lower.contains("juanda") || lower.contains("gondang") || lower.contains("cikini") || lower.contains("manggarai") || lower.contains("tebet") || lower.contains("cawang") || lower.contains("kalibata") || lower.contains("minggu") || lower.contains("tanjung") || lower.contains("lenteng") || lower.contains("pancasila") || lower.contains("indonesia") || lower.contains("cina") || lower.contains("depok") || lower.contains("citayam") || lower.contains("bojong") || lower.contains("cilebut") || lower.contains("bogor")) {
            isRed = true;
        }
        if (lower.contains("manggarai") || lower.contains("rajawali") || lower.contains("kemayoran") || lower.contains("senen") || lower.contains("sentiong") || lower.contains("kramat") || lower.contains("jati") || lower.contains("jatinegara") || lower.contains("klender") || lower.contains("buaran") || lower.contains("cakung") || lower.contains("kranji") || lower.contains("bekasi") || lower.contains("tambun") || lower.contains("cibitung") || lower.contains("cikarang") || lower.contains("angke")) {
            isBlue = true;
        }
        if (lower.contains("tanah") || lower.contains("palmerah") || lower.contains("kebayoran") || lower.contains("ranji") || lower.contains("mangu") || lower.contains("sudimara") || lower.contains("rawa") || lower.contains("serpong") || lower.contains("cisauk") || lower.contains("cicayur") || lower.contains("panjang") || lower.contains("cilejit") || lower.contains("daru") || lower.contains("tenjo") || lower.contains("tigaraksa") || lower.contains("cikoya") || lower.contains("maja") || lower.contains("citeras") || lower.contains("rangkas")) {
            isGreen = true;
        }

        int sfBase = 8 + ((offset % 3) * 2);
        // Generate schedule based on line
        if (isRed) {
            cal.add(Calendar.MINUTE, 2 + offset);
            scheduleList.add(new ScheduleModel("Bogor", sdf.format(cal.getTime()), "", sfBase + " Gerbong (SF" + sfBase + ")", false));
            cal.add(Calendar.MINUTE, 8 + offset);
            int sf2 = 8 + (((offset+1) % 3) * 2);
            scheduleList.add(new ScheduleModel("Jakarta Kota", sdf.format(cal.getTime()), "", sf2 + " Gerbong (SF" + sf2 + ")", false));
            cal.add(Calendar.MINUTE, 15);
            int sf3 = 8 + (((offset+2) % 3) * 2);
            scheduleList.add(new ScheduleModel("Depok", sdf.format(cal.getTime()), "", sf3 + " Gerbong (SF" + sf3 + ")", false));
        }

        if (isBlue) {
            cal.add(Calendar.MINUTE, 5 + offset);
            scheduleList.add(new ScheduleModel("Cikarang", sdf.format(cal.getTime()), "", sfBase + " Gerbong (SF" + sfBase + ")", false));
            cal.add(Calendar.MINUTE, 10 + (offset/2));
            int sf2 = 8 + (((offset+1) % 3) * 2);
            scheduleList.add(new ScheduleModel("Bekasi", sdf.format(cal.getTime()), "", sf2 + " Gerbong (SF" + sf2 + ")", false));
            cal.add(Calendar.MINUTE, 25);
            int sf3 = 8 + (((offset+2) % 3) * 2);
            scheduleList.add(new ScheduleModel("Angke", sdf.format(cal.getTime()), "", sf3 + " Gerbong (SF" + sf3 + ")", false));
        }

        if (isGreen) {
            cal.add(Calendar.MINUTE, 4 + offset);
            scheduleList.add(new ScheduleModel("Rangkasbitung", sdf.format(cal.getTime()), "", sfBase + " Gerbong (SF" + sfBase + ")", false));
            cal.add(Calendar.MINUTE, 12 + offset);
            int sf2 = 8 + (((offset+1) % 3) * 2);
            scheduleList.add(new ScheduleModel("Tanah Abang", sdf.format(cal.getTime()), "", sf2 + " Gerbong (SF" + sf2 + ")", false));
            cal.add(Calendar.MINUTE, 20);
            int sf3 = 8 + (((offset+2) % 3) * 2);
            scheduleList.add(new ScheduleModel("Serpong", sdf.format(cal.getTime()), "", sf3 + " Gerbong (SF" + sf3 + ")", false));
        }
        
        // Fallback if none matched
        if (!isRed && !isBlue && !isGreen) {
            cal.add(Calendar.MINUTE, 5);
            scheduleList.add(new ScheduleModel("Jakarta Kota", sdf.format(cal.getTime()), "", sfBase + " Gerbong (SF" + sfBase + ")", false));
        }

        adapter.notifyDataSetChanged();
        swipeRefresh.setRefreshing(false);
    }
}
