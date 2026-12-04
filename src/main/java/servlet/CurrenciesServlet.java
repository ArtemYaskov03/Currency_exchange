package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.IncorrectVariableException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import service.CurrencyExchangeService;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.*;
import java.util.stream.Collectors;

@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {
    CurrencyExchangeService currencyExchangeService = new CurrencyExchangeService();
    ObjectMapper objectMapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
    List<Currency>allCurrencies = new ArrayList<>(currencyExchangeService.getCurrencies());
    List<String>allCurrenciesJson = new ArrayList<>();
    for (Currency currency:allCurrencies){
String json = objectMapper.writeValueAsString(currency);
allCurrenciesJson.add(json);
    }
    resp.setStatus(HttpServletResponse.SC_OK);
    resp.setContentType("application/json");
    resp.getWriter().write(allCurrenciesJson.toString());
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
       if (parameters.get("code")==null||parameters.get("name")==null||parameters.get("sign")==null){
           throw new IncorrectVariableException();
       }
           String code = parameters.get("code");
           String fullName = parameters.get("name");
           String sign = parameters.get("sign");
        System.out.println(code + fullName + sign);
           if (!code.matches("[A-Z]{3}")||!fullName.matches("[a-zA-Z ]+")||Objects.equals(sign,"")){
               throw new IncorrectVariableException();
           }
           Currency newCurrency = new Currency(code,fullName,sign);
           currencyExchangeService.putCurrency(newCurrency); resp.setStatus(HttpServletResponse.SC_CREATED);
           resp.setContentType("application/json");
           resp.getWriter().write(objectMapper.writeValueAsString(newCurrency));




    }
}
