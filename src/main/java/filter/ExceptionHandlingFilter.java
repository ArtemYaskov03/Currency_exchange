package filter;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServletResponse;
import model.ExceptionResponse;
import java.io.IOException;


@WebFilter(urlPatterns = {"/currency/*", "/currencies", "/exchangeRate/*", "/exchangeRates", "/exchange/*"})
public class ExceptionHandlingFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response, FilterChain chain) throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        try {
            chain.doFilter(request, response);
        } catch (ValidationException e) {
            exceptionOutput(httpResponse, 400, "Incorrect variable");
        } catch (DataBaseException e) {
            exceptionOutput(httpResponse, 500, "SQL exception"+e);
        } catch (CurrencyNotFoundException e) {
            exceptionOutput(httpResponse, 404, "Currency not found");
        } catch (ExchangeRateNotFoundException e) {
            exceptionOutput(httpResponse, 404, "Exchange rate not found");
            e.printStackTrace();
        } catch (AlreadyExistException e) {
            exceptionOutput(httpResponse, 409, "Already exists");
        }catch (Exception e){
            exceptionOutput(httpResponse,500,"Server error");
        }
    }

    private void exceptionOutput(HttpServletResponse response, int status, String message) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(new ExceptionResponse(message)));
    }
}
