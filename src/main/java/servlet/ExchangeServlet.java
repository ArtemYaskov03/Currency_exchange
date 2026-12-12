package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.IncorrectVariableException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeModel;
import service.CurrencyExchangeService;
import java.io.IOException;
import java.math.BigDecimal;


@WebServlet("/exchange")
public class ExchangeServlet extends HttpServlet {
    CurrencyExchangeService currencyExchangeService = new CurrencyExchangeService();
    ObjectMapper objectMapper = new ObjectMapper();
    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws  IOException {
if (req.getParameter("from")==null||req.getParameter("to")==null||req.getParameter("amount")==null){
    throw new IncorrectVariableException();
}
        String baseCurrency = req.getParameter("from");
        String targetCurrency = req.getParameter("to");
        String amountString =req.getParameter("amount");
        BigDecimal amount ;
        try {
            amount = new BigDecimal(amountString);
        }catch (NumberFormatException e){
            throw new IncorrectVariableException();
        }

        BigDecimal convertedAmount = currencyExchangeService.getExchange(baseCurrency,targetCurrency,amount);
        BigDecimal rate = currencyExchangeService.getRate(baseCurrency,targetCurrency);
        ExchangeModel exchangeModel = new ExchangeModel(currencyExchangeService.getCurrencyByCode(baseCurrency),currencyExchangeService.getCurrencyByCode(targetCurrency),rate,amount,convertedAmount);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
          resp.getWriter().write(objectMapper.writeValueAsString(exchangeModel));
    }
}
