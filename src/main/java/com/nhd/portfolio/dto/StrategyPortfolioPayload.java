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
public class StrategyPortfolioPayload {

    private Long id;
    private LocalDate rebalanceDate;
    private String ticker;
    private BigDecimal quantity;
    private BigDecimal averagePrice;
    private LocalDate date;
    private LocalDate inActiveDate;

    private Long strategyRunnerId;
}
