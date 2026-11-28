package soa.service;

import java.util.HashMap;
import java.util.Map;

import org.springframework.stereotype.Service;

import soa.model.Payment;
import soa.repository.PaymentRepository;

@Service
public class PaymentService {

    PaymentRepository PR;

    public PaymentService(PaymentRepository PR)
    {
        this.PR = PR;
    }

    public Object makePayment(Payment payment)
    {
        Map<String, Object> response = new HashMap<>();

        try
        {
            payment.setStatus("SUCCESS");

            PR.save(payment);

            response.put("code", 200);
            response.put("paymentId", payment.getPaymentId());
            response.put("status", "payment successful");
        }
        catch(Exception e)
        {
            response.put("code", 500);
            response.put("message", e.getMessage());
        }

        return response;
    }
}