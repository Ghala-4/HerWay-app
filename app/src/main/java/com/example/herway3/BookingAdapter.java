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
            try {
                tvDestination = itemView.findViewById(R.id.tvDestination);
                tvDate = itemView.findViewById(R.id.tvDate);
                tvStatus = itemView.findViewById(R.id.tvStatus);
                cardView = itemView.findViewById(R.id.cardView);
                
                if (tvDestination == null || tvDate == null || tvStatus == null || cardView == null) {
                    throw new IllegalStateException("Required views not found in layout");
                }
            } catch (Exception e) {
                e.printStackTrace();
                throw new RuntimeException("Error initializing BookingViewHolder: " + e.getMessage(), e);
            }
        }

        public void bind(DriverRequestsActivity.Booking booking, OnBookingClickListener listener, String userType) {
            try {
                if (booking == null) {
                    return;
                }
                
                String destination = booking.getDestination();
                if (tvDestination != null) {
                    if (destination != null && !destination.isEmpty()) {
                        tvDestination.setText("📍 " + destination);
                    } else {
                        tvDestination.setText("📍 No destination");
                    }
                }
                
                String date = booking.getDate();
                if (tvDate != null) {
                    if (date != null && !date.isEmpty()) {
                        tvDate.setText("📅 " + date);
                    } else {
                        tvDate.setText("📅 No date");
                    }
                }
                
                String statusText = "";
                String status = booking.getStatus();
                if (status != null) {
                    if (status.equals("pending_driver")) {
                        statusText = userType.equals("driver") ? "⏳ Waiting for your approval" : "⏳ Waiting for driver";
                    } else if (status.equals("pending_user")) {
                        // عندما يكون status = "pending_user"، يعني السائق قبل والآن في انتظار موافقة المستخدم
                        if (userType.equals("user")) {
                            statusText = "✅ Driver accepted";
                        } else {
                            statusText = "✅ Driver accepted";
                        }
                    } else if (status.equals("accepted")) {
                        statusText = "✅ Contract Confirmed";
                    } else if (status.equals("rejected")) {
                        statusText = "❌ Rejected";
                    } else if (status.equals("completed")) {
                        statusText = "✅ Completed";
                    } else {
                        statusText = "❓ " + status;
                    }
                } else {
                    statusText = "❓ Unknown";
                }
                
                if (tvStatus != null) {
                    tvStatus.setText(statusText);
                }

                if (cardView != null && listener != null) {
                    cardView.setOnClickListener(v -> {
                        try {
                            listener.onBookingClick(booking);
                        } catch (Exception e) {
                            e.printStackTrace();
                        }
                    });
                }
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}

