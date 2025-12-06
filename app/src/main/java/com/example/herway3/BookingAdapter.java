package com.example.herway3;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.cardview.widget.CardView;
import androidx.recyclerview.widget.RecyclerView;

import java.util.List;

public class BookingAdapter extends RecyclerView.Adapter<BookingAdapter.BookingViewHolder> {

    private List<DriverRequestsActivity.Booking> bookingsList;
    private OnBookingClickListener listener;
    private String userType; // "driver" or "user"

    public interface OnBookingClickListener {
        void onBookingClick(DriverRequestsActivity.Booking booking);
    }

    public BookingAdapter(List<DriverRequestsActivity.Booking> bookingsList, OnBookingClickListener listener, String userType) {
        this.bookingsList = bookingsList;
        this.listener = listener;
        this.userType = userType;
    }

    @NonNull
    @Override
    public BookingViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_booking_card, parent, false);
        return new BookingViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull BookingViewHolder holder, int position) {
        DriverRequestsActivity.Booking booking = bookingsList.get(position);
        holder.bind(booking, listener, userType);
    }

    @Override
    public int getItemCount() {
        return bookingsList.size();
    }

    static class BookingViewHolder extends RecyclerView.ViewHolder {
        private TextView tvDestination, tvDate, tvStatus;
        private CardView cardView;

        public BookingViewHolder(@NonNull View itemView) {
            super(itemView);
            tvDestination = itemView.findViewById(R.id.tvDestination);
            tvDate = itemView.findViewById(R.id.tvDate);
            tvStatus = itemView.findViewById(R.id.tvStatus);
            cardView = itemView.findViewById(R.id.cardView);
        }

        public void bind(DriverRequestsActivity.Booking booking, OnBookingClickListener listener, String userType) {
            tvDestination.setText("📍 " + booking.getDestination());
            tvDate.setText("📅 " + booking.getDate());
            
            String statusText = "";
            if (booking.getStatus().equals("pending_driver")) {
                statusText = userType.equals("driver") ? "⏳ Waiting for your approval" : "⏳ Waiting for driver";
            } else if (booking.getStatus().equals("pending_user")) {
                statusText = userType.equals("user") ? "⏳ Waiting for your approval" : "✅ Driver accepted";
            } else if (booking.getStatus().equals("accepted")) {
                statusText = "✅ Accepted";
            } else if (booking.getStatus().equals("rejected")) {
                statusText = "❌ Rejected";
            } else if (booking.getStatus().equals("completed")) {
                statusText = "✅ Completed";
            }
            
            tvStatus.setText(statusText);

            cardView.setOnClickListener(v -> {
                if (listener != null) {
                    listener.onBookingClick(booking);
                }
            });
        }
    }
}

