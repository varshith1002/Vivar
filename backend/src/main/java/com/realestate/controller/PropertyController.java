package com.realestate.controller;

import com.realestate.dto.*;
import com.realestate.service.PropertyService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/properties")
public class PropertyController {

    @Autowired
    private PropertyService propertyService;

    @PostMapping
    public ResponseEntity<ApiResponse> createProperty(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") String role,
            @RequestBody PropertyRequest request) {
        if (!"broker".equals(role)) {
            return ResponseEntity.ok(new ApiResponse(false, "Only brokers can create properties"));
        }
        ApiResponse response = propertyService.createProperty(userId, request);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/{id}")
    public ResponseEntity<ApiResponse> updateProperty(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id,
            @RequestBody PropertyRequest request) {
        ApiResponse response = propertyService.updateProperty(userId, id, request);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<ApiResponse> deleteProperty(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        ApiResponse response = propertyService.deleteProperty(userId, id);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/all")
    public ResponseEntity<ApiResponse> getAllProperties() {
        List<com.realestate.model.Property> properties = propertyService.getAllActiveProperties();
        return ResponseEntity.ok(new ApiResponse(true, "Properties retrieved", properties));
    }

    @GetMapping("/search")
    public ResponseEntity<ApiResponse> searchProperties(
            @RequestParam(required = false) String keyword,
            @RequestParam(required = false) String type,
            @RequestParam(required = false) String listing) {
        return ResponseEntity.ok(propertyService.searchProperties(keyword, type, listing));
    }

    @GetMapping("/{id}")
    public ResponseEntity<ApiResponse> getProperty(
            @PathVariable Long id,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        ApiResponse response = propertyService.getPropertyById(id, userId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/my")
    public ResponseEntity<ApiResponse> getMyProperties(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") String role) {
        if (!"broker".equals(role)) {
            return ResponseEntity.ok(new ApiResponse(false, "Only brokers can view their properties"));
        }
        List<com.realestate.model.Property> properties = propertyService.getMyProperties(userId);
        return ResponseEntity.ok(new ApiResponse(true, "My properties", properties));
    }

    @GetMapping("/dashboard")
    public ResponseEntity<ApiResponse> getDashboardStats(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") String role) {
        if (!"broker".equals(role)) {
            return ResponseEntity.ok(new ApiResponse(false, "Only brokers can view dashboard"));
        }
        return ResponseEntity.ok(propertyService.getDashboardStats(userId));
    }

    @PostMapping("/view/{id}")
    public ResponseEntity<ApiResponse> recordView(
            @PathVariable Long id,
            @RequestAttribute(value = "userId", required = false) Long userId) {
        propertyService.recordView(id, userId);
        return ResponseEntity.ok(new ApiResponse(true, "View recorded"));
    }

    @GetMapping("/{id}/views")
    public ResponseEntity<ApiResponse> getPropertyViews(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long id) {
        return ResponseEntity.ok(propertyService.getPropertyViews(userId, id));
    }
}
