package soa.controller;

import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import soa.dto.ApiResponse;

@RestController
@RequestMapping("/api")
public class RoleTestController {

    @GetMapping("/admin/test")
    public ResponseEntity<ApiResponse<String>> admin() {
        return ResponseEntity.ok(ApiResponse.success("ADMIN API WORKING"));
    }

    @GetMapping("/user/test")
    public ResponseEntity<ApiResponse<String>> user() {
        return ResponseEntity.ok(ApiResponse.success("USER API WORKING"));
    }
}