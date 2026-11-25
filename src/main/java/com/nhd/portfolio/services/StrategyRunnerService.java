package com.nhd.portfolio.services;

import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyPortfolioRepository;
import com.nhd.portfolio.repository.StrategyPortfolioBalanceRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;
import com.nhd.portfolio.repository.StrategyTradeRepository;

import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import jakarta.persistence.EntityNotFoundException;

import lombok.RequiredArgsConstructor;

import java.util.List;

@Service
@RequiredArgsConstructor
public class StrategyRunnerService {

    private final StrategyRunnerRepository strategyRunnerRepository;
    private final StrategyPortfolioRepository strategyPortfolioRepository;
    private final StrategyPortfolioBalanceRepository strategyPortfolioBalanceRepository;
    private final StrategyTradeRepository strategyTradeRepository;


    @Transactional
    public List<StrategyRunner> saveAll(List<StrategyRunner> strategyRunners) {
        return strategyRunnerRepository.saveAll(strategyRunners);
    }

    @Transactional
    public StrategyRunner createStrategyRunner(StrategyRunner strategyRunner) {
        validateStrategyRunner(strategyRunner);
        if (strategyRunner.getId() != null) {
            throw new IllegalArgumentException("A new strategy must not have an id");
        }

        StrategyRunner newStrategy = StrategyRunner.builder()
                .username(strategyRunner.getUsername())
                .name(strategyRunner.getName())
                .ruleName(strategyRunner.getRuleName())
                .tickerListName(strategyRunner.getTickerListName())
                .initialFund(strategyRunner.getInitialFund())
                .startDate(strategyRunner.getStartDate())
                .rebalanceValue(strategyRunner.getRebalanceValue())
                .rebalancePeriod(strategyRunner.getRebalancePeriod())
                .noOfStocks(strategyRunner.getNoOfStocks())
                .build();
        return strategyRunnerRepository.save(newStrategy);
    }

    @Transactional
    public StrategyRunner updateStrategyRunner(StrategyRunner strategyRunner) {
        validateStrategyRunner(strategyRunner);
        if (strategyRunner.getId() == null) {
            throw new IllegalArgumentException("Strategy id is required for update");
        }

        StrategyRunner existingStrategy = strategyRunnerRepository.findById(strategyRunner.getId())
                .orElseThrow(() -> new EntityNotFoundException(
                        "Strategy not found with id: " + strategyRunner.getId()));

        existingStrategy.setUsername(strategyRunner.getUsername());
        existingStrategy.setName(strategyRunner.getName());
        existingStrategy.setRuleName(strategyRunner.getRuleName());
        if (strategyRunner.getTickerListName() != null) {
            existingStrategy.setTickerListName(strategyRunner.getTickerListName());
        }
        existingStrategy.setInitialFund(strategyRunner.getInitialFund());
        if (strategyRunner.getStartDate() != null) {
            existingStrategy.setStartDate(strategyRunner.getStartDate());
        }
        existingStrategy.setRebalanceValue(strategyRunner.getRebalanceValue());
        existingStrategy.setRebalancePeriod(strategyRunner.getRebalancePeriod());
        existingStrategy.setNoOfStocks(strategyRunner.getNoOfStocks());
        return strategyRunnerRepository.save(existingStrategy);
    }

    @Transactional(readOnly = true)
    public StrategyRunner getStrategyRunnerById(Long id) {
        return strategyRunnerRepository.findById(id)
                .orElseThrow(() -> new EntityNotFoundException(
                        "Strategy not found with id: " + id));
    }

    @Transactional(readOnly = true)
    public List<StrategyRunner> getAllStrategyRunners() {
        return strategyRunnerRepository.findAll();
    }

    @Transactional
    public void deleteStrategyRecords(Long strategyRunnerId) {
        if (strategyRunnerId == null) {
            throw new IllegalArgumentException("strategyRunnerId is required");
        }
        if (!strategyRunnerRepository.existsById(strategyRunnerId)) {
            throw new EntityNotFoundException("Strategy not found with id: " + strategyRunnerId);
        }
		strategyPortfolioBalanceRepository.deleteAllByStrategyRunnerId(strategyRunnerId);
        strategyTradeRepository.deleteAllByStrategyRunnerId(strategyRunnerId);
        strategyPortfolioRepository.deleteAllByStrategyRunnerId(strategyRunnerId);
    }
    private void validateStrategyRunner(StrategyRunner strategyRunner) {
        if (strategyRunner == null) {
            throw new IllegalArgumentException("Strategy is required");
        }
        if (strategyRunner.getUsername() == null || strategyRunner.getUsername().isBlank()) {
            throw new IllegalArgumentException("Username is required");
        }
        if (strategyRunner.getName() == null || strategyRunner.getName().isBlank()) {
            throw new IllegalArgumentException("Strategy name is required");
        }
    }
}
