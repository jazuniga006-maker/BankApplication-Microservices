package com.devsu.hackerearth.backend.account.service;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.account.client.ClientServiceFeign;
import com.devsu.hackerearth.backend.account.model.dto.ClientDto;

import feign.FeignException;

@Service
public class ClientServiceImpl implements ClientService {

    private final ClientServiceFeign clientServiceFeign;

    public ClientServiceImpl(ClientServiceFeign clientServiceFeign) {
        this.clientServiceFeign = clientServiceFeign;
    }

    @Override
    public ClientDto getById(Long clientId) {

        if (clientId == null) {
            return null;
        }

        try {
            return clientServiceFeign.getClientById(clientId);

        } catch (FeignException.NotFound e) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Cliente no encontrado");
        } catch (FeignException e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Error al validar cliente");
        }
    }

}
