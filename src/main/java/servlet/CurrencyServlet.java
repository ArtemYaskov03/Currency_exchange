package servlet;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.IncorrectVariableException;
import jakarta.servlet.ServletException;
import jakarta.servlet.annotation.WebServlet;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import model.Currency;
import service.CurrencyService;

import java.io.IOException;

@WebServlet("/currency/*")
public class CurrencyServlet extends HttpServlet {
    private CurrencyService currencyService;

    public void init() {
        this.currencyService = (CurrencyService) getServletContext().getAttribute("currencyService");
    }

    @Override
    protected void doGet(HttpServletRequest req, HttpServletResponse resp) throws ServletException, IOException {
        if (req.getPathInfo() == null || req.getPathInfo().length() <= 1) {
            throw new IncorrectVariableException();
        }
        String codeCurrency = req.getPathInfo().substring(1);
        ObjectMapper objectMapper = new ObjectMapper();
        Currency currency = currencyService.getCurrencyByCode(codeCurrency);
        resp.setStatus(HttpServletResponse.SC_OK);
        resp.setContentType("application/json");
        resp.getWriter().write(objectMapper.writeValueAsString(currency));

    }
}
