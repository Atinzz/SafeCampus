package com.example.safecampus;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class IncidentAdapter extends RecyclerView.Adapter<IncidentAdapter.VH> {

    private List<Incident> data;

    public IncidentAdapter(List<Incident> data) {
        this.data = data;
    }

    public void setData(List<Incident> newData) {
        this.data = newData;
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public VH onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View v = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_incident, parent, false);
        return new VH(v);
    }

    @Override
    public void onBindViewHolder(@NonNull VH h, int position) {
        Incident item = data.get(position);

        String title = item.description;
        if (title.length() > 35) title = title.substring(0, 35) + "...";
        h.tvTitle.setText(title);

        h.tvMeta.setText(item.datetime + "  by " + item.reportedBy);

        String icon = "📌";
        if ("Accident".equalsIgnoreCase(item.type)) icon = "⚠️";
        else if ("Crime".equalsIgnoreCase(item.type)) icon = "👮";
        else if ("Damage".equalsIgnoreCase(item.type)) icon = "🛠️";
        h.tvIcon.setText(icon);
    }

    @Override
    public int getItemCount() {
        return data == null ? 0 : data.size();
    }

    static class VH extends RecyclerView.ViewHolder {
        TextView tvIcon, tvTitle, tvMeta;

        VH(@NonNull View itemView) {
            super(itemView);
            tvIcon = itemView.findViewById(R.id.tvIcon);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            tvMeta = itemView.findViewById(R.id.tvMeta);
        }
    }
}
