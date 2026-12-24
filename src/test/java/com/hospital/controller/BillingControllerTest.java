
package com.hospital.controller;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.when;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.context.annotation.ComponentScan;
import org.springframework.context.annotation.FilterType;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;
import org.springframework.data.domain.Sort;
import org.springframework.http.MediaType;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import com.hospital.entity.Billing;
import com.hospital.security.JwtAuthenticationFilter;
import com.hospital.service.BillingService;

@WebMvcTest(
    controllers = BillingController.class,
    excludeFilters = @ComponentScan.Filter(
        type = FilterType.ASSIGNABLE_TYPE,
        classes = JwtAuthenticationFilter.class
    )
)
@AutoConfigureMockMvc(addFilters = false)
class BillingControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private BillingService billingService;

    private static final String PATIENT_EMAIL = "patient2@hospital.com";

    // Patient authentication
    private UsernamePasswordAuthenticationToken patientAuthentication() {

        return new UsernamePasswordAuthenticationToken(
            PATIENT_EMAIL,
            null,
            List.of(new SimpleGrantedAuthority("ROLE_PATIENT"))
        );
    }

    // Sample billing data
    private Billing createBilling() {

        Billing billing = new Billing();

        billing.setId(1L);
        billing.setTotalAmount(1500.0);
        billing.setPaymentStatus("PAID");
        billing.setPaymentDate(LocalDate.of(2026, 12, 10));

        return billing;
    }

    // Test 1: Create bill
    @Test
    void testSaveBilling() throws Exception {

        Billing billing = createBilling();

        when(billingService.createBilling(any()))
            .thenReturn(billing);

        String requestJson =
            "{"
            + "\"patientId\":3,"
            + "\"totalAmount\":1500.0,"
            + "\"paymentStatus\":\"PAID\","
            + "\"paymentDate\":\"2026-12-10\""
            + "}";

        mockMvc.perform(post("/api/billings")
                .contentType(MediaType.APPLICATION_JSON)
                .content(requestJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.totalAmount").value(1500.0))
            .andExpect(jsonPath("$.paymentStatus").value("PAID"));

        verify(billingService).createBilling(any());
    }

    // Test 2: Get all bills
    @Test
    void testGetAllBillings() throws Exception {

        Billing billing = createBilling();

        when(billingService.getAllBillings())
            .thenReturn(List.of(billing));

        mockMvc.perform(get("/api/billings"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].paymentStatus").value("PAID"));
    }

    // Test 3: Get bill by ID
    @Test
    void testGetBillingById() throws Exception {

        Billing billing = createBilling();

        when(billingService.getBillingById(1L))
            .thenReturn(billing);

        mockMvc.perform(get("/api/billings/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.totalAmount").value(1500.0));
    }

    // Test 4: Update bill
    @Test
    void testUpdateBilling() throws Exception {

        Billing billing = createBilling();

        when(billingService.updateBilling(
            eq(1L),
            any(Billing.class)
        )).thenReturn(billing);

        String billingJson =
            "{"
            + "\"id\":1,"
            + "\"totalAmount\":1500.0,"
            + "\"paymentStatus\":\"PAID\","
            + "\"paymentDate\":\"2026-12-10\""
            + "}";

        mockMvc.perform(put("/api/billings/1")
                .contentType(MediaType.APPLICATION_JSON)
                .content(billingJson))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.id").value(1))
            .andExpect(jsonPath("$.paymentStatus").value("PAID"));
    }

    // Test 5: Delete bill
    @Test
    void testDeleteBilling() throws Exception {

        mockMvc.perform(delete("/api/billings/1"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$").value("Bill deleted successfully"));

        verify(billingService).deleteBilling(1L);
    }

    // Test 6: Search bills by payment status
    @Test
    void testGetBillingsByPaymentStatus() throws Exception {

        Billing billing = createBilling();

        when(billingService.getBillingsByPaymentStatus("PAID"))
            .thenReturn(List.of(billing));

        mockMvc.perform(get("/api/billings/search")
                .param("status", "PAID"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].paymentStatus").value("PAID"));
    }

    // Test 7: Get bills with pagination
    @Test
    void testGetBillingsWithPagination() throws Exception {

        Billing billing = createBilling();

        Pageable pageable = PageRequest.of(
            0,
            5,
            Sort.by("id").ascending()
        );

        Page<Billing> page = new PageImpl<>(
            List.of(billing),
            pageable,
            1
        );

        when(billingService.getAllBillings(any(Pageable.class)))
            .thenReturn(page);

        mockMvc.perform(get("/api/billings/page")
                .param("page", "0")
                .param("size", "5")
                .param("sortBy", "id"))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$.content[0].id").value(1))
            .andExpect(jsonPath("$.totalElements").value(1));
    }

    // Test 8: Get logged-in patient's bills
    @Test
    void testGetMyBillings() throws Exception {

        Billing billing = createBilling();

        when(billingService.getMyBillings(PATIENT_EMAIL))
            .thenReturn(List.of(billing));

        mockMvc.perform(get("/api/billings/my-billings")
                .principal(patientAuthentication()))
            .andExpect(status().isOk())
            .andExpect(jsonPath("$[0].id").value(1))
            .andExpect(jsonPath("$[0].paymentStatus").value("PAID"));

        verify(billingService).getMyBillings(PATIENT_EMAIL);
    }
}
