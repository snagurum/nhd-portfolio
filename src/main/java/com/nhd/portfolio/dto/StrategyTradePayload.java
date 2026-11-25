package com.nhd.portfolio.dto;

import com.fasterxml.jackson.annotation.JsonAlias;
import com.fasterxml.jackson.annotation.JsonProperty;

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
public class StrategyTradePayload {

    private Long id;
    private String ticker;
    private BigDecimal quantity;
    private BigDecimal averagePrice;
    private LocalDate date;
    @JsonProperty("type")
    @JsonAlias("tradeType")
    private String tradeType;

    private Long strategyRunnerId;
}
