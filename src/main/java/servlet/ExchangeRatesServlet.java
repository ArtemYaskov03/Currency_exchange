package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.fasterxml.jackson.databind.exc.MismatchedInputException;
import exceptions.AlreadyExistException;
import exceptions.CurrencyNotFoundException;
import exceptions.IncorrectVariableException;
import exceptions.TableNotFoundException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeRate;
import service.CurrencyExchangeService;

import java.io.IOException;
import java.math.BigDecimal;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/exchangeRates")
public class ExchangeRatesServlet extends HttpServlet {
    ObjectMapper objectMapper = new ObjectMapper();
    CurrencyExchangeService currencyExchangeService = new CurrencyExchangeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<ExchangeRate>allExchangeRates = new ArrayList<>(currencyExchangeService.getExchangeRates());
        List<String>allExchangeRatesJson = new ArrayList<>();
            for (ExchangeRate exchangeRate : allExchangeRates){
                allExchangeRatesJson.add(objectMapper.writeValueAsString(exchangeRate));
            }
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            resp.getWriter().write(allExchangeRatesJson.toString());
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String body = req.getReader().lines().collect(Collectors.joining());
        Map<String,String> parameters = new HashMap<>();
        for (String parameter : body.split("&")){
            String[]keyValue = parameter.split("=");
            String key = URLDecoder.decode(keyValue[0],StandardCharsets.UTF_8);
            String value = keyValue.length>1 ? URLDecoder.decode(keyValue[1],StandardCharsets.UTF_8) : "";
            parameters.put(key,value);
        }
        if (parameters.get("baseCurrencyCode")==null||parameters.get("targetCurrencyCode")==null||parameters.get("rate")==null){
            throw new IncorrectVariableException();
        }
        String baseCurrency = parameters.get("baseCurrencyCode");
        String targetCurrency = parameters.get("targetCurrencyCode");
        String rateString = parameters.get("rate");
        if (!baseCurrency.matches("[A-Z]{3}")||!targetCurrency.matches("[A-Z]{3}")||baseCurrency.equals(targetCurrency)){
            throw new IncorrectVariableException();
        }
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateString);
        }catch (NumberFormatException e){
            throw new IncorrectVariableException();
        }
        if (rate.compareTo(BigDecimal.ZERO)<=0){
            throw new IncorrectVariableException();
        }

      ExchangeRate  newExchangeRate = new ExchangeRate(currencyExchangeService.getCurrencyByCode(baseCurrency),currencyExchangeService.getCurrencyByCode(targetCurrency),rate);
        currencyExchangeService.putExchangeRate(newExchangeRate);
            resp.setStatus(HttpServletResponse.SC_CREATED);
            resp.setContentType("application/json");
            resp.getWriter().write(objectMapper.writeValueAsString(newExchangeRate));
    }

}

