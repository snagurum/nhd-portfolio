package com.nhd.portfolio.services;

import com.nhd.portfolio.dto.StrategyTradePayload;
import com.nhd.portfolio.models.StrategyTrade;
import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyTradeRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StrategyTradeService {

    private final StrategyTradeRepository repository;
    private final StrategyRunnerRepository strategyRunnerRepository;

    @Transactional(readOnly = true)
    public StrategyTradePayload getById(Long id) {
        return toPayload(findById(id));
    }

    @Transactional(readOnly = true)
    public List<StrategyTradePayload> getAll(Long strategyRunnerId) {
        List<StrategyTrade> entities;
        if (strategyRunnerId == null) {
            entities = repository.findAll();
        } else {
            findStrategy(strategyRunnerId);
            entities = repository.findByStrategyRunnerId(strategyRunnerId);
        }
        return entities.stream().map(this::toPayload).toList();
    }

    @Transactional
    public StrategyTradePayload create(StrategyTradePayload request) {
        validate(request);
        if (request.getId() != null) {
            throw new IllegalArgumentException("A new record must not have an id");
        }
        StrategyTrade entity = new StrategyTrade();
        copyFields(request, entity);
        return toPayload(repository.save(entity));
    }

    @Transactional
    public StrategyTradePayload update(Long id, StrategyTradePayload request) {
        validate(request);
        if (request.getId() != null && !id.equals(request.getId())) {
            throw new IllegalArgumentException("Record id must match the URL id");
        }
        StrategyTrade entity = findById(id);
        copyFields(request, entity);
        return toPayload(repository.save(entity));
    }

    private StrategyTrade findById(Long id) {
        return repository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("StrategyTrade not found with id: " + id));
    }

    private StrategyRunner findStrategy(Long id) {
        return strategyRunnerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException("Strategy not found with id: " + id));
    }

    private void validate(StrategyTradePayload request) {
        if (request == null || request.getStrategyRunnerId() == null) {
            throw new IllegalArgumentException("strategyRunnerId is required");
        }
    }

    private void copyFields(StrategyTradePayload request, StrategyTrade entity) {
        entity.setStrategyRunner(findStrategy(request.getStrategyRunnerId()));
        entity.setStockName(request.getStockName());
        entity.setQuantity(request.getQuantity());
        entity.setAveragePrice(request.getAveragePrice());
        entity.setRebalanceDate(request.getRebalanceDate());

    }

    private StrategyTradePayload toPayload(StrategyTrade entity) {
        return StrategyTradePayload.builder()
                .id(entity.getId())
                .stockName(entity.getStockName())
                .quantity(entity.getQuantity())
                .averagePrice(entity.getAveragePrice())
                .rebalanceDate(entity.getRebalanceDate())

                .strategyRunnerId(entity.getStrategyRunner().getId())
                .build();
    }
}
