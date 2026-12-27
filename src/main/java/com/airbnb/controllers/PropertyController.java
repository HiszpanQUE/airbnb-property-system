package com.airbnb.controllers;

import com.airbnb.dtos.PropertyRequestDto;
import com.airbnb.dtos.PropertyResponseDto;
import com.airbnb.models.Property;
import com.airbnb.models.User;
import com.airbnb.services.PropertyService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.web.bind.annotation.*;

import java.math.BigDecimal;
import java.util.List;

@RestController
@RequestMapping("/properties")
@RequiredArgsConstructor
public class PropertyController {
    private final PropertyService propertyService;

    @GetMapping
    public ResponseEntity<List<PropertyResponseDto>> getProperties
            (@RequestParam(required = false) String city,
             @RequestParam(required = false) BigDecimal minPrice,
             @RequestParam(required = false) BigDecimal maxPrice,
             @RequestParam(required = false) Integer guests) {
        List<PropertyResponseDto> properties = propertyService.searchProperties(city, minPrice, maxPrice, guests)
                .stream()
                .map(PropertyResponseDto::from)
                .toList();
        return ResponseEntity.ok(properties);
    }

    @GetMapping("/my")
    @PreAuthorize("hasRole('HOST')")
    public ResponseEntity<List<PropertyResponseDto>> getMyProperties(@AuthenticationPrincipal User currentUser) {
        List<PropertyResponseDto> properties = propertyService.getPropertiesByOwnerId(currentUser.getId())
                .stream()
                .map(PropertyResponseDto::from)
                .toList();

        return ResponseEntity.ok(properties);
    }

    @PostMapping
    @PreAuthorize("hasRole('HOST')")
    public ResponseEntity<PropertyResponseDto> createProperty(
            @Valid @RequestBody PropertyRequestDto propertyRequest,
            @AuthenticationPrincipal User currentUser
            ){
        Property created = propertyService.createProperty(propertyRequest, currentUser);
        return ResponseEntity.status(HttpStatus.CREATED).body(PropertyResponseDto.from(created));
    }

    @PutMapping("/{propertyId}")
    @PreAuthorize("hasRole('HOST')")
    public ResponseEntity<PropertyResponseDto> updateProperty(
            @PathVariable Long propertyId,
            @Valid @RequestBody PropertyRequestDto propertyRequest,
            @AuthenticationPrincipal User currentUser
    ){
        Property updated = propertyService.updateProperty(propertyId, propertyRequest, currentUser);
        return ResponseEntity.ok(PropertyResponseDto.from(updated));
    }

    @DeleteMapping("/{propertyId}")
    @PreAuthorize("hasRole('HOST')")
    public ResponseEntity<Void> deleteProperty(
            @PathVariable Long propertyId,
            @AuthenticationPrincipal User currentUser
    ){
        propertyService.deleteProperty(propertyId, currentUser);
        return ResponseEntity.noContent().build();
    }
}
