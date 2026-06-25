package id.eka.krl_copilot;

import android.content.Context;
import java.io.File;
import java.io.FileOutputStream;
import java.text.SimpleDateFormat;
import java.util.Date;
import java.util.Locale;

public class HistoryHelper {
    public static void saveHistory(Context context, String action, String station) {
        File routeDir = new File(context.getFilesDir(), "routes");
        if (!routeDir.exists()) routeDir.mkdirs();

        String timestamp = new SimpleDateFormat("yyyyMMdd_HHmmss", Locale.getDefault()).format(new Date());
        String filename = "Route_" + timestamp + ".txt";
        File file = new File(routeDir, filename);

        String text = action + " di Stasiun " + station;

        try (FileOutputStream fos = new FileOutputStream(file)) {
            fos.write(text.getBytes());
        } catch (Exception e) {
            e.printStackTrace();
        }
    }
}
