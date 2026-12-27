package com.airbnb.services;

import com.airbnb.dtos.PropertyRequestDto;
import com.airbnb.exceptions.BadRequestException;
import com.airbnb.exceptions.ConflictException;
import com.airbnb.exceptions.ForbiddenException;
import com.airbnb.exceptions.NotFoundException;
import com.airbnb.models.Property;
import com.airbnb.models.ReservationStatus;
import com.airbnb.models.User;
import com.airbnb.repositories.PropertyRepository;
import com.airbnb.repositories.ReservationRepository;
import com.airbnb.repositories.ReviewRepository;
import jakarta.transaction.Transactional;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Objects;

@Service
@RequiredArgsConstructor
public class PropertyService {
    private final PropertyRepository propertyRepository;
    private final ReservationRepository reservationRepository;
    private final ReviewRepository reviewRepository;

    public Property findById(Long propertyId) {
        return propertyRepository.findById(propertyId).orElseThrow(() -> new NotFoundException("Property not found"));
    }

    public List<Property> searchProperties(String city, BigDecimal minPrice, BigDecimal maxPrice, Integer guests) {
        String normalizedCity = (city != null && city.isBlank()) ? null : city;
        return propertyRepository.searchProperties(normalizedCity, minPrice, maxPrice, guests);
    }

    public List<Property> getPropertiesByOwnerId(Long ownerId) {
        return propertyRepository.findAllPropertiesByOwnerId(ownerId);
    }

    @Transactional
    public Property createProperty(PropertyRequestDto dto, User owner){
        validateProperty(dto);

        Property property = new Property();
        mapDtoToEntity(dto, property);
        property.setOwner(owner);

        return propertyRepository.save(property);
    }

    @Transactional
    public Property updateProperty(Long propertyId, PropertyRequestDto dto, User currentUser) {
        Property property = findById(propertyId);

        if (!Objects.equals(property.getOwner().getId(), currentUser.getId())){
            throw new ForbiddenException("Only owner can update this property");
        }

        validateProperty(dto);
        mapDtoToEntity(dto, property);

        return propertyRepository.save(property);
    }

    @Transactional
    public void deleteProperty(Long propertyId, User currentUser) {
        Property property = findById(propertyId);

        if (!Objects.equals(property.getOwner().getId(), currentUser.getId())){
            throw new ForbiddenException("Only owner can delete this property");
        }

        boolean hasUpcomingReservations = reservationRepository.existsByPropertyIdAndStatusNotAndEndDateGreaterThanEqual(
                propertyId,
                ReservationStatus.CANCELLED,
                LocalDate.now()
        );

        if (hasUpcomingReservations) {
            throw new ConflictException("Cannot delete property with active or upcoming reservations");
        }

        reviewRepository.deleteByPropertyId(propertyId);
        propertyRepository.delete(property);
    }

    private void validateProperty(PropertyRequestDto dto) {
        if (dto.pricePerNight() == null || dto.pricePerNight().compareTo(BigDecimal.ZERO) <= 0) {
            throw new BadRequestException("Price per night must be greater than zero");
        }

        if (dto.maxGuests() <= 0 || dto.numberOfRooms() <= 0) {
            throw new BadRequestException("Number of rooms and max guests must be greater than zero");
        }
    }

    private void mapDtoToEntity(PropertyRequestDto dto, Property property) {
        property.setName(dto.name());
        property.setDescription(dto.description());
        property.setCity(dto.city());
        property.setAddress(dto.address());
        property.setCountry(dto.country());
        property.setPricePerNight(dto.pricePerNight());
        property.setNumberOfRooms(dto.numberOfRooms());
        property.setMaxGuests(dto.maxGuests());
        property.setType(dto.type());
    }
}
