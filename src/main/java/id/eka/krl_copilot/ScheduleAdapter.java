package id.eka.krl_copilot;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;
import java.util.List;
import android.graphics.Color;

public class ScheduleAdapter extends RecyclerView.Adapter<ScheduleAdapter.ViewHolder> {

    private List<ScheduleModel> scheduleList;

    public ScheduleAdapter(List<ScheduleModel> scheduleList) {
        this.scheduleList = scheduleList;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext()).inflate(R.layout.item_schedule, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        ScheduleModel item = scheduleList.get(position);
        holder.tvDest.setText("Tujuan: " + item.destination);
        holder.tvTime.setText("Waktu: " + item.time);
        holder.tvStatus.setText(item.status);
        holder.tvPosition.setText(item.position);

        if (item.isWarning) {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#E53935")); // Red
        } else {
            holder.tvStatus.setBackgroundColor(Color.parseColor("#43A047")); // Green
        }
    }

    @Override
    public int getItemCount() {
        return scheduleList.size();
    }

    public static class ViewHolder extends RecyclerView.ViewHolder {
        TextView tvDest, tvTime, tvStatus, tvPosition;

        public ViewHolder(View itemView) {
            super(itemView);
            tvDest = itemView.findViewById(R.id.tv_schedule_dest);
            tvTime = itemView.findViewById(R.id.tv_schedule_time);
            tvStatus = itemView.findViewById(R.id.tv_schedule_status);
            tvPosition = itemView.findViewById(R.id.tv_schedule_position);
        }
    }
}
