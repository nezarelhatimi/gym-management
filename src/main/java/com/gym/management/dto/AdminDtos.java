package com.gym.management.dto;

import com.gym.management.model.Sport;
import com.gym.management.model.enums.Role;
import jakarta.validation.constraints.*;

import java.math.BigDecimal;
import java.util.List;
import java.util.Set;

public final class AdminDtos {

    private AdminDtos() {
    }

    public record SportRequest(
            @NotBlank String name,
            String description,
            Boolean active) {
    }

    public record SportResponse(Long id, String name, String description, boolean active) {
        public static SportResponse from(Sport sport) {
            return new SportResponse(sport.getId(), sport.getName(), sport.getDescription(), sport.isActive());
        }
    }

    public record RoomRequest(
            @NotBlank String name,
            String type,
            @Min(1) int capacity,
            Boolean active) {
    }

    public record RoomResponse(Long id, String name, String type, int capacity, boolean active) {
    }

    public record PlanRequest(
            @NotBlank String name,
            String description,
            @NotNull @DecimalMin("0.0") BigDecimal price,
            @Min(1) int durationMonths,
            Boolean active,
            Set<Long> sportIds) {
    }

    public record PlanResponse(
            Long id,
            String name,
            String description,
            BigDecimal price,
            int durationMonths,
            boolean active,
            List<SportResponse> includedSports) {
    }

    public record CreateUserRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 4) String password,
            String phone,
            Set<Role> roles) {
    }

    public record UpdateUserRequest(
            String firstName,
            String lastName,
            String phone,
            Boolean active,
            Set<Role> roles) {
    }

    public record UserResponse(
            Long id,
            String firstName,
            String lastName,
            String email,
            String phone,
            boolean active,
            Set<Role> roles,
            boolean coach) {
    }

    public record CoachProfileRequest(
            String bio,
            String certification,
            Set<Long> sportIds) {
    }

    public record CoachProfileResponse(
            Long id,
            Long userId,
            String fullName,
            String bio,
            String certification,
            List<SportResponse> specialties) {
    }
}
