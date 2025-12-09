package com.example.herway3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class AdminBookingAdapter extends RecyclerView.Adapter<AdminBookingAdapter.BookingViewHolder> {

    public interface OnBookingClickListener {
        void onBookingClick(AdminBooking booking);
    }

    private List<AdminBooking> bookings;
    private OnBookingClickListener listener;

    public AdminBookingAdapter(List<AdminBooking> bookings, OnBookingClickListener listener) {
        this.bookings = bookings;
        this.listener = listener;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_admin_booking, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        AdminBooking booking = bookings.get(position);
        holder.bind(booking, listener);
    }

    @Override
    public int getItemCount() {
        return bookings.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        TextView tvDestination, tvDate, tvStatus, tvUserStatus, tvDriverStatus;
        ImageView ivUserStatus, ivDriverStatus;

        BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            tvUserStatus = itemView.findViewById(R.id.tvUserStatus);
            tvDriverStatus = itemView.findViewById(R.id.tvDriverStatus);
            ivUserStatus = itemView.findViewById(R.id.ivUserStatus);
            ivDriverStatus = itemView.findViewById(R.id.ivDriverStatus);
        }

        void bind(AdminBooking booking, OnBookingClickListener listener) {
            tvDestination.setText(booking.getDestination() != null ? booking.getDestination() : "No destination");
            tvDate.setText(booking.getDate() != null ? booking.getDate() : "No date");
            tvStatus.setText("Status: " + (booking.getStatus() != null ? booking.getStatus() : "unknown"));

            if (booking.isUserAccepted()) {
                tvUserStatus.setText("User Accepted");
                ivUserStatus.setImageResource(R.drawable.ic_check);
            } else {
                tvUserStatus.setText("User Pending");
                ivUserStatus.setImageResource(R.drawable.ic_pending);
            }

            if (booking.isDriverAccepted()) {
                tvDriverStatus.setText("Driver Accepted");
                ivDriverStatus.setImageResource(R.drawable.ic_check);
            } else {
                tvDriverStatus.setText("Driver Pending");
                ivDriverStatus.setImageResource(R.drawable.ic_pending);
            }

            itemView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookingClick(booking);
                }
            });
        }
    }
}

