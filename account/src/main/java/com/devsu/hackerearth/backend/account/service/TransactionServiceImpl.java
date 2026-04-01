package com.devsu.hackerearth.backend.account.service;

import java.util.Date;
import java.util.List;
import java.util.stream.Collectors;

import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;

import com.devsu.hackerearth.backend.account.exception.CustomException;
import com.devsu.hackerearth.backend.account.model.Account;
import com.devsu.hackerearth.backend.account.model.Transaction;
import com.devsu.hackerearth.backend.account.model.dto.BankStatementDto;
import com.devsu.hackerearth.backend.account.model.dto.ClientDto;
import com.devsu.hackerearth.backend.account.model.dto.TransactionDto;
import com.devsu.hackerearth.backend.account.repository.AccountRepository;
import com.devsu.hackerearth.backend.account.repository.TransactionRepository;

@Service
public class TransactionServiceImpl implements TransactionService {

    private final TransactionRepository transactionRepository;
    private final AccountRepository accountRepository;
    private final ClientService clientService;

    public TransactionServiceImpl(TransactionRepository transactionRepository, AccountRepository accountRepository,
            ClientService clientService) {
        this.transactionRepository = transactionRepository;
        this.accountRepository = accountRepository;
        this.clientService = clientService;
    }

    @Override
    public List<TransactionDto> getAll() {
        return transactionRepository.findAll().stream()
                .map(this::mapToDto)
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getById(Long id) {
        return transactionRepository.findById(id)
                .map(this::mapToDto)
                .orElse(null);
    }

    @Override
    @Transactional
    public TransactionDto create(TransactionDto transactionDto) {

        Account account = accountRepository.findByIdForUpdate(transactionDto.getAccountId())
                .orElseThrow(() -> new ResponseStatusException(HttpStatus.NOT_FOUND, "Cuenta no encontrada"));

        if (!account.isActive()) {
            throw new CustomException("Cuenta inactiva");
        }

        ClientDto client = clientService.getById(account.getClientId());

        if (!client.isActive()) {
            throw new CustomException("Cliente inactivo");
        }

        double currentBalance = 0d;

        TransactionDto lastTx = getLastByAccountId(account.getId());

        if (lastTx != null) {
            currentBalance = lastTx.getBalance();
        }

        double newBalance = currentBalance + transactionDto.getAmount();

        if (transactionDto.getAmount() < 0 && newBalance < 0) {
            throw new CustomException("Saldo no disponible");
        }

        Transaction transaction = new Transaction();

        transaction.setDate(new Date());
        transaction.setType(transactionDto.getType());
        transaction.setAmount(transactionDto.getAmount());
        transaction.setBalance(newBalance);
        transaction.setAccountId(account.getId());

        Transaction saved = transactionRepository.save(transaction);

        account.setInitialAmount(newBalance);

        accountRepository.save(account);

        return mapToDto(saved);

    }

    @Override
    public List<BankStatementDto> getAllByAccountClientIdAndDateBetween(Long clientId, Date dateTransactionStart,
            Date dateTransactionEnd) {

        ClientDto client = clientService.getById(clientId);

        List<Account> accounts = accountRepository.findByClientId(clientId);

        return accounts.stream()
                .flatMap(account -> {

                    List<Transaction> transactions = transactionRepository.findByAccountIdAndDateBetween(
                            account.getId(), dateTransactionStart, dateTransactionEnd);

                    if (transactions.isEmpty()) {

                        return List.of(
                                new BankStatementDto(
                                        new Date(),
                                        client.getName(),
                                        account.getNumber(),
                                        account.getType(),
                                        account.getInitialAmount(),
                                        account.isActive(),
                                        "SIN MOVIMIENTOS",
                                        0.0,
                                        account.getInitialAmount()))
                                .stream();
                    }

                    return transactions.stream()
                            .map(transaction -> new BankStatementDto(
                                    transaction.getDate(),
                                    client.getName(),
                                    account.getNumber(),
                                    account.getType(),
                                    account.getInitialAmount(),
                                    account.isActive(),
                                    transaction.getType(),
                                    transaction.getAmount(),
                                    transaction.getBalance()));
                })
                .collect(Collectors.toList());
    }

    @Override
    public TransactionDto getLastByAccountId(Long accountId) {
        return transactionRepository.findFirstByAccountIdOrderByDateDesc(accountId)
                .map(this::mapToDto)
                .orElse(null);
    }

    private TransactionDto mapToDto(Transaction transaction) {
        return new TransactionDto(
                transaction.getId(),
                transaction.getDate(),
                transaction.getType(),
                transaction.getAmount(),
                transaction.getBalance(),
                transaction.getAccountId());
    }
}
