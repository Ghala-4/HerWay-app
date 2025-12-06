package com.example.herway3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class DriverAdapter extends RecyclerView.Adapter<DriverAdapter.DriverViewHolder> {

    private List<SelectDriverActivity.Driver> driversList;
    private OnDriverClickListener listener;

    public interface OnDriverClickListener {
        void onDriverClick(SelectDriverActivity.Driver driver);
    }

    public DriverAdapter(List<SelectDriverActivity.Driver> driversList, OnDriverClickListener listener) {
        this.driversList = driversList;
        this.listener = listener;
    }

    @NonNull
    @Override
    public DriverViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_driver_card, parent, false);
        return new DriverViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DriverViewHolder holder, int position) {
        SelectDriverActivity.Driver driver = driversList.get(position);
        holder.bind(driver, listener);
    }

    @Override
    public int getItemCount() {
        return driversList.size();
    }

    static class DriverViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDriverName;
        private TextView tvCarModel;
        private TextView tvArea;
        private CardView cardView;

        public DriverViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDriverName = itemView.findViewById(R.id.tvDriverName);
            tvCarModel = itemView.findViewById(R.id.tvCarModel);
            tvArea = itemView.findViewById(R.id.tvArea);
            cardView = itemView.findViewById(R.id.cardView);
        }

        public void bind(SelectDriverActivity.Driver driver, OnDriverClickListener listener) {
            tvDriverName.setText(driver.getName());
            tvCarModel.setText("🚗 " + driver.getCarModel());
            tvArea.setText("📍 " + driver.getArea());

            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onDriverClick(driver);
                }
            });
        }
    }
}

