package com.example.herway3;

public class AdminBooking {
    private String bookingId;
    private String destination;
    private String date;
    private String status;
    private boolean driverAccepted;
    private boolean userAccepted;

    public AdminBooking(String bookingId, String destination, String date, String status,
                        boolean driverAccepted, boolean userAccepted) {
        this.bookingId = bookingId;
        this.destination = destination;
        this.date = date;
        this.status = status;
        this.driverAccepted = driverAccepted;
        this.userAccepted = userAccepted;
    }

    public String getBookingId() {
        return bookingId;
    }

    public String getDestination() {
        return destination;
    }

    public String getDate() {
        return date;
    }

    public String getStatus() {
        return status;
    }

    public boolean isDriverAccepted() {
        return driverAccepted;
    }

    public boolean isUserAccepted() {
        return userAccepted;
    }
}

