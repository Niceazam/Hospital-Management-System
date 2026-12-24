
package com.hospital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.entity.Billing;

public interface BillingRepository extends JpaRepository<Billing, Long> {

    @Query("SELECT b FROM Billing b JOIN FETCH b.patient")
    List<Billing> findAllWithPatient();

    @Query("SELECT b FROM Billing b JOIN FETCH b.patient WHERE b.id = :id")
    Optional<Billing> findByIdWithPatient(@Param("id") Long id);

    @Query("SELECT b FROM Billing b " +
           "JOIN FETCH b.patient " +
           "WHERE LOWER(b.paymentStatus) = LOWER(:status)")
    List<Billing> findByPaymentStatusWithPatient(
            @Param("status") String status);

    @Query(
        value = "SELECT b FROM Billing b JOIN FETCH b.patient",
        countQuery = "SELECT COUNT(b) FROM Billing b"
    )
    Page<Billing> findAllWithPatient(Pageable pageable);

    @Query("SELECT b FROM Billing b JOIN FETCH b.patient WHERE b.patient.email = :email")
    List<Billing> findByPatientEmailWithPatient(@Param("email") String email);

    // Count bills by payment status
    Long countByPaymentStatusIgnoreCase(String paymentStatus);

    // Calculate revenue from bills with a specific payment status
    @Query("SELECT COALESCE(SUM(b.totalAmount), 0) FROM Billing b " +
           "WHERE LOWER(b.paymentStatus) = LOWER(:status)")
    Double getTotalRevenueByPaymentStatus(
            @Param("status") String status);
}
