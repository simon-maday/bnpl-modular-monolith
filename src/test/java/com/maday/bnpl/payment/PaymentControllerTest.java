package com.maday.bnpl.payment;

import com.maday.bnpl.payment.application.PaymentService;
import com.maday.bnpl.payment.domain.Payment;
import com.maday.bnpl.payment.domain.PaymentPurpose;
import com.maday.bnpl.payment.web.PaymentController;
import com.maday.bnpl.payment.web.PaymentRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.webmvc.test.autoconfigure.WebMvcTest;
import org.springframework.http.MediaType;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;
import tools.jackson.databind.ObjectMapper;

import java.math.BigDecimal;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.*;
import static org.mockito.BDDMockito.given;
import static org.mockito.Mockito.verify;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@WebMvcTest(PaymentController.class)
public class PaymentControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PaymentService paymentService;

    @Autowired
    private ObjectMapper objectMapper;

    @Test
    void shouldRequestPaymentSuccessfully() throws Exception {
        // given
        PaymentRequest request = new PaymentRequest(
                1L,
                new BigDecimal("100.00"),
                PaymentPurpose.ORDER,
                "1"
        );

        var payment = Payment.create(request.userId(), request.amount(), request.purpose(),request.referenceId(), "abc-123");

        given(paymentService.requestPayment(anyString(), any()))
                .willReturn(payment);

        // when + then
        mockMvc.perform(post("/api/v1/payments")
                        .header("Idempotency-Key", "abc-123")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("PENDING"));;

        verify(paymentService)
                .requestPayment(eq("abc-123"), any());
    }

    @Test
    void shouldGetPaymentById() throws Exception {
        var payment = Payment.create(1L, new BigDecimal("100.00"), PaymentPurpose.ORDER, UUID.randomUUID().toString(), "abc-123");

        given(paymentService.get(1L)).willReturn(payment);

        mockMvc.perform(get("/api/v1/payments/1"))
                .andExpect(status().isOk());

        verify(paymentService).get(1L);
    }

    @Test
    void shouldFailWhenIdempotencyKeyMissing() throws Exception {
        PaymentRequest request = new PaymentRequest(
                1L,
                new BigDecimal("100.00"),
                PaymentPurpose.ORDER,
                "1"
        );

        mockMvc.perform(post("/api/v1/payments")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());
    }
}
