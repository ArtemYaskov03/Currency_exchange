package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.IncorrectVariableException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeModel;
import service.CurrencyExchangeService;

import java.io.IOException;
import java.math.BigDecimal;
import java.math.RoundingMode;

@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    CurrencyExchangeService currencyExchangeService = new CurrencyExchangeService();
    ObjectMapper objectMapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
if (req.getParameter("from")==null||req.getParameter("to")==null||req.getParameter("amount")==null){
    throw new IncorrectVariableException();
}
        String baseCurrency = req.getParameter("from");
        String targetCurrency = req.getParameter("to");
        String amountString =req.getParameter("amount");
        BigDecimal amount ;
        if (!baseCurrency.matches("[A-Z]{3}")||!targetCurrency.matches("[A-Z]{3}")||baseCurrency.equals(targetCurrency)){
            throw new IncorrectVariableException();
        }
        try {
            amount = new BigDecimal(amountString);
        }catch (NumberFormatException e){
            throw new IncorrectVariableException();
        }
        if (amount.compareTo(BigDecimal.ZERO)<0){
            throw new IncorrectVariableException();
        }
        BigDecimal rate = currencyExchangeService.getRate(baseCurrency,targetCurrency);
        BigDecimal convertedAmount = amount.multiply(rate).setScale(2,RoundingMode.HALF_UP);
        ExchangeModel exchangeModel = new ExchangeModel(currencyExchangeService.getCurrencyByCode(baseCurrency),currencyExchangeService.getCurrencyByCode(targetCurrency),rate,amount,convertedAmount);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
          resp.getWriter().write(objectMapper.writeValueAsString(exchangeModel));
    }
}
