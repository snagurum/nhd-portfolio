package com.nhd.portfolio.controllers;

import com.nhd.portfolio.models.StrategyPortfolioBalance;
import com.nhd.portfolio.models.StrategyRunner;
import com.nhd.portfolio.repository.StrategyPortfolioBalanceRepository;
import com.nhd.portfolio.repository.StrategyRunnerRepository;
import com.nhd.portfolio.services.StrategyPortfolioBalanceService;

import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.setup.MockMvcBuilders;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.put;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyList;
import static org.mockito.Mockito.mock;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

class StrategyPortfolioBalanceControllerTest {

    private final StrategyPortfolioBalanceRepository repository = mock(StrategyPortfolioBalanceRepository.class);
    private final StrategyRunnerRepository runners = mock(StrategyRunnerRepository.class);
    private final StrategyRunner runner = StrategyRunner.builder().id(7L).build();
    private MockMvc mvc;

    @BeforeEach
    void setUp() {
        var service = new StrategyPortfolioBalanceService(repository, runners);
        mvc = MockMvcBuilders.standaloneSetup(new StrategyPortfolioBalanceController(service))
                .setControllerAdvice(new StrategyRecordExceptionHandler())
                .build();
    }

    @Test
    void createsBalanceAndReturnsAllFields() throws Exception {
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.save(any(StrategyPortfolioBalance.class))).thenAnswer(invocation -> {
            StrategyPortfolioBalance entity = invocation.getArgument(0);
            assertEquals(new BigDecimal("12345.6789"), entity.getBalance());
            assertEquals(new BigDecimal("98765.4321"), entity.getPortfolioValue());
            assertEquals(new BigDecimal("1200.1234"), entity.getSellValue());
            assertEquals(new BigDecimal("2400.5678"), entity.getBuyValue());
            assertEquals(LocalDate.of(2026, 11, 23), entity.getExecutionDate());
            assertEquals(LocalDate.of(2026, 11, 20), entity.getRebalanceDate());
            entity.setId(12L);
            return entity;
        });

        mvc.perform(post("/api/v1/strategy-portfolio-balances").contentType(MediaType.APPLICATION_JSON).content("""
                {"balance":12345.6789,"portfolioValue":98765.4321,"sellValue":1200.1234,"buyValue":2400.5678,"rebalanceDate":"2026-11-20","executionDate":"2026-11-23",
                 "incomingTickers":"TCS,INFY","outgoingTickers":"ABC","strategyRunnerId":7}
                """))
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", "http://localhost/api/v1/strategy-portfolio-balances/12"))
                .andExpect(jsonPath("$.id").value(12))
                .andExpect(jsonPath("$.balance").value(12345.6789))
                .andExpect(jsonPath("$.portfolioValue").value(98765.4321))
                .andExpect(jsonPath("$.sellValue").value(1200.1234))
                .andExpect(jsonPath("$.buyValue").value(2400.5678))
                .andExpect(jsonPath("$.rebalanceDate").value("2026-11-20"))
                .andExpect(jsonPath("$.executionDate").value("2026-11-23"))
                .andExpect(jsonPath("$.incomingTickers").value("TCS,INFY"))
                .andExpect(jsonPath("$.outgoingTickers").value("ABC"))
                .andExpect(jsonPath("$.strategyRunnerId").value(7));
    }

    @Test
    void updatesExistingBalance() throws Exception {
        var entity = StrategyPortfolioBalance.builder().id(12L).strategyRunner(runner).build();
        when(repository.findById(12L)).thenReturn(Optional.of(entity));
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.save(any(StrategyPortfolioBalance.class))).thenAnswer(invocation -> invocation.getArgument(0));

        mvc.perform(put("/api/v1/strategy-portfolio-balances/12").contentType(MediaType.APPLICATION_JSON).content("""
                {"balance":25000.1234,"portfolioValue":54321.1234,"sellValue":500.1234,"buyValue":900.5678,"rebalanceDate":"2026-11-20","executionDate":"2026-11-23",
                 "incomingTickers":"TCS","outgoingTickers":"INFY","strategyRunnerId":7}
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.balance").value(25000.1234))
                .andExpect(jsonPath("$.portfolioValue").value(54321.1234));
        assertEquals("INFY", entity.getOutgoingTickers());
        assertEquals(new BigDecimal("54321.1234"), entity.getPortfolioValue());
        assertEquals(LocalDate.of(2026, 11, 20), entity.getRebalanceDate());
        assertEquals(new BigDecimal("25000.1234"), entity.getBalance());
        assertEquals(new BigDecimal("500.1234"), entity.getSellValue());
        assertEquals(new BigDecimal("900.5678"), entity.getBuyValue());
    }

    @Test
    void getsBalanceByIdAndFiltersByRunner() throws Exception {
        var entity = StrategyPortfolioBalance.builder().id(12L).balance(new BigDecimal("500.0000"))
                .strategyRunner(runner).incomingTickers("TCS").portfolioValue(new BigDecimal("99.1234")).build();
        when(repository.findById(12L)).thenReturn(Optional.of(entity));
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.findByStrategyRunnerId(7L)).thenReturn(List.of(entity));

        mvc.perform(get("/api/v1/strategy-portfolio-balances/12"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.incomingTickers").value("TCS"))
                .andExpect(jsonPath("$.portfolioValue").value(99.1234));
        mvc.perform(get("/api/v1/strategy-portfolio-balances").param("strategyRunnerId", "7"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.length()").value(1))
                .andExpect(jsonPath("$[0].strategyRunnerId").value(7))
                .andExpect(jsonPath("$[0].portfolioValue").value(99.1234));
        verify(repository).findByStrategyRunnerId(7L);
    }

    @Test
    void bulkSavesNewAndExistingBalances() throws Exception {
        var existing = StrategyPortfolioBalance.builder().id(12L).strategyRunner(runner).build();
        when(repository.findById(12L)).thenReturn(Optional.of(existing));
        when(runners.findById(7L)).thenReturn(Optional.of(runner));
        when(repository.saveAll(anyList())).thenAnswer(invocation -> {
            List<StrategyPortfolioBalance> entities = invocation.getArgument(0);
            entities.get(0).setId(20L);
            return entities;
        });

        mvc.perform(post("/api/v1/strategy-portfolio-balances/bulk").contentType(MediaType.APPLICATION_JSON).content("""
                [{"balance":100,"rebalanceDate":"2026-11-20","strategyRunnerId":7},{"id":12,"balance":200,"portfolioValue":300.1234,"sellValue":10.1234,"buyValue":20.5678,"rebalanceDate":"2026-11-20","strategyRunnerId":7}]
                """))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$[0].id").value(20))
                .andExpect(jsonPath("$[1].id").value(12))
                .andExpect(jsonPath("$[1].balance").value(200));
        assertEquals(new BigDecimal("200"), existing.getBalance());
        assertEquals(new BigDecimal("300.1234"), existing.getPortfolioValue());
        assertEquals(new BigDecimal("10.1234"), existing.getSellValue());
        assertEquals(new BigDecimal("20.5678"), existing.getBuyValue());
        assertEquals(LocalDate.of(2026, 11, 20), existing.getRebalanceDate());
    }

    @Test
    void rejectsInvalidOrMissingRunnerBeforeSaving() throws Exception {
        mvc.perform(post("/api/v1/strategy-portfolio-balances").contentType(MediaType.APPLICATION_JSON).content("{}"))
                .andExpect(status().isBadRequest());
        when(runners.findById(99L)).thenReturn(Optional.empty());
        mvc.perform(post("/api/v1/strategy-portfolio-balances/bulk").contentType(MediaType.APPLICATION_JSON)
                .content("[{\"balance\":100,\"strategyRunnerId\":99}]"))
                .andExpect(status().isNotFound());
        verify(repository, never()).save(any());
        verify(repository, never()).saveAll(any());
    }
}
