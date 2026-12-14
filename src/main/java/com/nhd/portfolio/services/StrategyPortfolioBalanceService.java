package com.nhd.portfolio.services;

import com.nhd.portfolio.dto.StrategyPortfolioBalancePayload;
import com.nhd.portfolio.models.StrategyPortfolioBalance;
import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyPortfolioBalanceRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import java.util.ArrayList;
import java.util.List;

@Service
@RequiredArgsConstructor
public class StrategyPortfolioBalanceService {

    private final StrategyPortfolioBalanceRepository repository;
    private final StrategyRunnerRepository strategyRunnerRepository;

    @Transactional(readOnly = true)
    public StrategyPortfolioBalancePayload getById(Long id) {
        return toPayload(findById(id));
    }

    @Transactional(readOnly = true)
    public List<StrategyPortfolioBalancePayload> getAll(Long strategyRunnerId) {
        List<StrategyPortfolioBalance> entities;
        if (strategyRunnerId == null) {
            entities = repository.findAll();
        } else {
            findStrategy(strategyRunnerId);
            entities = repository.findByStrategyRunnerId(strategyRunnerId);
        }
        return entities.stream().map(this::toPayload).toList();
    }

    @Transactional
    public StrategyPortfolioBalancePayload create(StrategyPortfolioBalancePayload request) {
        validate(request);
        if (request.getId() != null) {
            throw new IllegalArgumentException("A new record must not have an id");
        }
        StrategyPortfolioBalance entity = new StrategyPortfolioBalance();
        copyFields(request, entity);
        return toPayload(repository.save(entity));
    }

    @Transactional
    public StrategyPortfolioBalancePayload update(Long id, StrategyPortfolioBalancePayload request) {
        validate(request);
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new IllegalArgumentException("Record id must match the URL id");
        }
        StrategyPortfolioBalance entity = findById(id);
        copyFields(request, entity);
        return toPayload(repository.save(entity));
    }


    @Transactional
    public List<StrategyPortfolioBalancePayload> saveAll(List<StrategyPortfolioBalancePayload> requests) {
        if (requests == null) {
            throw new IllegalArgumentException("Records are required");
        }
        List<StrategyPortfolioBalance> entities = new ArrayList<>(requests.size());
        for (StrategyPortfolioBalancePayload request : requests) {
            validate(request);
            StrategyPortfolioBalance entity = request.getId() == null
                    ? new StrategyPortfolioBalance()
                    : findById(request.getId());
            copyFields(request, entity);
            entities.add(entity);
        }
        return repository.saveAll(entities).stream().map(this::toPayload).toList();
    }

    private StrategyPortfolioBalance findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("StrategyPortfolioBalance not found with id: " + id));
    }

    private StrategyRunner findStrategy(Long id) {
        return strategyRunnerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Strategy not found with id: " + id));
    }

    private void validate(StrategyPortfolioBalancePayload request) {
        if (request == null || request.getStrategyRunnerId() == null) {
            throw new IllegalArgumentException("strategyRunnerId is required");
        }
    }

    private void copyFields(StrategyPortfolioBalancePayload request, StrategyPortfolioBalance entity) {
        entity.setStrategyRunner(findStrategy(request.getStrategyRunnerId()));
        entity.setRebalanceDate(request.getRebalanceDate());
        entity.setBalance(request.getBalance());
        entity.setPortfolioValue(request.getPortfolioValue());
        entity.setSellValue(request.getSellValue());
        entity.setBuyValue(request.getBuyValue());
        entity.setExecutionDate(request.getExecutionDate());
        entity.setIncomingTickers(request.getIncomingTickers());
        entity.setOutgoingTickers(request.getOutgoingTickers());
    }

    private StrategyPortfolioBalancePayload toPayload(StrategyPortfolioBalance entity) {
        return StrategyPortfolioBalancePayload.builder()
                .id(entity.getId())
                .rebalanceDate(entity.getRebalanceDate())
                .balance(entity.getBalance())
                .portfolioValue(entity.getPortfolioValue())
                .sellValue(entity.getSellValue())
                .buyValue(entity.getBuyValue())
                .executionDate(entity.getExecutionDate())
                .incomingTickers(entity.getIncomingTickers())
                .outgoingTickers(entity.getOutgoingTickers())
                .strategyRunnerId(entity.getStrategyRunner().getId())
                .build();
    }
}
