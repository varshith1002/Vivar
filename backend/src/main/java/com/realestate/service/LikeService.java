package com.realestate.service;

import com.realestate.dto.ApiResponse;
import com.realestate.model.Like;
import com.realestate.model.Property;
import com.realestate.model.User;
import com.realestate.repository.LikeRepository;
import com.realestate.repository.PropertyRepository;
import com.realestate.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class LikeService {

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private UserRepository userRepository;

    public ApiResponse toggleLike(Long userId, Long propertyId) {
        Optional<User> userOpt = userRepository.findById(userId);
        if (userOpt.isEmpty()) return new ApiResponse(false, "User not found");

        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) return new ApiResponse(false, "Property not found");

        Optional<Like> existingLike = likeRepository.findByUserIdAndPropertyId(userId, propertyId);

        if (existingLike.isPresent()) {
            likeRepository.delete(existingLike.get());
            return new ApiResponse(true, "Like removed", false);
        } else {
            Like like = new Like(userOpt.get(), propertyOpt.get());
            likeRepository.save(like);
            return new ApiResponse(true, "Property liked", true);
        }
    }

    public ApiResponse getLikesForProperty(Long brokerId, Long propertyId) {
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) return new ApiResponse(false, "Property not found");
        if (propertyOpt.get().getBroker().getId() != brokerId) return new ApiResponse(false, "Unauthorized");

        List<Like> likes = likeRepository.findByPropertyIdWithUser(propertyId);
        List<Map<String, Object>> likeData = new ArrayList<>();
        for (Like l : likes) {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", l.getUser().getId());
            map.put("userName", l.getUser().getFullName());
            map.put("userEmail", l.getUser().getEmail());
            map.put("likedAt", l.getCreatedAt());
            likeData.add(map);
        }
        return new ApiResponse(true, "Likes retrieved", likeData);
    }
}
