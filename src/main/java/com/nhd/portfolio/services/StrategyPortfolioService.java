package com.nhd.portfolio.services;

import com.nhd.portfolio.dto.StrategyPortfolioPayload;
import com.nhd.portfolio.models.StrategyPortfolio;
import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyPortfolioRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StrategyPortfolioService {

    private final StrategyPortfolioRepository repository;
    private final StrategyRunnerRepository strategyRunnerRepository;

    @Transactional(readOnly = true)
    public StrategyPortfolioPayload getById(Long id) {
        return toPayload(findById(id));
    }

    @Transactional(readOnly = true)
    public List<StrategyPortfolioPayload> getAll(Long strategyRunnerId) {
        List<StrategyPortfolio> entities;
        if (strategyRunnerId == null) {
            entities = repository.findAll();
        } else {
            findStrategy(strategyRunnerId);
            entities = repository.findByStrategyRunnerId(strategyRunnerId);
        }
        return entities.stream().map(this::toPayload).toList();
    }

    @Transactional
    public StrategyPortfolioPayload create(StrategyPortfolioPayload request) {
        validate(request);
        if (request.getId() != null) {
            throw new IllegalArgumentException("A new record must not have an id");
        }
        StrategyPortfolio entity = new StrategyPortfolio();
        copyFields(request, entity);
        return toPayload(repository.save(entity));
    }

    @Transactional
    public StrategyPortfolioPayload update(Long id, StrategyPortfolioPayload request) {
        validate(request);
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new IllegalArgumentException("Record id must match the URL id");
        }
        StrategyPortfolio entity = findById(id);
        copyFields(request, entity);
        return toPayload(repository.save(entity));
    }

    private StrategyPortfolio findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("StrategyPortfolio not found with id: " + id));
    }

    private StrategyRunner findStrategy(Long id) {
        return strategyRunnerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Strategy not found with id: " + id));
    }

    private void validate(StrategyPortfolioPayload request) {
        if (request == null || request.getStrategyRunnerId() == null) {
            throw new IllegalArgumentException("strategyRunnerId is required");
        }
    }

    private void copyFields(StrategyPortfolioPayload request, StrategyPortfolio entity) {
        entity.setStrategyRunner(findStrategy(request.getStrategyRunnerId()));
        entity.setStockName(request.getStockName());
        entity.setQuantity(request.getQuantity());
        entity.setAveragePrice(request.getAveragePrice());
        entity.setRebalanceDate(request.getRebalanceDate());
        entity.setExecutionDate(request.getExecutionDate());
    }

    private StrategyPortfolioPayload toPayload(StrategyPortfolio entity) {
        return StrategyPortfolioPayload.builder()
                .id(entity.getId())
                .stockName(entity.getStockName())
                .quantity(entity.getQuantity())
                .averagePrice(entity.getAveragePrice())
                .rebalanceDate(entity.getRebalanceDate())
                .executionDate(entity.getExecutionDate())
                .strategyRunnerId(entity.getStrategyRunner().getId())
                .build();
    }
}
