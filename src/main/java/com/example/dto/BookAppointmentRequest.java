package com.example.dto;

/**
 * Request body for booking an appointment.
 * All date/time are strings from frontend, we parse in service.
 */
public class BookAppointmentRequest {

    private Long doctorId;
    private Long resourceId;     // optional (can be null)
    private String date;         // "yyyy-MM-dd"
    private String startTime;    // "HH:mm"
    private String endTime;      // "HH:mm"
    private String reason;       // optional description

    public Long getDoctorId() {
        return doctorId;
    }

    public void setDoctorId(Long doctorId) {
        this.doctorId = doctorId;
    }

    public Long getResourceId() {
        return resourceId;
    }

    public void setResourceId(Long resourceId) {
        this.resourceId = resourceId;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getStartTime() {
        return startTime;
    }

    public void setStartTime(String startTime) {
        this.startTime = startTime;
    }

    public String getEndTime() {
        return endTime;
    }

    public void setEndTime(String endTime) {
        this.endTime = endTime;
    }

    public String getReason() {
        return reason;
    }

    public void setReason(String reason) {
        this.reason = reason;
    }
}
