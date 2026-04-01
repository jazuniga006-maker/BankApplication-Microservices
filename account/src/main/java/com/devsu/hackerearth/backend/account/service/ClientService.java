package com.devsu.hackerearth.backend.account.service;

import com.devsu.hackerearth.backend.account.model.dto.ClientDto;

public interface ClientService {

    public ClientDto getById(Long clientId);

}
