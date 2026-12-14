package com.nhd.portfolio.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.FetchType;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.JoinColumn;
import jakarta.persistence.ManyToOne;
import jakarta.persistence.Table;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "strategy_portfolio_balance", schema = "pf")
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StrategyPortfolioBalance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "balance", precision = 19, scale = 4)
    private BigDecimal balance;

    @Column(name = "portfolio_value", precision = 19, scale = 4)
    private BigDecimal portfolioValue;

    @Column(name = "sell_value", precision = 19, scale = 4)
    private BigDecimal sellValue;

    @Column(name = "buy_value", precision = 19, scale = 4)
    private BigDecimal buyValue;

    @Column(name = "rebalance_date")
    private LocalDate rebalanceDate;

    @Column(name = "execution_date")
    private LocalDate executionDate;

    @Column(name = "incoming_tickers", columnDefinition = "TEXT")
    private String incomingTickers;

    @Column(name = "outgoing_tickers", columnDefinition = "TEXT")
    private String outgoingTickers;

    @ManyToOne(fetch = FetchType.LAZY, optional = false)
    @JoinColumn(name = "strategy_runner_id", nullable = false)
    private StrategyRunner strategyRunner;
}
