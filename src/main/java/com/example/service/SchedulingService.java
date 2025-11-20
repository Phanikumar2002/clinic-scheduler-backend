package com.example.service;

import com.example.dto.BookAppointmentRequest;
import com.example.model.Appointment;
import com.example.model.AppointmentStatus;
import com.example.model.Doctor;
import com.example.model.Resource;
import com.example.repository.AppointmentRepository;
import com.example.repository.DoctorRepository;
import com.example.repository.HolidayRepository;
import com.example.repository.ResourceRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.time.LocalTime;
import java.util.List;

@Service
public class SchedulingService {

    @Autowired
    private AppointmentRepository appointmentRepository;

    @Autowired
    private DoctorRepository doctorRepository;

    @Autowired
    private ResourceRepository resourceRepository;

    @Autowired
    private HolidayRepository holidayRepository;

    /**
     * Main method to book an appointment with validation and simple conflict checks.
     */
    public Appointment bookAppointment(Long userId, BookAppointmentRequest req) {
        if (userId == null) {
            throw new RuntimeException("User must be logged in");
        }

        if (req.getDoctorId() == null) {
            throw new RuntimeException("doctorId is required");
        }
        if (req.getDate() == null || req.getStartTime() == null || req.getEndTime() == null) {
            throw new RuntimeException("date, startTime, and endTime are required");
        }

        LocalDate date = LocalDate.parse(req.getDate());          // yyyy-MM-dd
        LocalTime from = LocalTime.parse(req.getStartTime());     // HH:mm
        LocalTime to   = LocalTime.parse(req.getEndTime());

        if (!from.isBefore(to)) {
            throw new RuntimeException("Start time must be before end time");
        }

        // 1) Holiday check
        if (holidayRepository.existsByDate(date)) {
            throw new RuntimeException("Clinic is closed on this date (holiday)");
        }

        // 2) Doctor availability & working hours
        Doctor doctor = doctorRepository.findById(req.getDoctorId())
                .orElseThrow(() -> new RuntimeException("Doctor not found"));

        if (!doctor.isActive()) {
            throw new RuntimeException("Doctor is not active");
        }

        if (from.isBefore(doctor.getWorkStartTime()) || to.isAfter(doctor.getWorkEndTime())) {
            throw new RuntimeException("Selected time is outside doctor's working hours");
        }

        // 3) Optional resource check
        Long resourceId = req.getResourceId();
        if (resourceId != null) {
            Resource resource = resourceRepository.findById(resourceId)
                    .orElseThrow(() -> new RuntimeException("Resource not found"));
            if (!resource.isActive()) {
                throw new RuntimeException("Resource is not active");
            }
        }

        // 4) Overlap checks

        // doctor double-booked?
        if (appointmentRepository.hasOverlapForDoctor(doctor.getId(), date, from, to)) {
            throw new RuntimeException("Doctor already has an appointment at this time");
        }

        // user double-booked?
        if (appointmentRepository.hasOverlapForUser(userId, date, from, to)) {
            throw new RuntimeException("You already have an appointment at this time");
        }

        // resource double-booked (if provided)
        if (resourceId != null &&
                appointmentRepository.hasOverlapForResource(resourceId, date, from, to)) {
            throw new RuntimeException("Selected resource is already booked at this time");
        }

        // 5) Create appointment (PENDING by default)
        Appointment a = new Appointment();
        a.setUserId(userId);
        a.setDoctorId(req.getDoctorId());
        a.setResourceId(resourceId);
        a.setDate(date);
        a.setStartTime(from);
        a.setEndTime(to);
        a.setReason(req.getReason());
        a.setStatus(AppointmentStatus.PENDING);

        Long id = appointmentRepository.save(a);
        a.setId(id);
        return a;
    }

    /** All appointments for a single user (user view). */
    public List<Appointment> getAppointmentsForUser(Long userId) {
        return appointmentRepository.findByUser(userId);
    }

    /** All appointments (admin view). */
    public List<Appointment> getAllAppointments() {
        return appointmentRepository.findAll();
    }

    /** Update status (admin). */
    public void updateStatus(Long appointmentId, AppointmentStatus status) {
        appointmentRepository.updateStatus(appointmentId, status);
    }
}
