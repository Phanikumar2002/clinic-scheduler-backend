package com.example.controller;

import com.example.dto.DoctorRequest;
import com.example.dto.HolidayRequest;
import com.example.dto.ResourceRequest;
import com.example.model.Appointment;
import com.example.model.Doctor;
import com.example.model.Holiday;
import com.example.model.Resource;
import com.example.service.AdminService;
import com.example.service.SchedulingService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin")
public class AdminController {

    @Autowired
    private AdminService adminService;

    @Autowired
    private SchedulingService schedulingService;

    // ---- helper: check admin ----
    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute(AuthController.SESSION_USER_ROLE);
        return role != null && "ADMIN".equals(role.toString());
    }

    private ResponseEntity<?> forbidden() {
        Map<String, String> err = new HashMap<>();
        err.put("error", "FORBIDDEN");
        err.put("message", "Admin access required");
        return ResponseEntity.status(HttpStatus.FORBIDDEN).body(err);
    }

    // ===== Doctors =====

    @PostMapping("/doctors")
    public ResponseEntity<?> createDoctor(@RequestBody DoctorRequest req,
                                          HttpSession session) {
        if (!isAdmin(session)) {
            return forbidden();
        }
        try {
            Doctor d = adminService.createDoctor(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(d);
        } catch (RuntimeException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "DOCTOR_CREATE_ERROR");
            err.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        }
    }

    /** Public read: anyone (user or admin) can see doctors list. */
    @GetMapping("/doctors")
    public ResponseEntity<List<Doctor>> listDoctors() {
        List<Doctor> doctors = adminService.listDoctors();
        return ResponseEntity.ok(doctors);
    }

    // ===== Resources =====

    @PostMapping("/resources")
    public ResponseEntity<?> createResource(@RequestBody ResourceRequest req,
                                            HttpSession session) {
        if (!isAdmin(session)) {
            return forbidden();
        }
        try {
            Resource r = adminService.createResource(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(r);
        } catch (IllegalArgumentException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "RESOURCE_CREATE_ERROR");
            err.put("message", "Invalid type. Use ROOM or EQUIPMENT.");
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        } catch (RuntimeException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "RESOURCE_CREATE_ERROR");
            err.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        }
    }

    /** Public read: anyone can see resources list. */
    @GetMapping("/resources")
    public ResponseEntity<List<Resource>> listResources() {
        List<Resource> resources = adminService.listResources();
        return ResponseEntity.ok(resources);
    }

    // ===== Holidays =====

    @PostMapping("/holidays")
    public ResponseEntity<?> createHoliday(@RequestBody HolidayRequest req,
                                           HttpSession session) {
        if (!isAdmin(session)) {
            return forbidden();
        }
        try {
            Holiday h = adminService.createHoliday(req);
            return ResponseEntity.status(HttpStatus.CREATED).body(h);
        } catch (RuntimeException ex) {
            Map<String, String> err = new HashMap<>();
            err.put("error", "HOLIDAY_CREATE_ERROR");
            err.put("message", ex.getMessage());
            return ResponseEntity.status(HttpStatus.BAD_REQUEST).body(err);
        }
    }

    /** Public read: anyone can see holidays list. */
    @GetMapping("/holidays")
    public ResponseEntity<List<Holiday>> listHolidays() {
        List<Holiday> holidays = adminService.listHolidays();
        return ResponseEntity.ok(holidays);
    }

    @DeleteMapping("/holidays/{id}")
    public ResponseEntity<?> deleteHoliday(@PathVariable Long id,
                                           HttpSession session) {
        if (!isAdmin(session)) {
            return forbidden();
        }
        adminService.deleteHoliday(id);
        return ResponseEntity.noContent().build();
    }

    // ===== Appointments (admin view) =====

    @GetMapping("/appointments")
    public ResponseEntity<?> listAllAppointments(HttpSession session) {
        if (!isAdmin(session)) {
            return forbidden();
        }
        List<Appointment> list = schedulingService.getAllAppointments();
        return ResponseEntity.ok(list);
    }
}
