package com.nhd.portfolio.models;

import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.GeneratedValue;
import jakarta.persistence.GenerationType;
import jakarta.persistence.Id;
import jakarta.persistence.Table;
import jakarta.persistence.UniqueConstraint;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

import java.math.BigDecimal;
import java.time.LocalDate;

@Entity
@Table(name = "strategy_runner", schema = "pf", uniqueConstraints = {
        @UniqueConstraint(name = "uk_strategy_runner_username_name", columnNames = {"username", "name"})
})
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Builder
public class StrategyRunner {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Column(name = "username", nullable = false)
    private String username;

    @Column(name = "name", nullable = false)
    private String name;

    @Column(name = "rule_name")
    private String ruleName;

    @Column(name = "ticker_list_name", length = 255)
    private String tickerListName;

    @Column(name = "initial_fund", precision = 19, scale = 4)
    private BigDecimal initialFund;

    @Column(name = "current_fund", precision = 19, scale = 4)
    private BigDecimal currentFund;

    @Column(name = "start_date")
    private LocalDate startDate;

    @Column(name = "rebalance_value")
    private Integer rebalanceValue;

    @Column(name = "rebalance_period")
    private String rebalancePeriod;

    @Column(name = "no_of_stocks")
    private Integer noOfStocks;
}
