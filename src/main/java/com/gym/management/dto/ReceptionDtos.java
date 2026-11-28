package com.gym.management.dto;

import com.gym.management.model.enums.AccessType;
import com.gym.management.model.enums.BookingStatus;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.SubscriptionStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.LocalDateTime;

public final class ReceptionDtos {

    private ReceptionDtos() {
    }

    public record CreateSubscriptionRequest(
            @NotNull Long userId,
            @NotNull Long planId,
            @NotNull PaymentMethodType method,
            String reference) {
    }

    public record SubscriptionResponse(
            Long id,
            Long userId,
            String userName,
            Long planId,
            String planName,
            LocalDate startDate,
            LocalDate endDate,
            SubscriptionStatus status,
            BigDecimal totalPaid) {
    }

    public record CreateBookingRequest(
            @NotNull Long userId,
            @NotNull Long sessionId) {
    }

    public record BookingResponse(
            Long id,
            Long sessionId,
            String sportName,
            LocalDateTime startTime,
            Long userId,
            String userName,
            Long subscriptionId,
            BookingStatus status,
            LocalDateTime createdAt) {
    }

    public record RegisterVisitorRequest(
            @NotBlank String firstName,
            @NotBlank String lastName,
            @NotBlank @Email String email,
            @NotBlank @Size(min = 4) String password,
            String phone) {
    }

    public record CheckInResponse(
            Long id,
            Long userId,
            String userName,
            LocalDateTime checkInTime,
            LocalDateTime checkOutTime,
            AccessType type,
            boolean inside,
            long durationMinutes) {
    }
}
