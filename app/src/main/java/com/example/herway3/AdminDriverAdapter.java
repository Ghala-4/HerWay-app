package com.example.herway3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageButton;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminDriverAdapter extends RecyclerView.Adapter<AdminDriverAdapter.DriverViewHolder> {

    public interface OnDriverActionListener {
        void onDelete(AdminDriver driver);
        void onEdit(AdminDriver driver);
    }

    private List<AdminDriver> drivers;
    private OnDriverActionListener actionListener;

    public AdminDriverAdapter(List<AdminDriver> drivers, OnDriverActionListener actionListener) {
        this.drivers = drivers;
        this.actionListener = actionListener;
    }

    @NonNull
    @Override
    public DriverViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_driver, parent, false);
        return new DriverViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull DriverViewHolder holder, int position) {
        AdminDriver driver = drivers.get(position);
        holder.bind(driver, actionListener);
    }

    @Override
    public int getItemCount() {
        return drivers.size();
    }

    static class DriverViewHolder extends RecyclerView.ViewHolder {
        TextView tvName, tvCar, tvPassengers, tvArea, tvPhone;
        ImageButton btnDelete, btnEdit;

        DriverViewHolder(@NonNull View itemView) {
            super(itemView);
            tvName = itemView.findViewById(R.id.tvName);
            tvCar = itemView.findViewById(R.id.tvCar);
            tvPassengers = itemView.findViewById(R.id.tvPassengers);
            tvArea = itemView.findViewById(R.id.tvArea);
            tvPhone = itemView.findViewById(R.id.tvPhone);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnEdit = itemView.findViewById(R.id.btnEdit);
        }

        void bind(AdminDriver driver, OnDriverActionListener actionListener) {
            tvName.setText(driver.getName() != null ? driver.getName() : "N/A");
            tvCar.setText("Car Model: " + (driver.getCarModel() != null ? driver.getCarModel() : "N/A"));
            tvPassengers.setText("Passengers: " + driver.getPassengers());
            tvArea.setText("Area: " + (driver.getArea() != null ? driver.getArea() : "N/A"));
            tvPhone.setText("Phone: " + (driver.getPhone() != null ? driver.getPhone() : "N/A"));

            btnDelete.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onDelete(driver);
            });

            btnEdit.setOnClickListener(v -> {
                if (actionListener != null) actionListener.onEdit(driver);
            });
        }
    }
}

