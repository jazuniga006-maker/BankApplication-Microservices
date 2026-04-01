package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import com.devsu.hackerearth.backend.account.exception.CustomException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.dto.AccountDto;
import com.devsu.hackerearth.backend.account.model.dto.PartialAccountDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;

@Service
public class AccountServiceImpl implements AccountService {

    private final AccountRepository accountRepository;
    private final TransactionService transactionService;

    public AccountServiceImpl(AccountRepository accountRepository, TransactionService transactionService) {
        this.accountRepository = accountRepository;
        this.transactionService = transactionService;
    }

    @Override
    public List<AccountDto> getAll() {
        return accountRepository.findAll()
                .stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public AccountDto getById(Long id) {
        return accountRepository.findById(id)
                .map(this::mapToDto)
                .orElse(null);
    }

    @Override
    @Transactional
    public AccountDto create(AccountDto accountDto) {

        if (accountRepository.existsByNumber(accountDto.getNumber())) {
            throw new CustomException("Ya existe una cuenta con el numero: " + accountDto.getNumber());
        }

        Account account = mapToEntity(accountDto);

        account.setId(null);

        Account saved = accountRepository.save(account);

        TransactionDto transaction = new TransactionDto();

        transaction.setAccountId(saved.getId());
        transaction.setAmount(saved.getInitialAmount());
        transaction.setBalance(saved.getInitialAmount());
        transaction.setType("ING");
        transaction.setDate(new Date());

        transactionService.create(transaction);

        return mapToDto(saved);
    }

    @Override
    public AccountDto update(AccountDto accountDto) {

        if (accountRepository.existsByNumberAndIdNot(accountDto.getNumber(), accountDto.getId())) {
            throw new CustomException("Ya existe una cuenta con el numero: " + accountDto.getNumber());
        }

        Account account = accountRepository.findById(accountDto.getId())
                .orElseThrow(() -> new CustomException("La cuenta no existe"));

        account.setNumber(accountDto.getNumber());
        account.setType(accountDto.getType());
        account.setActive(accountDto.isActive());
        account.setClientId(accountDto.getClientId());

        return mapToDto(accountRepository.save(account));

    }

    @Override
    public AccountDto partialUpdate(Long id, PartialAccountDto partialAccountDto) {
        return accountRepository.findById(id)
                .map(account -> {

                    account.setActive(partialAccountDto.isActive());

                    Account updated = accountRepository.save(account);

                    return mapToDto(updated);
                })
                .orElseThrow(() -> new CustomException("La cuenta no existe"));
    }

    @Override
    public void deleteById(Long id) {
        if (accountRepository.existsById(id)) {
            accountRepository.deleteById(id);
        }
    }

    private AccountDto mapToDto(Account account) {
        return new AccountDto(
                account.getId(),
                account.getNumber(),
                account.getType(),
                account.getInitialAmount(),
                account.isActive(),
                account.getClientId());
    }

    private Account mapToEntity(AccountDto dto) {
        Account account = new Account();

        account.setId(dto.getId());
        account.setNumber(dto.getNumber());
        account.setType(dto.getType());
        account.setInitialAmount(dto.getInitialAmount());
        account.setActive(dto.isActive());
        account.setClientId(dto.getClientId());

        return account;
    }

}
