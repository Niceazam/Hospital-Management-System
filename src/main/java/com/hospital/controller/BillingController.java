
package com.hospital.controller;
import jakarta.validation.Valid;
import org.springframework.security.core.Authentication;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import java.util.List;
import com.hospital.dto.BillingRequest;
import org.springframework.web.bind.annotation.*;

import com.hospital.entity.Billing;
import com.hospital.service.BillingService;
import org.springframework.security.access.prepost.PreAuthorize;
@RestController
@RequestMapping("/api/billings")
public class BillingController {

    private final BillingService billingService;

    public BillingController(BillingService billingService) {
        this.billingService = billingService;
    }

    // Create bill
    @PreAuthorize("hasRole('ADMIN')")
    @PostMapping
    public Billing saveBilling(@Valid @RequestBody BillingRequest request) {
        return billingService.createBilling(request);
    }

    // Get all bills
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping
    public List<Billing> getAllBillings() {
        return billingService.getAllBillings();
    }

    // Get bill by ID
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/{id}")
    public Billing getBillingById(@PathVariable Long id) {
        return billingService.getBillingById(id);
    }

    // Update bill
    @PreAuthorize("hasRole('ADMIN')")
    @PutMapping("/{id}")
    public Billing updateBilling(
            @PathVariable Long id,
            @Valid @RequestBody Billing billing) {
        return billingService.updateBilling(id, billing);
    }

    // Delete bill
    @PreAuthorize("hasRole('ADMIN')")
    @DeleteMapping("/{id}")
    public String deleteBilling(@PathVariable Long id) {
        billingService.deleteBilling(id);
        return "Bill deleted successfully";
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/search")
    public List<Billing> getBillingsByPaymentStatus(
            @RequestParam String status) {
        return billingService.getBillingsByPaymentStatus(status);
    }
    @PreAuthorize("hasRole('ADMIN')")
    @GetMapping("/page")
    public Page<Billing> getBillingsWithPagination(
            @RequestParam(defaultValue = "0") int page,
            @RequestParam(defaultValue = "5") int size,
            @RequestParam(defaultValue = "id") String sortBy) {

        Pageable pageable = PageRequest.of(
                page, size, Sort.by(sortBy).ascending());

        return billingService.getAllBillings(pageable);
    }
    @GetMapping("/my-billings")
    @PreAuthorize("hasRole('PATIENT')")
    public List<Billing> getMyBillings(Authentication authentication) {

        String patientEmail = authentication.getName();

        return billingService.getMyBillings(patientEmail);
    }
}
