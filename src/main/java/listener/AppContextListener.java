package listener;

import dao.CurrenciesDao;
import dao.ExchangeRatesDao;
import jakarta.servlet.ServletContext;
import jakarta.servlet.ServletContextEvent;
import jakarta.servlet.ServletContextListener;
import jakarta.servlet.annotation.WebListener;
import service.CurrencyService;
import service.ExchangeRateService;
import service.ExchangeService;

@WebListener
public class AppContextListener implements ServletContextListener {
    @Override
    public void contextInitialized(ServletContextEvent sce) {
        CurrenciesDao currenciesDao = new CurrenciesDao();
        ExchangeRatesDao exchangeRatesDao = new ExchangeRatesDao();
        CurrencyService currencyService = new CurrencyService(currenciesDao);
        ExchangeRateService exchangeRateService = new ExchangeRateService(currenciesDao, exchangeRatesDao);
        ExchangeService exchangeService = new ExchangeService(exchangeRatesDao, currenciesDao);
        ServletContext context = sce.getServletContext();
        context.setAttribute("currencyService", currencyService);
        context.setAttribute("exchangeRateService", exchangeRateService);
        context.setAttribute("exchangeService", exchangeService);
    }
}
