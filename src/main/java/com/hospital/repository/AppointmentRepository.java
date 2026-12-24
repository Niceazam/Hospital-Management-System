
package com.hospital.repository;

import java.util.List;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.EntityGraph;
import java.util.Optional;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import com.hospital.entity.Appointment;

@Repository
public interface AppointmentRepository extends JpaRepository<Appointment, Long> {

	// 1. Get all appointments with patient and doctor details
	@Query("SELECT a FROM Appointment a " + "JOIN FETCH a.patient " + "JOIN FETCH a.doctor")
	List<Appointment> findAllWithPatientAndDoctor();

	// 2. Get appointment by ID with patient and doctor details
	@Query("SELECT a FROM Appointment a " + "JOIN FETCH a.patient " + "JOIN FETCH a.doctor " + "WHERE a.id = :id")
	Optional<Appointment> findByIdWithPatientAndDoctor(@Param("id") Long id);

	// 3. Check whether doctor already has an active appointment
	@Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " + "FROM Appointment a "
			+ "WHERE a.doctor.id = :doctorId " + "AND a.appointmentDate = :date " + "AND a.appointmentTime = :time "
			+ "AND UPPER(a.status) <> 'CANCELLED'")
	boolean existsActiveDoctorAppointment(@Param("doctorId") Long doctorId, @Param("date") String date,
			@Param("time") String time);

	// 4. Check whether patient already has an active appointment
	@Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " + "FROM Appointment a "
			+ "WHERE a.patient.id = :patientId " + "AND a.appointmentDate = :date " + "AND a.appointmentTime = :time "
			+ "AND UPPER(a.status) <> 'CANCELLED'")
	boolean existsActivePatientAppointment(@Param("patientId") Long patientId, @Param("date") String date,
			@Param("time") String time);

	// 5. Search appointments by status
	@Query("SELECT a FROM Appointment a " + "JOIN FETCH a.patient " + "JOIN FETCH a.doctor "
			+ "WHERE a.status = :status")
	List<Appointment> findByStatusWithPatientAndDoctor(@Param("status") String status);

	// 6. Get logged-in patient's appointments
	@Query("SELECT a FROM Appointment a " + "JOIN FETCH a.patient " + "JOIN FETCH a.doctor "
			+ "WHERE a.patient.email = :email")
	List<Appointment> findByPatientEmailWithPatientAndDoctor(@Param("email") String email);

	// 7. Get logged-in doctor's appointments
	@Query("SELECT a FROM Appointment a " + "JOIN FETCH a.patient " + "JOIN FETCH a.doctor "
			+ "WHERE a.doctor.email = :doctorEmail")
	List<Appointment> findByDoctorEmailWithPatientAndDoctor(@Param("doctorEmail") String doctorEmail);

	// 8. Find appointments eligible for reminder emails
	@Query("SELECT a FROM Appointment a " + "JOIN FETCH a.patient " + "JOIN FETCH a.doctor "
			+ "WHERE a.appointmentDate = :tomorrow " + "AND a.status = 'BOOKED' " + "AND a.reminderSent = false")
	List<Appointment> findAppointmentsForReminder(@Param("tomorrow") String tomorrow);

	@Override
	@EntityGraph(attributePaths = { "patient", "doctor" })
	Page<Appointment> findAll(Pageable pageable);

	// Check whether a doctor has an appointment with a patient
	@Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END " + "FROM Appointment a "
			+ "WHERE a.doctor.email = :doctorEmail " + "AND a.patient.id = :patientId")
	boolean existsByDoctorEmailAndPatientId(@Param("doctorEmail") String doctorEmail,
			@Param("patientId") Long patientId);

}
