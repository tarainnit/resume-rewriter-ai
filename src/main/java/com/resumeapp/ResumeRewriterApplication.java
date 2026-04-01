package com.resumeapp;

import org.springframework.boot.SpringApplication;
import org.springframework.boot.autoconfigure.SpringBootApplication;
import org.springframework.stereotype.Service;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.ResponseEntity;
import org.springframework.http.HttpStatus;

import java.util.List;
import java.util.Map;

// ==========================================
// 1. MAIN APPLICATION
// ==========================================
@SpringBootApplication
public class ResumeRewriterApplication {
    public static void main(String[] args) {
        SpringApplication.run(ResumeRewriterApplication.class, args);
    }
}

// ==========================================
// 2. DTOs
// ==========================================
record RewriteRequest(String originalText, String targetRole, boolean generateSummary) {}

record RewriteResponse(List<String> rewrittenBullets, String summary, String warningMessage) {}


// ==========================================
// 3. SERVICE
// ==========================================
@Service
class ResumeRewriterService {

    public RewriteResponse processResume(RewriteRequest request) {

        List<String> bullets = List.of(
                "Improved: " + request.originalText(),
                "Tailored for role: " + request.targetRole(),
                "Demonstrates relevant experience"
        );

        String summary = request.generateSummary()
                ? "Motivated candidate with relevant experience tailored for the role."
                : null;

        return new RewriteResponse(bullets, summary, null);
    }
}


// ==========================================
// 4. CONTROLLER
// ==========================================
@RestController
@RequestMapping("/api/v1/resume")
@CrossOrigin(origins = "*")
class ResumeController {

    private final ResumeRewriterService resumeService;

    public ResumeController(ResumeRewriterService resumeService) {
        this.resumeService = resumeService;
    }

    @PostMapping("/rewrite")
    public ResponseEntity<RewriteResponse> rewrite(@RequestBody RewriteRequest request) {

        if (request.originalText() == null || request.originalText().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        if (request.targetRole() == null || request.targetRole().trim().isEmpty()) {
            return ResponseEntity.badRequest().build();
        }

        RewriteResponse response = resumeService.processResume(request);
        return ResponseEntity.ok(response);
    }
}


// ==========================================
// 5. ERROR HANDLER
// ==========================================
@ControllerAdvice
class GlobalExceptionHandler {

    @ExceptionHandler(Exception.class)
    public ResponseEntity<Map<String, String>> handleException(Exception ex) {
        return ResponseEntity
                .status(HttpStatus.INTERNAL_SERVER_ERROR)
                .body(Map.of("error", "Something went wrong."));
    }
}