package com.hospital.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import com.hospital.entity.MedicalRecord;

public interface MedicalRecordRepository extends JpaRepository<MedicalRecord, Long> {

	@Query("SELECT m FROM MedicalRecord m JOIN FETCH m.patient")
	List<MedicalRecord> findAllWithPatient();

	@Query("SELECT m FROM MedicalRecord m JOIN FETCH m.patient WHERE m.id = :id")
	Optional<MedicalRecord> findByIdWithPatient(@Param("id") Long id);

	@Query("SELECT m FROM MedicalRecord m " + "JOIN FETCH m.patient " + "WHERE m.patient.id = :patientId")
	List<MedicalRecord> findByPatientIdWithPatient(@Param("patientId") Long patientId);

	@Query(value = "SELECT m FROM MedicalRecord m JOIN FETCH m.patient", countQuery = "SELECT COUNT(m) FROM MedicalRecord m")
	Page<MedicalRecord> findAllWithPatient(Pageable pageable);

	@Query("SELECT m FROM MedicalRecord m JOIN FETCH m.patient WHERE m.patient.email = :email")
	List<MedicalRecord> findByPatientEmailWithPatient(@Param("email") String email);
}