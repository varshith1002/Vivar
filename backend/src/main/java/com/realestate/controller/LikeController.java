package com.realestate.controller;

import com.realestate.dto.ApiResponse;
import com.realestate.service.LikeService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

@RestController
@RequestMapping("/api/likes")
public class LikeController {

    @Autowired
    private LikeService likeService;

    @PostMapping("/toggle/{propertyId}")
    public ResponseEntity<ApiResponse> toggleLike(
            @RequestAttribute("userId") Long userId,
            @PathVariable Long propertyId) {
        ApiResponse response = likeService.toggleLike(userId, propertyId);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/property/{propertyId}")
    public ResponseEntity<ApiResponse> getLikesForProperty(
            @RequestAttribute("userId") Long userId,
            @RequestAttribute("role") String role,
            @PathVariable Long propertyId) {
        if (!"broker".equals(role)) {
            return ResponseEntity.ok(new ApiResponse(false, "Unauthorized"));
        }
        return ResponseEntity.ok(likeService.getLikesForProperty(userId, propertyId));
    }
}
