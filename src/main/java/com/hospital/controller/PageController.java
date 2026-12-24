
package com.hospital.controller;

import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;

@Controller
public class PageController {

    @GetMapping({"/", "/login"})
    public String loginPage() {
        return "login";
    }

    @GetMapping("/dashboard")
    public String dashboardPage() {
        return "dashboard";
    }

    @GetMapping("/patients")
    public String patientsPage() {
        return "patients";
    }

    @GetMapping("/doctors")
    public String doctorsPage() {
        return "doctors";
    }

    @GetMapping("/appointments")
    public String appointmentsPage() {
        return "appointments";
    }

    @GetMapping("/billings")
    public String billings() {
        return "billings";
    }

    @GetMapping("/medical-records")
    public String medicalRecords() {
        return "medical-records";
    }

    @GetMapping("/prescriptions")
    public String prescriptionsPage() {
        return "prescriptions";
    }
}
