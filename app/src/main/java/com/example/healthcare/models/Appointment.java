package com.example.healthcare.models;

public class Appointment {
    private String id;
    private String userId;
    private String doctorId;
    private String doctorName;
    private String doctorSpecialty;
    private String date;
    private String timeSlot;
    private double fee;
    private double discount;
    private double totalPaid;
    private String paymentMethod;
    private String status;
    private long createdAt;

    public Appointment() {
    }

    public Appointment(String id, String userId, String doctorId, String doctorName,
                       String doctorSpecialty, String date, String timeSlot, double fee,
                       double discount, double totalPaid, String paymentMethod,
                       String status, long createdAt) {
        this.id = id;
        this.userId = userId;
        this.doctorId = doctorId;
        this.doctorName = doctorName;
        this.doctorSpecialty = doctorSpecialty;
        this.date = date;
        this.timeSlot = timeSlot;
        this.fee = fee;
        this.discount = discount;
        this.totalPaid = totalPaid;
        this.paymentMethod = paymentMethod;
        this.status = status;
        this.createdAt = createdAt;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getUserId() { return userId; }
    public void setUserId(String userId) { this.userId = userId; }

    public String getDoctorId() { return doctorId; }
    public void setDoctorId(String doctorId) { this.doctorId = doctorId; }

    public String getDoctorName() { return doctorName; }
    public void setDoctorName(String doctorName) { this.doctorName = doctorName; }

    public String getDoctorSpecialty() { return doctorSpecialty; }
    public void setDoctorSpecialty(String doctorSpecialty) { this.doctorSpecialty = doctorSpecialty; }

    public String getDate() { return date; }
    public void setDate(String date) { this.date = date; }

    public String getTimeSlot() { return timeSlot; }
    public void setTimeSlot(String timeSlot) { this.timeSlot = timeSlot; }

    public double getFee() { return fee; }
    public void setFee(double fee) { this.fee = fee; }

    public double getDiscount() { return discount; }
    public void setDiscount(double discount) { this.discount = discount; }

    public double getTotalPaid() { return totalPaid; }
    public void setTotalPaid(double totalPaid) { this.totalPaid = totalPaid; }

    public String getPaymentMethod() { return paymentMethod; }
    public void setPaymentMethod(String paymentMethod) { this.paymentMethod = paymentMethod; }

    public String getStatus() { return status; }
    public void setStatus(String status) { this.status = status; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
