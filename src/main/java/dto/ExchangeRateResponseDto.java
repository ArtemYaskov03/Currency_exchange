package dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ExchangeRateResponseDto(int id, CurrencyResponseDto baseCurrency, CurrencyResponseDto targetCurrency,
                                      BigDecimal rate) {
    @JsonCreator
    public ExchangeRateResponseDto(@JsonProperty(value = "id", required = true) int id, @JsonProperty(value = "baseCurrency", required = true) CurrencyResponseDto baseCurrency, @JsonProperty(value = "targetCurrency", required = true) CurrencyResponseDto targetCurrency, @JsonProperty(value = "rate", required = true) BigDecimal rate) {
        this.id = id;
        this.baseCurrency = baseCurrency;
        this.targetCurrency = targetCurrency;
        this.rate = rate;
    }
}
