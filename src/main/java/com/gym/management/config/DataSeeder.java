
package com.gym.management.config;

import com.gym.management.dto.AdminDtos;
import com.gym.management.dto.ReceptionDtos;
import com.gym.management.dto.SessionDtos;

import com.gym.management.model.CoachProfile;
import com.gym.management.model.Room;
import com.gym.management.model.Sport;
import com.gym.management.model.SubscriptionPlan;
import com.gym.management.model.User;
import com.gym.management.model.WorkAttendance;

import com.gym.management.model.enums.HistoryAction;
import com.gym.management.model.enums.PaymentMethodType;
import com.gym.management.model.enums.Role;

import com.gym.management.repository.CoachAvailabilityRepository;
import com.gym.management.repository.CoachProfileRepository;
import com.gym.management.repository.RoomRepository;
import com.gym.management.repository.SportRepository;
import com.gym.management.repository.SubscriptionPlanRepository;
import com.gym.management.repository.UserRepository;
import com.gym.management.repository.WorkAttendanceRepository;

import com.gym.management.service.*;

import org.springframework.boot.CommandLineRunner;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.time.DayOfWeek;
import java.time.LocalDateTime;
import java.time.LocalTime;
import java.util.Set;

@Component
public class DataSeeder implements CommandLineRunner {

    private final UserRepository userRepository;
    private final SportRepository sportRepository;
    private final RoomRepository roomRepository;
    private final SubscriptionPlanRepository planRepository;
    private final CoachProfileRepository coachProfileRepository;
    private final CoachAvailabilityRepository coachAvailabilityRepository;
    private final WorkAttendanceRepository workAttendanceRepository;

    private final UserService userService;
    private final SessionService sessionService;
    private final SubscriptionService subscriptionService;
    private final BookingService bookingService;
    private final CheckInService checkInService;
    private final AuditLogService auditLogService;

    public DataSeeder(
            UserRepository userRepository,
            SportRepository sportRepository,
            RoomRepository roomRepository,
            SubscriptionPlanRepository planRepository,
            CoachProfileRepository coachProfileRepository,
            CoachAvailabilityRepository coachAvailabilityRepository,
            WorkAttendanceRepository workAttendanceRepository,
            UserService userService,
            SessionService sessionService,
            SubscriptionService subscriptionService,
            BookingService bookingService,
            CheckInService checkInService,
            AuditLogService auditLogService) {

        this.userRepository = userRepository;
        this.sportRepository = sportRepository;
        this.roomRepository = roomRepository;
        this.planRepository = planRepository;
        this.coachProfileRepository = coachProfileRepository;
        this.coachAvailabilityRepository = coachAvailabilityRepository;
        this.workAttendanceRepository = workAttendanceRepository;

        this.userService = userService;
        this.sessionService = sessionService;
        this.subscriptionService = subscriptionService;
        this.bookingService = bookingService;
        this.checkInService = checkInService;
        this.auditLogService = auditLogService;
    }

    @Override
    @Transactional
    public void run(String... args) {

        // Avoid inserting duplicate demonstration data
        if (userRepository.count() > 0) {
            return;
        }

        // =====================================
        // 1. CREATE SPORTS
        // =====================================

        Sport fitness = sportRepository.save(
                new Sport("Fitness", "Musculation et cardio"));

        Sport yoga = sportRepository.save(
                new Sport("Yoga", "Yoga et stretching"));

        Sport crossfit = sportRepository.save(
                new Sport("CrossFit", "Entrainement fonctionnel"));

        Sport swimming = sportRepository.save(
                new Sport("Natation", "Natation en piscine"));

        // =====================================
        // 2. CREATE ROOMS
        // =====================================

        Room roomA = roomRepository.save(
                new Room("Salle A", "Fitness", 30));

        Room roomB = roomRepository.save(
                new Room("Salle B", "Studio", 20));

        Room pool = roomRepository.save(
                new Room("Piscine", "Piscine", 15));

        // =====================================
        // 3. CREATE SUBSCRIPTION PLANS
        // =====================================

        SubscriptionPlan basic = new SubscriptionPlan(
                "Basic",
                "Acces Fitness",
                new BigDecimal("300.00"),
                1
        );

        basic.setIncludedSports(Set.of(fitness));
        planRepository.save(basic);

        SubscriptionPlan premium = new SubscriptionPlan(
                "Premium",
                "Acces a tous les sports",
                new BigDecimal("700.00"),
                3
        );

        premium.setIncludedSports(
                Set.of(fitness, yoga, crossfit, swimming));

        planRepository.save(premium);

        SubscriptionPlan yogaPlan = new SubscriptionPlan(
                "Yoga",
                "Acces Yoga uniquement",
                new BigDecimal("400.00"),
                1
        );

        yogaPlan.setIncludedSports(Set.of(yoga));
        planRepository.save(yogaPlan);

        // =====================================
        // 4. CREATE MANAGER AND RECEPTIONIST
        // =====================================

        userService.create(
                new AdminDtos.CreateUserRequest(
                        "Nizar",
                        "El Hatimi",
                        "manager@gym.ma",
                        "manager123",
                        "0600000001",
                        Set.of(Role.MANAGER)
                )
        );

        userService.create(
                new AdminDtos.CreateUserRequest(
                        "Salma",
                        "Bennani",
                        "reception@gym.ma",
                        "reception123",
                        "0600000002",
                        Set.of(Role.RECEPTIONIST)
                )
        );

        // =====================================
        // 5. CREATE COACHES
        // =====================================

        AdminDtos.UserResponse coachUser1 =
                userService.create(
                        new AdminDtos.CreateUserRequest(
                                "Ahmed",
                                "Lamghari",
                                "coach1@gym.ma",
                                "coach123",
                                "0600000003",
                                Set.of(Role.MEMBER)
                        )
                );

        AdminDtos.UserResponse coachUser2 =
                userService.create(
                        new AdminDtos.CreateUserRequest(
                                "Salaheddine",
                                "Kaouchoune",
                                "coach2@gym.ma",
                                "coach123",
                                "0600000004",
                                Set.of(Role.MEMBER)
                        )
                );

        AdminDtos.CoachProfileResponse coach1 =
                userService.createCoachProfile(
                        coachUser1.id(),
                        new AdminDtos.CoachProfileRequest(
                                "Coach fitness et crossfit",
                                "Certifie CrossFit Level 1",
                                Set.of(fitness.getId(), crossfit.getId())
                        )
                );

        AdminDtos.CoachProfileResponse coach2 =
                userService.createCoachProfile(
                        coachUser2.id(),
                        new AdminDtos.CoachProfileRequest(
                                "Coach yoga et natation",
                                "Certifie Yoga Alliance",
                                Set.of(yoga.getId(), swimming.getId())
                        )
                );

        // =====================================
        // 6. COACH AVAILABILITY
        // =====================================

        addFullWeekAvailability(coach1.id());
        addFullWeekAvailability(coach2.id());

        // =====================================
        // 7. CREATE MEMBERS
        // =====================================

        AdminDtos.UserResponse member1 =
                userService.create(
                        new AdminDtos.CreateUserRequest(
                                "Yassine",
                                "Alaoui",
                                "yassine@gym.ma",
                                "member123",
                                "0611111111",
                                Set.of(Role.MEMBER)
                        )
                );

        AdminDtos.UserResponse member2 =
                userService.create(
                        new AdminDtos.CreateUserRequest(
                                "Imane",
                                "Zahra",
                                "imane@gym.ma",
                                "member123",
                                "0622222222",
                                Set.of(Role.MEMBER)
                        )
                );

        AdminDtos.UserResponse member3 =
                userService.create(
                        new AdminDtos.CreateUserRequest(
                                "Omar",
                                "Idrissi",
                                "omar@gym.ma",
                                "member123",
                                "0633333333",
                                Set.of(Role.MEMBER)
                        )
                );

        // =====================================
        // 8. CREATE SUBSCRIPTIONS
        // =====================================

        subscriptionService.create(
                new ReceptionDtos.CreateSubscriptionRequest(
                        member1.id(),
                        premium.getId(),
                        PaymentMethodType.CARD,
                        "CARD-1001"
                )
        );

        subscriptionService.create(
                new ReceptionDtos.CreateSubscriptionRequest(
                        member2.id(),
                        basic.getId(),
                        PaymentMethodType.CASH,
                        "CASH-1002"
                )
        );

        subscriptionService.create(
                new ReceptionDtos.CreateSubscriptionRequest(
                        member3.id(),
                        yogaPlan.getId(),
                        PaymentMethodType.BANK_TRANSFER,
                        "TRF-1003"
                )
        );

        // =====================================
        // 9. CREATE SESSIONS WITH TITLES
        // =====================================

        LocalDateTime tomorrow = LocalDateTime.now()
                .plusDays(1)
                .withHour(10)
                .withMinute(0)
                .withSecond(0)
                .withNano(0);

        SessionDtos.SessionResponse fitnessSession =
                sessionService.create(
                        new SessionDtos.SessionRequest(
                                "Fitness - Morning Training",
                                fitness.getId(),
                                roomA.getId(),
                                coach1.id(),
                                tomorrow,
                                tomorrow.plusHours(1),
                                20
                        )
                );

        SessionDtos.SessionResponse yogaSession =
                sessionService.create(
                        new SessionDtos.SessionRequest(
                                "Yoga - Beginner Class",
                                yoga.getId(),
                                roomB.getId(),
                                coach2.id(),
                                tomorrow.withHour(12),
                                tomorrow.withHour(13),
                                15
                        )
                );

        SessionDtos.SessionResponse crossfitSession =
                sessionService.create(
                        new SessionDtos.SessionRequest(
                                "CrossFit - Advanced Training",
                                crossfit.getId(),
                                roomA.getId(),
                                coach1.id(),
                                tomorrow.withHour(17),
                                tomorrow.withHour(18),
                                18
                        )
                );

        SessionDtos.SessionResponse swimmingSession =
                sessionService.create(
                        new SessionDtos.SessionRequest(
                                "Swimming - Training Session",
                                swimming.getId(),
                                pool.getId(),
                                coach2.id(),
                                tomorrow.withHour(18),
                                tomorrow.withHour(19),
                                12
                        )
                );

        // =====================================
        // 10. CREATE BOOKINGS
        // =====================================

        bookingService.bookForMember(
                new ReceptionDtos.CreateBookingRequest(
                        member1.id(), fitnessSession.id()));

        bookingService.bookForMember(
                new ReceptionDtos.CreateBookingRequest(
                        member1.id(), yogaSession.id()));

        bookingService.bookForMember(
                new ReceptionDtos.CreateBookingRequest(
                        member1.id(), crossfitSession.id()));

        bookingService.bookForMember(
                new ReceptionDtos.CreateBookingRequest(
                        member2.id(), fitnessSession.id()));

        bookingService.bookForMember(
                new ReceptionDtos.CreateBookingRequest(
                        member3.id(), yogaSession.id()));

        bookingService.bookForMember(
                new ReceptionDtos.CreateBookingRequest(
                        member1.id(), swimmingSession.id()));

        // =====================================
        // 11. SEED WORK ATTENDANCE
        // =====================================

        seedWorkAttendance(coach1.id(), coachUser1.id(), 3);
        seedWorkAttendance(coach2.id(), coachUser2.id(), 2);

        seedOpenShift(coach2.id(), coachUser2.id());

        // =====================================
        // 12. MEMBER CHECK-IN
        // =====================================

        checkInService.checkInMember(member1.id());
        checkInService.checkInMember(member2.id());
        checkInService.checkOutMember(member2.id());
    }

    // =====================================
    // ADD FULL WEEK COACH AVAILABILITY
    // =====================================

    private void addFullWeekAvailability(Long coachProfileId) {

        CoachProfile profile = coachProfileRepository
                .findById(coachProfileId)
                .orElseThrow();

        for (DayOfWeek day : DayOfWeek.values()) {

            var availability =
                    new com.gym.management.model.CoachAvailability(
                            profile,
                            day,
                            LocalTime.of(6, 0),
                            LocalTime.of(22, 0)
                    );

            coachAvailabilityRepository.save(availability);

            profile.getAvailabilities().add(availability);
        }
    }

    // =====================================
    // SEED HISTORICAL WORK ATTENDANCE
    // =====================================

    private void seedWorkAttendance(
            Long coachProfileId,
            Long coachUserId,
            int daysBack) {

        CoachProfile coach = coachProfileRepository
                .findById(coachProfileId)
                .orElseThrow();

        User coachUser = userRepository
                .findById(coachUserId)
                .orElseThrow();

        for (int i = 1; i <= daysBack; i++) {

            LocalDateTime checkIn = LocalDateTime.now()
                    .minusDays(i)
                    .withHour(8)
                    .withMinute(0)
                    .withSecond(0)
                    .withNano(0);

            LocalDateTime checkOut = checkIn.withHour(16);

            WorkAttendance attendance =
                    new WorkAttendance(coach, checkIn);

            attendance.setCheckOutTime(checkOut);

            workAttendanceRepository.save(attendance);

            auditLogService.log(
                    HistoryAction.WORK_CHECK_IN,
                    coachUser,
                    "Work check-in for " + coachUser.getFullName(),
                    "WorkAttendance",
                    attendance.getId()
            );

            auditLogService.log(
                    HistoryAction.WORK_CHECK_OUT,
                    coachUser,
                    "Work check-out for " + coachUser.getFullName(),
                    "WorkAttendance",
                    attendance.getId()
            );
        }
    }

    // =====================================
    // SEED AN OPEN WORK SHIFT
    // =====================================

    private void seedOpenShift(
            Long coachProfileId,
            Long coachUserId) {

        CoachProfile coach = coachProfileRepository
                .findById(coachProfileId)
                .orElseThrow();

        User coachUser = userRepository
                .findById(coachUserId)
                .orElseThrow();

        WorkAttendance attendance =
                new WorkAttendance(
                        coach,
                        LocalDateTime.now().minusHours(2)
                );

        workAttendanceRepository.save(attendance);

        auditLogService.log(
                HistoryAction.WORK_CHECK_IN,
                coachUser,
                "Work check-in for " + coachUser.getFullName(),
                "WorkAttendance",
                attendance.getId()
        );
    }
}
