package com.gravityguild.currencyexchange.repository;

import com.gravityguild.currencyexchange.entity.ExchangeRate;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

@Repository
public interface ExchangeRateRepository extends JpaRepository<ExchangeRate, Long> {

    Optional<ExchangeRate> findTopByBaseCurrencyAndTargetCurrencyOrderByTimestampDesc(
            String baseCurrency, String targetCurrency);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :baseCurrency " +
            "AND er.targetCurrency = :targetCurrency AND er.timestamp >= :afterTimestamp " +
            "ORDER BY er.timestamp ASC")
    Optional<ExchangeRate> findEarliestRateAfter(
            @Param("baseCurrency") String baseCurrency,
            @Param("targetCurrency") String targetCurrency,
            @Param("afterTimestamp") LocalDateTime afterTimestamp);

    @Query("SELECT er FROM ExchangeRate er WHERE er.baseCurrency = :baseCurrency " +
            "AND er.targetCurrency = :targetCurrency AND er.timestamp BETWEEN :startTime AND :endTime " +
            "ORDER BY er.timestamp DESC")
    List<ExchangeRate> findRatesBetween(
            @Param("baseCurrency") String baseCurrency,
            @Param("targetCurrency") String targetCurrency,
            @Param("startTime") LocalDateTime startTime,
            @Param("endTime") LocalDateTime endTime);

    List<ExchangeRate> findByTimestampAfter(LocalDateTime timestamp);

    @Query("SELECT DISTINCT er.baseCurrency FROM ExchangeRate er")
    List<String> findAllBaseCurrencies();
}
