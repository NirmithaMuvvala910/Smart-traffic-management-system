package com.traffic;

public class Models {
    public static class Vehicle {
        private final int id; private final String plateNo, ownerName, vehicleType, phone;
        public Vehicle(int id, String plateNo, String ownerName, String vehicleType, String phone) {
            this.id = id; this.plateNo = plateNo; this.ownerName = ownerName; this.vehicleType = vehicleType; this.phone = phone;
        }
        public int getId() { return id; }
        public String getPlateNo() { return plateNo; }
        public String getOwnerName() { return ownerName; }
        public String getVehicleType() { return vehicleType; }
        public String getPhone() { return phone; }
    }

    public static class Violation {
        private final int id; private final String plateNo, violationType, location, status, violationDate; private final double fineAmount;
        public Violation(int id, String plateNo, String violationType, String location, double fineAmount, String status, String violationDate) {
            this.id = id; this.plateNo = plateNo; this.violationType = violationType; this.location = location;
            this.fineAmount = fineAmount; this.status = status; this.violationDate = violationDate;
        }
        public int getId() { return id; }
        public String getPlateNo() { return plateNo; }
        public String getViolationType() { return violationType; }
        public String getLocation() { return location; }
        public double getFineAmount() { return fineAmount; }
        public String getStatus() { return status; }
        public String getViolationDate() { return violationDate; }
    }

    public static class Junction {
        private final int id; private final String name; private int greenSec, yellowSec, redSec;
        public Junction(int id, String name, int g, int y, int r) { this.id = id; this.name = name; greenSec = g; yellowSec = y; redSec = r; }
        public int getId() { return id; }
        public String getName() { return name; }
        public int getGreenSec() { return greenSec; }
        public int getYellowSec() { return yellowSec; }
        public int getRedSec() { return redSec; }
        public void setGreenSec(int v) { greenSec = v; }
        public void setYellowSec(int v) { yellowSec = v; }
        public void setRedSec(int v) { redSec = v; }
        @Override public String toString() { return name; }
    }
}
