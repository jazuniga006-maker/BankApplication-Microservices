package com.devsu.hackerearth.backend.account.client;

import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;

import com.devsu.hackerearth.backend.account.model.dto.ClientDto;

@FeignClient(name = "client", url = "http://localhost:8001")
public interface ClientServiceFeign {

    @GetMapping("/api/clients/{id}")
    ClientDto getClientById(@PathVariable("id") Long id);

}
