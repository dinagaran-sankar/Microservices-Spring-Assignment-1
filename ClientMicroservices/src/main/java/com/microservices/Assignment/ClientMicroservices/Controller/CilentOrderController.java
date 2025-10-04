package com.microservices.Assignment.ClientMicroservices.Controller;

import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

@RestController
@RequestMapping("/order")
public class CilentOrderController {

    @GetMapping("/orderUser")
    public String getOrders()
    {
        return "API Order User Details using Redis Rate Limiter";
    }
}
