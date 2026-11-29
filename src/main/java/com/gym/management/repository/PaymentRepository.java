package com.gym.management.repository;

import com.gym.management.model.Payment;
import com.gym.management.model.enums.PaymentStatus;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    List<Payment> findByPaymentDateBetweenOrderByPaymentDateDesc(LocalDateTime from, LocalDateTime to);

    List<Payment> findBySubscriptionIdOrderByPaymentDateDesc(Long subscriptionId);

    List<Payment> findByStatusOrderByPaymentDateDesc(PaymentStatus status);

    long countByStatus(PaymentStatus status);

    @Query("select sum(p.amount) from Payment p where p.status = :status and p.paymentDate between :from and :to")
    BigDecimal sumAmountByStatusBetween(@Param("status") PaymentStatus status,
                                        @Param("from") LocalDateTime from,
                                        @Param("to") LocalDateTime to);

    @Query("select p.method, sum(p.amount) from Payment p where p.status = :status and p.paymentDate between :from and :to group by p.method")
    List<Object[]> sumAmountGroupedByMethod(@Param("status") PaymentStatus status,
                                            @Param("from") LocalDateTime from,
                                            @Param("to") LocalDateTime to);

    @Query("select p.status, count(p) from Payment p where p.paymentDate between :from and :to group by p.status")
    List<Object[]> countGroupedByStatus(@Param("from") LocalDateTime from,
                                        @Param("to") LocalDateTime to);
}
