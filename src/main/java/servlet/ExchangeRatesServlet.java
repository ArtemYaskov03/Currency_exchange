package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.ExchangeRateResponseDto;
import exceptions.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeRate;
import service.ExchangeRateService;
import util.FormParser;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    ObjectMapper objectMapper = new ObjectMapper();
    private ExchangeRateService exchangeRateService;

    public void init() {
        this.exchangeRateService = (ExchangeRateService) getServletContext().getAttribute("exchangeRateService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ExchangeRateResponseDto> allExchangeRates = exchangeRateService.getExchangeRates();
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(allExchangeRates));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, String> parameters = new HashMap<>(FormParser.parse(req));
        if (parameters.get("baseCurrencyCode") == null || parameters.get("targetCurrencyCode") == null || parameters.get("rate") == null || parameters.get("baseCurrencyCode").isBlank() || parameters.get("targetCurrencyCode").isBlank() || parameters.get("rate").isBlank()) {
            throw new ValidationException();
        }
        String baseCurrency = parameters.get("baseCurrencyCode");
        String targetCurrency = parameters.get("targetCurrencyCode");
        String rateString = parameters.get("rate");
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateString);
        } catch (NumberFormatException e) {
            throw new ValidationException();
        }
        exchangeRateService.putExchangeRate(baseCurrency, targetCurrency, rate);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(exchangeRateService.getExchangeRate(baseCurrency, targetCurrency)));
    }

}

