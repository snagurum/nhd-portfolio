package com.nhd.portfolio.repository;

import com.nhd.portfolio.models.StrategyPortfolio;

import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface StrategyPortfolioRepository extends JpaRepository<StrategyPortfolio, Long> {

    List<StrategyPortfolio> findByStrategyRunnerId(Long strategyRunnerId);
}
