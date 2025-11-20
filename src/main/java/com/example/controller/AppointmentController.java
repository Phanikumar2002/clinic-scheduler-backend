package com.example.controller;

import com.example.dto.BookAppointmentRequest;
import com.example.model.Appointment;
import com.example.model.AppointmentStatus;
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
@RequestMapping("/api/appointments")
public class AppointmentController {

    @Autowired
    private SchedulingService schedulingService;

    private Long getUserIdFromSession(HttpSession session) {
        Object obj = session.getAttribute(AuthController.SESSION_USER_ID);
        return (obj instanceof Long) ? (Long) obj : null;
    }

    private boolean isAdmin(HttpSession session) {
        Object role = session.getAttribute(AuthController.SESSION_USER_ROLE);
        return role != null && "ADMIN".equals(role.toString());
    }

    private Map<String, String> error(String code, String message) {
        Map<String, String> map = new HashMap<>();
        map.put("error", code);
        map.put("message", message);
        return map;
    }

    // ===== USER: book appointment =====
    @PostMapping
    public ResponseEntity<?> book(@RequestBody BookAppointmentRequest req,
                                  HttpSession session) {
        Long userId = getUserIdFromSession(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(error("UNAUTHENTICATED", "Please login first"));
        }

        try {
            Appointment a = schedulingService.bookAppointment(userId, req);
            return ResponseEntity.status(HttpStatus.CREATED).body(a);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(error("BOOKING_ERROR", ex.getMessage()));
        }
    }

    // ===== USER: list own appointments =====
    @GetMapping("/my")
    public ResponseEntity<?> myAppointments(HttpSession session) {
        Long userId = getUserIdFromSession(session);
        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(error("UNAUTHENTICATED", "Please login first"));
        }

        List<Appointment> list = schedulingService.getAppointmentsForUser(userId);
        return ResponseEntity.ok(list);
    }

    // ===== ADMIN: update appointment status =====
    @PatchMapping("/{id}/status")
    public ResponseEntity<?> updateStatus(@PathVariable Long id,
                                          @RequestParam("status") String status,
                                          HttpSession session) {
        if (!isAdmin(session)) {
            return ResponseEntity.status(HttpStatus.FORBIDDEN)
                    .body(error("FORBIDDEN", "Admin access required"));
        }

        try {
            AppointmentStatus st = AppointmentStatus.valueOf(status);
            schedulingService.updateStatus(id, st);
            return ResponseEntity.noContent().build();
        } catch (IllegalArgumentException ex) {
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(error("STATUS_ERROR", "Invalid status value"));
        }
    }
}
