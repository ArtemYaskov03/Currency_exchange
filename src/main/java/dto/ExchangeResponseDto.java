package dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public record ExchangeResponseDto(CurrencyResponseDto baseCurrency, CurrencyResponseDto targetCurrency, BigDecimal rate,
                                  BigDecimal amount, BigDecimal convertedAmount) {
    @JsonCreator
    public ExchangeResponseDto(@JsonProperty(value = "baseCurrency", required = true) CurrencyResponseDto baseCurrency, @JsonProperty(value = "targetCurrency", required = true) CurrencyResponseDto targetCurrency, @JsonProperty(value = "rate", required = true) BigDecimal rate, @JsonProperty(value = "amount", required = true) BigDecimal amount, @JsonProperty(value = "convertedAmount", required = true) BigDecimal convertedAmount) {
        this.baseCurrency = baseCurrency;
        this.targetCurrency = targetCurrency;
        this.rate = rate;
        this.amount = amount;
        this.convertedAmount = convertedAmount;
    }
}
