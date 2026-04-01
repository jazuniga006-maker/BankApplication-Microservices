package com.devsu.hackerearth.backend.client.service;

import java.util.List;
import java.util.stream.Collectors;

import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import com.devsu.hackerearth.backend.client.exception.CustomException;
import com.devsu.hackerearth.backend.client.model.Client;
import com.devsu.hackerearth.backend.client.model.dto.ClientDto;
import com.devsu.hackerearth.backend.client.model.dto.PartialClientDto;
import com.devsu.hackerearth.backend.client.repository.ClientRepository;

import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker;
import io.github.resilience4j.retry.annotation.Retry;
import lombok.extern.slf4j.Slf4j;

@Service
@Slf4j
public class ClientServiceImpl implements ClientService {

	private final ClientRepository clientRepository;
	private final PasswordEncoder passwordEncoder;

	public ClientServiceImpl(ClientRepository clientRepository, PasswordEncoder passwordEncoder) {
		this.clientRepository = clientRepository;
		this.passwordEncoder = passwordEncoder;
	}

	@Override
	@CircuitBreaker(name = "clientService", fallbackMethod = "getEmptyList")
	@Retry(name = "clientService", fallbackMethod = "getEmptyList")
	public List<ClientDto> getAll() {
		return clientRepository.findAll()
				.stream()
				.map(this::mapToDto)
				.collect(Collectors.toList());
	}

	public List<ClientDto> getEmptyList(Throwable e) {
		log.error("CircuitBreaker", e.getMessage());
		return List.of();
	}

	@Override
	public ClientDto getById(Long id) {
		return clientRepository.findById(id)
				.map(this::mapToDto)
				.orElse(null);
	}

	@Override
	public ClientDto create(ClientDto clientDto) {

		if (clientRepository.existsByDni(clientDto.getDni())) {
			throw new CustomException("Ya existe un cliente con DNI: " + clientDto.getDni());
		}

		Client client = mapToEntity(clientDto);

		client.setId(null);
		client.setPassword(passwordEncoder.encode(client.getPassword()));

		Client saved = clientRepository.save(client);

		return mapToDto(saved);
	}

	@Override
	public ClientDto update(ClientDto clientDto) {

		return clientRepository.findById(clientDto.getId())
				.map(client -> {

					client.setName(clientDto.getName());
					client.setPassword(passwordEncoder.encode(clientDto.getPassword()));
					client.setGender(clientDto.getGender());
					client.setAge(clientDto.getAge());
					client.setAddress(clientDto.getAddress());
					client.setPhone(clientDto.getPhone());

					Client update = clientRepository.save(client);

					return mapToDto(update);
				})
				.orElseThrow(() -> new CustomException("Cliente no existe"));

	}

	@Override
	public ClientDto partialUpdate(Long id, PartialClientDto partialClientDto) {
		return clientRepository.findById(id)
				.map(client -> {
					client.setActive(partialClientDto.isActive());

					Client updated = clientRepository.save(client);

					return mapToDto(updated);
				})
				.orElseThrow(() -> new CustomException("Cliente no existe"));
	}

	@Override
	public void deleteById(Long id) {
		if (clientRepository.existsById(id)) {
			clientRepository.deleteById(id);
		}
	}

	private ClientDto mapToDto(Client client) {
		return new ClientDto(
				client.getId(),
				client.getDni(),
				client.getName(),
				client.getPassword(),
				client.getGender(),
				client.getAge(),
				client.getAddress(),
				client.getPhone(),
				client.isActive());
	}

	private Client mapToEntity(ClientDto dto) {
		Client client = new Client();

		client.setId(dto.getId());
		client.setDni(dto.getDni());
		client.setName(dto.getName());
		client.setPassword(dto.getPassword());
		client.setGender(dto.getGender());
		client.setAge(dto.getAge());
		client.setAddress(dto.getAddress());
		client.setPhone(dto.getPhone());
		client.setActive(dto.isActive());

		return client;
	}
}
