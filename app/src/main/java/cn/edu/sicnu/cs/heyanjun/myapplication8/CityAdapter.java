package cn.edu.sicnu.cs.heyanjun.myapplication8;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.Filter;
import android.widget.Filterable;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.ArrayList;
import java.util.List;

/**
 * 城市列表适配器，支持按城市名称 / 城市编码过滤。
 */
public class CityAdapter extends RecyclerView.Adapter<CityAdapter.ViewHolder> implements Filterable {

    public interface OnCityClickListener {
        void onCityClick(City city);
    }

    private final List<City> fullData;
    private final List<City> filteredData;
    private final OnCityClickListener listener;
    private final Filter filter;

    public CityAdapter(List<City> data, OnCityClickListener listener) {
        this.fullData = data == null ? new ArrayList<>() : new ArrayList<>(data);
        this.filteredData = new ArrayList<>(this.fullData);
        this.listener = listener;
        this.filter = new CityFilter();
    }

    @NonNull
    @Override
    public ViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_city, parent, false);
        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull ViewHolder holder, int position) {
        City city = filteredData.get(position);
        holder.tvName.setText(city.getCityName());
        holder.tvCode.setText(city.getCityCode());
        holder.itemView.setOnClickListener(v -> {
            if (listener != null) {
                listener.onCityClick(city);
            }
        });
    }

    @Override
    public int getItemCount() {
        return filteredData.size();
    }

    @Override
    public Filter getFilter() {
        return filter;
    }

    static class ViewHolder extends RecyclerView.ViewHolder {
        final TextView tvName;
        final TextView tvCode;

        ViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tv_city_name);
            tvCode = itemView.findViewById(R.id.tv_city_code);
        }
    }

    private class CityFilter extends Filter {
        @Override
        protected FilterResults performFiltering(CharSequence constraint) {
            List<City> result;
            if (constraint == null || constraint.length() == 0) {
                result = new ArrayList<>(fullData);
            } else {
                String key = constraint.toString().toLowerCase().trim();
                result = new ArrayList<>();
                for (City city : fullData) {
                    String name = city.getCityName() == null ? "" : city.getCityName().toLowerCase();
                    String code = city.getCityCode() == null ? "" : city.getCityCode();
                    if (name.contains(key) || code.contains(key)) {
                        result.add(city);
                    }
                }
            }
            FilterResults results = new FilterResults();
            results.values = result;
            results.count = result.size();
            return results;
        }

        @Override
        protected void publishResults(CharSequence constraint, FilterResults results) {
            filteredData.clear();
            if (results.values != null) {
                @SuppressWarnings("unchecked")
                List<City> list = (List<City>) results.values;
                filteredData.addAll(list);
            }
            notifyDataSetChanged();
        }
    }
}
