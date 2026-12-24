
package com.hospital.repository;

import java.util.List;
import java.util.Optional;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.entity.Prescription;

public interface PrescriptionRepository extends JpaRepository<Prescription, Long> {

	@Query("SELECT p FROM Prescription p " + "JOIN FETCH p.patient " + "JOIN FETCH p.doctor")
	List<Prescription> findAllWithPatientAndDoctor();

	@Query("SELECT p FROM Prescription p " + "JOIN FETCH p.patient " + "JOIN FETCH p.doctor " + "WHERE p.id = :id")
	Optional<Prescription> findByIdWithPatientAndDoctor(@Param("id") Long id);

	@Query("SELECT p FROM Prescription p " + "JOIN FETCH p.patient " + "JOIN FETCH p.doctor "
			+ "WHERE p.patient.id = :patientId")
	List<Prescription> findByPatientIdWithPatientAndDoctor(@Param("patientId") Long patientId);

	@Query("SELECT p FROM Prescription p " + "JOIN FETCH p.patient " + "JOIN FETCH p.doctor "
			+ "WHERE p.patient.email = :email")
	List<Prescription> findByPatientEmailWithPatientAndDoctor(@Param("email") String email);

	@Query(value = "SELECT p FROM Prescription p " + "JOIN FETCH p.patient "
			+ "JOIN FETCH p.doctor", countQuery = "SELECT COUNT(p) FROM Prescription p")
	Page<Prescription> findAllWithPatientAndDoctor(Pageable pageable);

	@Query("SELECT p FROM Prescription p " + "JOIN FETCH p.patient " + "JOIN FETCH p.doctor "
			+ "WHERE p.patient.id = :patientId " + "AND p.doctor.email = :doctorEmail")
	List<Prescription> findByPatientIdAndDoctorEmail(@Param("patientId") Long patientId,
			@Param("doctorEmail") String doctorEmail);
}
