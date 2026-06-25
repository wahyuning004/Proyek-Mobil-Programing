package id.eka.krl_copilot;

public class ScheduleModel {
    public String destination;
    public String time;
    public String status;
    public String position;
    public boolean isWarning;

    public ScheduleModel(String destination, String time, String status, String position, boolean isWarning) {
        this.destination = destination;
        this.time = time;
        this.status = status;
        this.position = position;
        this.isWarning = isWarning;
    }
}
