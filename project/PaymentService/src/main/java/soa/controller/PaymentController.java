package soa.controller;

import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import soa.model.Payment;
import soa.service.PaymentService;

@RestController
@RequestMapping("api")
public class PaymentController {

    PaymentService PS;

    public PaymentController(PaymentService PS)
    {
        this.PS = PS;
    }

    @PostMapping("payments")
    public Object makePayment(@RequestBody Payment payment)
    {
        return PS.makePayment(payment);
    }
}