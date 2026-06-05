package com.maday.bnpl.payment.application;

import com.maday.bnpl.common.exception.DuplicateRequestException;
import com.maday.bnpl.payment.domain.Payment;
import com.maday.bnpl.payment.domain.PaymentStatus;
import com.maday.bnpl.payment.infrastructure.PaymentRepository;
import com.maday.bnpl.common.event.PaymentRequestedEvent;
import com.maday.bnpl.payment.web.PaymentRequest;
import org.springframework.context.ApplicationEventPublisher;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;

@Service
public class PaymentService {

    private final PaymentRepository paymentRepository;
    private final OrderClient orderClient;
    private final ApplicationEventPublisher publisher;
    private final IdempotencyService idempotencyService;

    public PaymentService(PaymentRepository paymentRepository, OrderClient orderClient, ApplicationEventPublisher publisher, IdempotencyService idempotencyService) {
        this.paymentRepository = paymentRepository;
        this.orderClient = orderClient;
        this.publisher = publisher;
        this.idempotencyService = idempotencyService;
    }


    @Transactional
    public Payment requestPayment(String idempotencyKey, PaymentRequest request) throws DuplicateRequestException {

        String redisKey = "payment:idempotency:" + idempotencyKey;

        // Redis guard (FAST)
        if (!idempotencyService.tryAcquire(redisKey)) {
            throw new DuplicateRequestException("Duplicate request");
        }

        // Check if this request has been seen before
        var existingPayment = paymentRepository.findByIdempotencyKey(idempotencyKey);

        if (existingPayment.isPresent()) {
            Payment payment = existingPayment.get();

            // If it's already completed, do nothing (or return the payment details to the caller)
            if (payment.getStatus() == PaymentStatus.SUCCESS || payment.getStatus() == PaymentStatus.FAILED) {
                return payment;
            }

            // If it's still PENDING, a duplicate request arrived while the first event is processing
            throw new DuplicateRequestException("Payment is already being processed for this request.");
        }

        Long userId;
        BigDecimal amount;

        switch (request.purpose()) {

            case ORDER -> {
                var order = orderClient.getOrderById(Long.parseLong(request.referenceId()));

                if (order == null) {
                    throw new IllegalArgumentException("Invalid order reference");
                }

                userId = order.userId();
                amount = order.amount();
            }

            case TOP_UP -> // In real app → comes from request / gateway
                    throw new UnsupportedOperationException("TOP_UP flow not implemented yet");

            case REFUND -> throw new UnsupportedOperationException("REFUND flow not implemented yet");

            case ADJUSTMENT -> throw new UnsupportedOperationException("ADJUSTMENT flow not implemented yet");

            default -> throw new IllegalStateException("Unexpected value: " + request.purpose());
        }

        var payment = Payment.create(
                userId,
                amount,
                request.purpose(),
                request.referenceId(),
                idempotencyKey
        );

        paymentRepository.save(payment);


        publisher.publishEvent(
                new PaymentRequestedEvent(
                        payment.getId(),
                        payment.getUserId(),
                        payment.getAmount(),
                        payment.getPurpose().name(),
                        payment.getReferenceId()
                )
        );

        return payment;
    }

    public Payment get(Long id) {
        return this.paymentRepository.getReferenceById(id);
    }
}
