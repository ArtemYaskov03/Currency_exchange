package model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

import java.math.BigDecimal;

public class ExchangeModel {
   private final Currency baseCurrency;
   private final Currency targetCurrency;
   private final BigDecimal rate;
   private final BigDecimal amount;
   private final BigDecimal convertedAmount;
   @JsonCreator
   public ExchangeModel(@JsonProperty(value = "baseCurrency",required = true) Currency baseCurrency,@JsonProperty(value = "targetCurrency",required = true) Currency targetCurrency,@JsonProperty(value = "rate",required = true) BigDecimal rate,@JsonProperty(value = "amount",required = true) BigDecimal amount,@JsonProperty(value = "convertedAmount",required = true) BigDecimal convertedAmount){
       this.baseCurrency = baseCurrency;
       this.targetCurrency = targetCurrency;
       this.rate = rate;
       this.amount = amount;
       this.convertedAmount = convertedAmount;
   }
   public Currency getBaseCurrency(){
       return baseCurrency;
   }

    public Currency getTargetCurrency() {
        return targetCurrency;
    }

    public BigDecimal getRate() {
        return rate;
    }

    public BigDecimal getAmount() {
        return amount;
    }

    public BigDecimal getConvertedAmount() {
        return convertedAmount;
    }
}
