package com.nhd.portfolio.repository;

import com.nhd.portfolio.models.StrategyPortfolioBalance;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StrategyPortfolioBalanceRepository extends JpaRepository<StrategyPortfolioBalance, Long> {

    List<StrategyPortfolioBalance> findByStrategyRunnerId(Long strategyRunnerId);
    
    @Modifying
    @Query("delete from StrategyPortfolioBalance record where record.strategyRunner.id = :strategyRunnerId")
    int deleteAllByStrategyRunnerId(@Param("strategyRunnerId") Long strategyRunnerId);
}
