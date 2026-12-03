package com.example.sakayko.model;

import java.io.Serializable;

public class Route implements Serializable {
    private String id;
    private String routeName;
    private String signboard;
    private String origin;
    private String destination;
    private String boardingPoint;
    private String dropOffPoint;
    private String steps;
    private boolean transferRequired;
    private String transferInstructions;

    public Route() {
        // Required for serialization / Firebase
    }

    public Route(String id, String routeName, String signboard, String origin, String destination,
                 String boardingPoint, String dropOffPoint, String steps,
                 boolean transferRequired, String transferInstructions) {
        this.id = id;
        this.routeName = routeName;
        this.signboard = signboard;
        this.origin = origin;
        this.destination = destination;
        this.boardingPoint = boardingPoint;
        this.dropOffPoint = dropOffPoint;
        this.steps = steps;
        this.transferRequired = transferRequired;
        this.transferInstructions = transferInstructions;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getRouteName() { return routeName; }
    public void setRouteName(String routeName) { this.routeName = routeName; }

    public String getSignboard() { return signboard; }
    public void setSignboard(String signboard) { this.signboard = signboard; }

    public String getOrigin() { return origin; }
    public void setOrigin(String origin) { this.origin = origin; }

    public String getDestination() { return destination; }
    public void setDestination(String destination) { this.destination = destination; }

    public String getBoardingPoint() { return boardingPoint; }
    public void setBoardingPoint(String boardingPoint) { this.boardingPoint = boardingPoint; }

    public String getDropOffPoint() { return dropOffPoint; }
    public void setDropOffPoint(String dropOffPoint) { this.dropOffPoint = dropOffPoint; }

    public String getSteps() { return steps; }
    public void setSteps(String steps) { this.steps = steps; }

    public boolean isTransferRequired() { return transferRequired; }
    public void setTransferRequired(boolean transferRequired) { this.transferRequired = transferRequired; }

    public String getTransferInstructions() { return transferInstructions; }
    public void setTransferInstructions(String transferInstructions) { this.transferInstructions = transferInstructions; }
}
