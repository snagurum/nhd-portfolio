package com.nhd.portfolio.repository;

import com.nhd.portfolio.models.StrategyPortfolio;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.time.LocalDate;
import java.util.List;

public interface StrategyPortfolioRepository extends JpaRepository<StrategyPortfolio, Long> {

    List<StrategyPortfolio> findByStrategyRunnerId(Long strategyRunnerId);

    List<StrategyPortfolio> findByStrategyRunnerIdAndExecutionDate(Long strategyRunnerId, LocalDate executionDate);

    @Modifying
    @Query("delete from StrategyPortfolio record where record.strategyRunner.id = :strategyRunnerId")
    int deleteAllByStrategyRunnerId(@Param("strategyRunnerId") Long strategyRunnerId);
}
