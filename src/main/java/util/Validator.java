package util;

import exceptions.ValidationException;

import java.math.BigDecimal;

public class Validator {
    public static void validateCurrencyCode(String code) {
        if (!code.matches("[A-Z]{3}")) {
            throw new ValidationException();
        }
    }

    public static void validateCurrencyPair(String baseCurrencyCode, String targetCurrencyCode) {
        if (!baseCurrencyCode.matches("[A-Z]{3}") || !targetCurrencyCode.matches("[A-Z]{3}") || baseCurrencyCode.equals(targetCurrencyCode)) {
            throw new ValidationException();
        }
    }

    public static void validateRate(BigDecimal rate) {
        if (rate.compareTo(BigDecimal.ZERO) <= 0) {
            throw new ValidationException();
        }
    }

    public static void validateAmount(BigDecimal amount) {
        if (amount.compareTo(BigDecimal.ZERO) < 0) {
            throw new ValidationException();
        }
    }
}
