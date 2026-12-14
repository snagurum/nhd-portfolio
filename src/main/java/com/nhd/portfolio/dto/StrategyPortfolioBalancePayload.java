package com.nhd.portfolio.dto;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.math.BigDecimal;
import java.time.LocalDate;

@Data
@Builder
@NoArgsConstructor
@AllArgsConstructor
public class StrategyPortfolioBalancePayload {

    private Long id;
    private LocalDate rebalanceDate;
    private BigDecimal balance;
    private BigDecimal portfolioValue;
    private BigDecimal sellValue;
    private BigDecimal buyValue;
    private LocalDate executionDate;
    private String incomingTickers;
    private String outgoingTickers;
    private Long strategyRunnerId;
}
