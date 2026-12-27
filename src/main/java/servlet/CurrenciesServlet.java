package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import dto.CurrencyResponseDto;
import exceptions.ValidationException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import service.CurrencyService;
import util.FormParser;

import java.io.IOException;
import java.util.HashMap;
import java.util.List;
import java.util.Map;


@WebServlet("/currencies")
public class CurrenciesServlet extends HttpServlet {
    ObjectMapper objectMapper = new ObjectMapper();
    private CurrencyService currencyService;

    public void init() {
        this.currencyService = (CurrencyService) getServletContext().getAttribute("currencyService");
    }


    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        List<CurrencyResponseDto> allCurrencies = currencyService.getCurrencies();
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(allCurrencies));
    }

    @Override
    protected void doPost(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        Map<String, String> parameters = new HashMap<>(FormParser.parse(req));
        if (parameters.get("code") == null || parameters.get("name") == null || parameters.get("sign") == null || parameters.get("code").isBlank() || parameters.get("name").isBlank() || parameters.get("sign").isBlank()) {
            throw new ValidationException();
        }
        String code = parameters.get("code");
        String fullName = parameters.get("name");
        String sign = parameters.get("sign");
        Currency newCurrency = new Currency(code, fullName, sign);
        currencyService.putCurrency(newCurrency);
        CurrencyResponseDto currencyResponseDto = currencyService.getCurrencyByCode(code);
        resp.setStatus(HttpServletResponse.SC_CREATED);
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(currencyResponseDto));


    }
}
