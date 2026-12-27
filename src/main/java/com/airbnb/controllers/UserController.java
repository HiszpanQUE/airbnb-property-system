package com.airbnb.controllers;

import com.airbnb.dtos.PropertyResponseDto;
import com.airbnb.services.PropertyService;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;

@RestController
@RequestMapping("/users")
@RequiredArgsConstructor
public class UserController {
    private final PropertyService propertyService;

    @GetMapping("/{id}/properties")
    public ResponseEntity<List<PropertyResponseDto>> getPropertiesByOwnerId(@PathVariable("id") Long ownerId) {
        List<PropertyResponseDto> properties = propertyService.getPropertiesByOwnerId(ownerId)
                .stream()
                .map(PropertyResponseDto::from)
                .toList();
        return ResponseEntity.ok(properties);
    }
}
