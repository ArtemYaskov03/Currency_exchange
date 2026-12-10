package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.IncorrectVariableException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.ExchangeRate;
import org.jetbrains.annotations.NotNull;
import service.CurrencyExchangeService;
import java.io.IOException;
import java.math.BigDecimal;
import java.util.Objects;
import java.util.stream.Collectors;

@WebServlet("/exchangeRate/*")
public class ExchangeRateServlet extends HttpServlet {
    ObjectMapper objectMapper = new ObjectMapper();
    CurrencyExchangeService currencyExchangeService = new CurrencyExchangeService();

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        String path = req.getPathInfo().substring(1);

            if (path.length()!=6){
               throw new IncorrectVariableException();
            }else {
                String baseCurrencyCode = path.substring(0,3);
                String targetCurrencyCode = path.substring(3,6);
                ExchangeRate exchangeRate = currencyExchangeService.getExchangeRate(baseCurrencyCode,targetCurrencyCode);
                resp.setStatus(HttpServletResponse.SC_OK);
                resp.setContentType("application/json");
                resp.getWriter().write(objectMapper.writeValueAsString(exchangeRate));
            }
    }

    @Override
    protected void doPatch(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getPathInfo()==null||req.getPathInfo().length()<=1){
            throw new IncorrectVariableException();
        }
        String path = req.getPathInfo().substring(1);
            if (path.length()!=6){
               throw new IncorrectVariableException();
            }else {
            String baseCurrencyCode = path.substring(0,3);
            String targetCurrencyCode = path.substring(3,6);
            if (!baseCurrencyCode.matches("[A-Z]{3}")||!targetCurrencyCode.matches("[A-Z]{3}")||baseCurrencyCode.equals(targetCurrencyCode)){
                throw new IncorrectVariableException();
            }
            String body = req.getReader().lines().collect(Collectors.joining());
                BigDecimal rate = getBigDecimal(body);
                currencyExchangeService.AlterExchangeRate(baseCurrencyCode,targetCurrencyCode,rate);
            resp.setStatus(HttpServletResponse.SC_OK);
            resp.setContentType("application/json");
            resp.getWriter().write(objectMapper.writeValueAsString(currencyExchangeService.getExchangeRate(baseCurrencyCode,targetCurrencyCode)));
            }
    }

    private static @NotNull BigDecimal getBigDecimal(String body) {
        if (body.isEmpty() || !body.matches("rate=.+")){
            throw new IncorrectVariableException();
        }
        String rateString = body.substring("rate=".length());
        if (Objects.equals(rateString,"") || rateString.isBlank()){
            throw new IncorrectVariableException();
        }
        BigDecimal rate;
        try {
            rate = new BigDecimal(rateString);
        }catch (NumberFormatException e){
            throw new IncorrectVariableException();
        }
        return rate;
    }
}
