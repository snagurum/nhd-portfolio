package com.nhd.portfolio.repository;

import com.nhd.portfolio.models.StrategyTrade;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StrategyTradeRepository extends JpaRepository<StrategyTrade, Long> {

    List<StrategyTrade> findByStrategyRunnerId(Long strategyRunnerId);
}
