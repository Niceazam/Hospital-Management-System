
package com.hospital.service;

import org.springframework.stereotype.Service;

import com.hospital.dto.DashboardResponse;
import com.hospital.repository.PatientRepository;
import com.hospital.repository.DoctorRepository;
import com.hospital.repository.AppointmentRepository;
import com.hospital.repository.BillingRepository;
import com.hospital.repository.PrescriptionRepository;
import com.hospital.repository.MedicalRecordRepository;

@Service
public class DashboardService {

    private final PatientRepository patientRepository;
    private final DoctorRepository doctorRepository;
    private final AppointmentRepository appointmentRepository;
    private final BillingRepository billingRepository;
    private final PrescriptionRepository prescriptionRepository;
    private final MedicalRecordRepository medicalRecordRepository;

    public DashboardService(
            PatientRepository patientRepository,
            DoctorRepository doctorRepository,
            AppointmentRepository appointmentRepository,
            BillingRepository billingRepository,
            PrescriptionRepository prescriptionRepository,
            MedicalRecordRepository medicalRecordRepository) {

        this.patientRepository = patientRepository;
        this.doctorRepository = doctorRepository;
        this.appointmentRepository = appointmentRepository;
        this.billingRepository = billingRepository;
        this.prescriptionRepository = prescriptionRepository;
        this.medicalRecordRepository = medicalRecordRepository;
    }

    public DashboardResponse getDashboardStatistics() {

        Long totalPatients = patientRepository.count();

        Long totalDoctors = doctorRepository.count();

        Long totalAppointments = appointmentRepository.count();

        Long totalPrescriptions = prescriptionRepository.count();

        Long totalMedicalRecords = medicalRecordRepository.count();

        Double totalRevenue =
                billingRepository.getTotalRevenueByPaymentStatus("PAID");

        Long pendingBills =
                billingRepository.countByPaymentStatusIgnoreCase("PENDING");

        return new DashboardResponse(
                totalPatients,
                totalDoctors,
                totalAppointments,
                totalPrescriptions,
                totalMedicalRecords,
                totalRevenue,
                pendingBills
        );
    }
}
