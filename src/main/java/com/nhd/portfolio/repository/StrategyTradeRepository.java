package com.nhd.portfolio.repository;

import com.nhd.portfolio.models.StrategyTrade;

import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;

import java.util.List;

public interface StrategyTradeRepository extends JpaRepository<StrategyTrade, Long> {

    List<StrategyTrade> findByStrategyRunnerId(Long strategyRunnerId);

    @Modifying
    @Query("delete from StrategyTrade record where record.strategyRunner.id = :strategyRunnerId")
    int deleteAllByStrategyRunnerId(@Param("strategyRunnerId") Long strategyRunnerId);
}
