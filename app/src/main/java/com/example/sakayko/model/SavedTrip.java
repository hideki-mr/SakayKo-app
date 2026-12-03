package com.example.sakayko.model;

import java.io.Serializable;

public class SavedTrip implements Serializable {
    private String tripId;
    private String tripName;
    private String origin;
    private String destination;
    private String routeName;
    private String signboard;
    private String steps;
    private boolean transferRequired;
    private String transferInstructions;
    private String notes;
    private long timestamp;

    public SavedTrip() {
        // Required for Firebase Realtime Database
    }

    public SavedTrip(String tripId, String tripName, String origin, String destination,
                     String routeName, String signboard, String steps,
                     boolean transferRequired, String transferInstructions, String notes, long timestamp) {
        this.tripId = tripId;
        this.tripName = tripName;
        this.origin = origin;
        this.destination = destination;
        this.routeName = routeName;
        this.signboard = signboard;
        this.steps = steps;
        this.transferRequired = transferRequired;
        this.transferInstructions = transferInstructions;
        this.notes = notes;
        this.timestamp = timestamp;
    }

    public String getTripId() { return tripId; }
    public void setTripId(String tripId) { this.tripId = tripId; }

    public String getTripName() { return tripName; }
    public void setTripName(String tripName) { this.tripName = tripName; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getSignboard() { return signboard; }
    public void setSignboard(String signboard) { this.signboard = signboard; }

    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }

    public boolean isTransferRequired() { return transferRequired; }
    public void setTransferRequired(boolean transferRequired) { this.transferRequired = transferRequired; }

    public String getTransferInstructions() { return transferInstructions; }
    public void setTransferInstructions(String transferInstructions) { this.transferInstructions = transferInstructions; }

    public String getNotes() { return notes; }
    public void setNotes(String notes) { this.notes = notes; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
}
