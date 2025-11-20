package com.example.controller;

import com.example.dto.AuthResponse;
import com.example.dto.LoginRequest;
import com.example.dto.SignupRequest;
import com.example.model.User;
import com.example.service.AuthService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import javax.servlet.http.HttpSession;

@RestController
@RequestMapping("/api/auth")
public class AuthController {

    public static final String SESSION_USER_ID  = "USER_ID";
    public static final String SESSION_USER_ROLE = "USER_ROLE";

    @Autowired
    private AuthService authService;

    // ==== SIGNUP ====
    @PostMapping("/signup")
    public ResponseEntity<?> signup(@RequestBody SignupRequest request) {
        try {
            User user = authService.signup(request);
            AuthResponse resp = new AuthResponse(
                    user.getId(),
                    user.getName(),
                    user.getPhone(),
                    user.getRole()
            );
            return ResponseEntity.status(HttpStatus.CREATED).body(resp);
        } catch (RuntimeException ex) {
            // simple 400 for now
            return ResponseEntity.status(HttpStatus.BAD_REQUEST)
                    .body(error("SIGNUP_ERROR", ex.getMessage()));
        }
    }

    // ==== LOGIN ====
    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody LoginRequest request,
                                   HttpSession session) {
        try {
            User user = authService.login(request.getPhone(), request.getPassword());

            // store in HTTP session
            session.setAttribute(SESSION_USER_ID, user.getId());
            session.setAttribute(SESSION_USER_ROLE, user.getRole().name());

            AuthResponse resp = new AuthResponse(
                    user.getId(),
                    user.getName(),
                    user.getPhone(),
                    user.getRole()
            );
            return ResponseEntity.ok(resp);
        } catch (RuntimeException ex) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(error("LOGIN_ERROR", ex.getMessage()));
        }
    }

    // ==== CURRENT USER ====
    @GetMapping("/me")
    public ResponseEntity<?> me(HttpSession session) {
        Object userId = session.getAttribute(SESSION_USER_ID);
        Object role = session.getAttribute(SESSION_USER_ROLE);

        if (userId == null) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED)
                    .body(error("UNAUTHENTICATED", "Not logged in"));
        }

        // Only id + role from session; name/phone can be fetched later if needed
        return ResponseEntity.ok(new Object() {
            public final Long id = (Long) userId;
            public final String userRole = (String) role;
        });
    }

    // ==== LOGOUT ====
    @PostMapping("/logout")
    public ResponseEntity<?> logout(HttpSession session) {
    	
        session.invalidate();
        return ResponseEntity.ok().build();
    }

    // simple error map
    private static java.util.Map<String, String> error(String code, String message) {
        java.util.Map<String, String> map = new java.util.HashMap<>();
        map.put("error", code);
        map.put("message", message);
        return map;
    }
}
