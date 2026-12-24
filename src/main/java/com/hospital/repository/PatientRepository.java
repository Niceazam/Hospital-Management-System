
package com.hospital.repository;

import java.util.List;

import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import com.hospital.entity.Patient;
import java.util.Optional;

public interface PatientRepository extends JpaRepository<Patient, Long> {
	List<Patient> findByNameContainingIgnoreCase(String name);

	Page<Patient> findAll(Pageable pageable);

	Optional<Patient> findByEmail(String email);
}
