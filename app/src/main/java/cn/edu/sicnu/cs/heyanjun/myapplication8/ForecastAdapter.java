package cn.edu.sicnu.cs.heyanjun.myapplication8;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

/**
 * 未来天气预报列表适配器。
 */
public class ForecastAdapter extends RecyclerView.Adapter<ForecastAdapter.ViewHolder> {

    private final List<WeatherResponse.Forecast> data;

    public ForecastAdapter(List<WeatherResponse.Forecast> data) {
        this.data = data;
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_forecast, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        WeatherResponse.Forecast forecast = data.get(position);
        holder.tvWeek.setText(safe(forecast.getWeek()));
        holder.tvDate.setText(safe(forecast.getYmd()));
        holder.ivIcon.setImageResource(WeatherIconUtil.getIconResId(forecast.getType()));
        holder.tvType.setText(safe(forecast.getType()));
        holder.tvHigh.setText(safe(forecast.getHigh()));
        holder.tvLow.setText(safe(forecast.getLow()));
        String wind = (safe(forecast.getFx()) + " " + safe(forecast.getFl())).trim();
        holder.tvWind.setText(wind);
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    private static String safe(String value) {
        return value == null ? "" : value;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvWeek;
        final TextView tvDate;
        final ImageView ivIcon;
        final TextView tvType;
        final TextView tvHigh;
        final TextView tvLow;
        final TextView tvWind;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvWeek = itemView.findViewById(R.id.tv_forecast_week);
            tvDate = itemView.findViewById(R.id.tv_forecast_date);
            ivIcon = itemView.findViewById(R.id.iv_forecast_icon);
            tvType = itemView.findViewById(R.id.tv_forecast_type);
            tvHigh = itemView.findViewById(R.id.tv_forecast_high);
            tvLow = itemView.findViewById(R.id.tv_forecast_low);
            tvWind = itemView.findViewById(R.id.tv_forecast_wind);
        }
    }
}
