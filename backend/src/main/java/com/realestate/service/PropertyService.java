package com.realestate.service;

import com.realestate.dto.ApiResponse;
import com.realestate.dto.PropertyRequest;
import com.realestate.model.*;
import com.realestate.repository.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;

@Service
public class PropertyService {

    @Autowired
    private PropertyRepository propertyRepository;

    @Autowired
    private PropertyPhotoRepository propertyPhotoRepository;

    @Autowired
    private UserRepository userRepository;

    @Autowired
    private LikeRepository likeRepository;

    @Autowired
    private PropertyViewRepository propertyViewRepository;

    public ApiResponse createProperty(Long brokerId, PropertyRequest request) {
        Optional<User> brokerOpt = userRepository.findById(brokerId);
        if (brokerOpt.isEmpty() || brokerOpt.get().getRole() != User.Role.broker) {
            return new ApiResponse(false, "Only brokers can create properties");
        }

        Property property = new Property();
        property.setBroker(brokerOpt.get());
        property.setTitle(request.getTitle());
        property.setPropertyType(Property.PropertyType.valueOf(request.getPropertyType()));
        if (request.getListingType() != null) {
            property.setListingType(Property.ListingType.valueOf(request.getListingType()));
        }
        property.setSizeSqft(request.getSizeSqft());
        property.setFacing(request.getFacing());
        property.setBedrooms(request.getBedrooms() != null ? request.getBedrooms() : 0);
        property.setBathrooms(request.getBathrooms() != null ? request.getBathrooms() : 0);
        property.setPrice(request.getPrice());
        property.setLocation(request.getLocation());
        property.setDescription(request.getDescription());

        propertyRepository.save(property);

        if (request.getPhotoUrls() != null) {
            for (String url : request.getPhotoUrls()) {
                PropertyPhoto photo = new PropertyPhoto(property, url);
                propertyPhotoRepository.save(photo);
            }
        }

        return new ApiResponse(true, "Property created successfully", property.getId());
    }

    public ApiResponse updateProperty(Long brokerId, Long propertyId, PropertyRequest request) {
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) {
            return new ApiResponse(false, "Property not found");
        }

        Property property = propertyOpt.get();
        if (property.getBroker().getId() != brokerId) {
            return new ApiResponse(false, "You can only edit your own properties");
        }

        property.setTitle(request.getTitle());
        property.setPropertyType(Property.PropertyType.valueOf(request.getPropertyType()));
        if (request.getListingType() != null) {
            property.setListingType(Property.ListingType.valueOf(request.getListingType()));
        }
        property.setSizeSqft(request.getSizeSqft());
        property.setFacing(request.getFacing());
        property.setBedrooms(request.getBedrooms());
        property.setBathrooms(request.getBathrooms());
        property.setPrice(request.getPrice());
        property.setLocation(request.getLocation());
        property.setDescription(request.getDescription());

        propertyRepository.save(property);

        if (request.getPhotoUrls() != null && !request.getPhotoUrls().isEmpty()) {
            propertyPhotoRepository.findByPropertyId(propertyId)
                    .forEach(propertyPhotoRepository::delete);
            for (String url : request.getPhotoUrls()) {
                PropertyPhoto photo = new PropertyPhoto(property, url);
                propertyPhotoRepository.save(photo);
            }
        }

        return new ApiResponse(true, "Property updated successfully");
    }

    public ApiResponse deleteProperty(Long brokerId, Long propertyId) {
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) {
            return new ApiResponse(false, "Property not found");
        }

        Property property = propertyOpt.get();
        if (property.getBroker().getId() != brokerId) {
            return new ApiResponse(false, "You can only delete your own properties");
        }

        propertyRepository.delete(property);
        return new ApiResponse(true, "Property deleted successfully");
    }

    public List<Property> getAllActiveProperties() {
        return propertyRepository.findByIsActiveTrueOrderByCreatedAtDesc();
    }

    public ApiResponse getPropertyById(Long propertyId, Long currentUserId) {
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) {
            return new ApiResponse(false, "Property not found");
        }

        Property property = propertyOpt.get();
        List<PropertyPhoto> photos = propertyPhotoRepository.findByPropertyId(propertyId);
        long likeCount = likeRepository.countByPropertyId(propertyId);
        boolean isLiked = false;
        if (currentUserId != null) {
            isLiked = likeRepository.existsByUserIdAndPropertyId(currentUserId, propertyId);
        }

        Map<String, Object> data = new HashMap<>();
        data.put("property", property);
        data.put("photos", photos);
        data.put("likeCount", likeCount);
        data.put("isLiked", isLiked);
        data.put("brokerPhone", property.getBroker().getPhone());
        data.put("brokerEmail", property.getBroker().getEmail());
        data.put("brokerName", property.getBroker().getFullName());

        return new ApiResponse(true, "Property found", data);
    }

    public List<Property> getMyProperties(Long brokerId) {
        return propertyRepository.findByBrokerIdAndIsActiveTrue(brokerId);
    }

    public ApiResponse getDashboardStats(Long brokerId) {
        Map<String, Object> stats = new HashMap<>();
        stats.put("totalProperties", propertyRepository.countByBrokerIdAndIsActiveTrue(brokerId));
        stats.put("totalViews", propertyRepository.countViewsByBrokerId(brokerId));
        stats.put("totalLikes", propertyRepository.countLikesByBrokerId(brokerId));
        return new ApiResponse(true, "Dashboard stats", stats);
    }

    public ApiResponse searchProperties(String keyword, String type, String listing) {
        List<Property> properties = propertyRepository.findByIsActiveTrueOrderByCreatedAtDesc();

        if (keyword != null && !keyword.trim().isEmpty()) {
            properties = propertyRepository.searchByKeyword(keyword);
        } else if (type != null && !type.trim().isEmpty()) {
            properties = propertyRepository.filterByType(type);
        }

        if (listing != null && !listing.trim().isEmpty()) {
            properties.removeIf(p -> p.getListingType() == null || !p.getListingType().name().equals(listing));
        }

        return new ApiResponse(true, "Properties found", properties);
    }

    public void recordView(Long propertyId, Long userId) {
        if (userId == null) return;
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isPresent()) {
            PropertyView view = new PropertyView(propertyOpt.get(), userRepository.getReferenceById(userId));
            propertyViewRepository.save(view);
        }
    }

    public ApiResponse getPropertyViews(Long brokerId, Long propertyId) {
        Optional<Property> propertyOpt = propertyRepository.findById(propertyId);
        if (propertyOpt.isEmpty()) return new ApiResponse(false, "Property not found");
        if (propertyOpt.get().getBroker().getId() != brokerId) return new ApiResponse(false, "Unauthorized");

        List<PropertyView> views = propertyViewRepository.findByPropertyIdWithUser(propertyId);
        List<Map<String, Object>> viewData = new ArrayList<>();
        for (PropertyView v : views) {
            Map<String, Object> map = new HashMap<>();
            map.put("userId", v.getUser().getId());
            map.put("userName", v.getUser().getFullName());
            map.put("userEmail", v.getUser().getEmail());
            map.put("viewedAt", v.getViewedAt());
            viewData.add(map);
        }
        return new ApiResponse(true, "Views retrieved", viewData);
    }
}
