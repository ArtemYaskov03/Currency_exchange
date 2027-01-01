package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.ExchangeRateResponseDto;
import exceptions.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import org.jetbrains.annotations.NotNull;
import service.ExchangeRateService;

import java.io.IOException;
import java.math.BigDecimal;
import java.util.ArrayList;
import java.util.List;
import java.util.Objects;
import java.util.stream.Collectors;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {
    ObjectMapper objectMapper = new ObjectMapper();
    private ExchangeRateService exchangeRateService;

    private static @NotNull BigDecimal getBigDecimal(String body) {
        if (body.isEmpty() || !body.matches("rate=.+")) {
            throw new ValidationException();
        }
        String rateString = body.substring("rate=".length());
        if (Objects.equals(rateString, "") || rateString.isBlank()) {
            throw new ValidationException();
        }
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateString);
        } catch (NumberFormatException e) {
            throw new ValidationException();
        }
        return rate;
    }

    public void init() {
        this.exchangeRateService = (ExchangeRateService) getServletContext().getAttribute("exchangeRateService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
       List<String> currencyCodes = new ArrayList<>(getCurrencyCodes(req));
            ExchangeRateResponseDto exchangeRate = exchangeRateService.getExchangeRate(currencyCodes.get(0), currencyCodes.get(1));
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            resp.getWriter().write(objectMapper.writeValueAsString(exchangeRate));

    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<String> currencyCodes = new ArrayList<>(getCurrencyCodes(req));
            String body = req.getReader().lines().collect(Collectors.joining());
            BigDecimal rate = getBigDecimal(body);
            exchangeRateService.alterExchangeRate(currencyCodes.get(0), currencyCodes.get(1), rate);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            resp.getWriter().write(objectMapper.writeValueAsString(exchangeRateService.getExchangeRate(currencyCodes.get(0), currencyCodes.get(1))));

    }

        private List<String> getCurrencyCodes (HttpServletRequest req){
            List<String> currencyCodes = new ArrayList<>();
            if (req.getPathInfo() == null || req.getPathInfo().length() <= 1) {
                throw new ValidationException();
            }
            String path = req.getPathInfo().substring(1);
            if (path.length() != 6) {
                throw new ValidationException();
            }
            String baseCurrencyCode = path.substring(0, 3);
            String targetCurrencyCode = path.substring(3, 6);
            currencyCodes.add(baseCurrencyCode);
            currencyCodes.add(targetCurrencyCode);
            return currencyCodes;
        }
    }
