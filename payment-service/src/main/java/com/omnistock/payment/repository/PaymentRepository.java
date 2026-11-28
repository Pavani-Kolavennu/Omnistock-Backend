package com.omnistock.payment.repository;

import java.util.List;
import java.util.Optional;

import jakarta.persistence.LockModeType;

import org.springframework.data.jpa.repository.Lock;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.omnistock.payment.entity.Payment;

public interface PaymentRepository extends JpaRepository<Payment, Long> {

    Optional<Payment> findBySuccessfulOrderId(Integer orderId);

    Optional<Payment> findFirstByOrderIdOrderByCreatedAtDesc(int orderId);

    List<Payment> findAllByCustomerIdOrderByCreatedAtDesc(String customerId);

    @Lock(LockModeType.PESSIMISTIC_WRITE)
    @Query("select payment from Payment payment where payment.id = :paymentId")
    Optional<Payment> findByIdForUpdate(@Param("paymentId") long paymentId);
}
