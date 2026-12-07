package com.example.demo_examenfinal_2025_2;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;

@FeignClient(name = "service-employee-hr")
public interface ServiceBuscarClient {

    @GetMapping("/rh/empleado/")
    String listar();

}

