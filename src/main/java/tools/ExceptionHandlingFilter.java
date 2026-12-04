package tools;

import com.fasterxml.jackson.databind.ObjectMapper;
import exceptions.*;
import jakarta.servlet.*;
import jakarta.servlet.annotation.WebFilter;
import jakarta.servlet.http.HttpServlet;
import jakarta.servlet.http.HttpServletResponse;
import model.ExceptionResponse;
import java.io.IOException;


@WebFilter(urlPatterns = {"/currency/*","/currencies","/exchangeRate/*","/exchangeRates","/exchange/*"})
public class ExceptionHandlingFilter implements Filter {
    public void doFilter(ServletRequest request, ServletResponse response,FilterChain chain) throws IOException, ServletException {
        HttpServletResponse httpResponse = (HttpServletResponse) response;
        try {
            chain.doFilter(request,response);
        } catch (IncorrectVariableException e) {
            e.printStackTrace();
            exceptionOutput(httpResponse,400,"Incorrect variable");
        }catch (TableNotFoundException e){
            e.printStackTrace();
            exceptionOutput(httpResponse,500,"SQL exception");
        }catch (CurrencyNotFoundException e){
            e.printStackTrace();
            exceptionOutput(httpResponse,404,"Currency not found");
        }catch (ExchangeRateNotFoundException e){
            e.printStackTrace();
            exceptionOutput(httpResponse,404,"Exchange rate not found");
        }catch (AlreadyExistException e){
            e.printStackTrace();
            exceptionOutput(httpResponse,409,"assakd");
        }
    }

    private void exceptionOutput(HttpServletResponse response,int status,String message) throws IOException {
        ObjectMapper objectMapper = new ObjectMapper();
        response.setStatus(status);
        response.setContentType("application/json");
        response.getWriter().write(objectMapper.writeValueAsString(new ExceptionResponse(message)));
    }
}
