package tools;

import jakarta.servlet.http.HttpServletRequest;

import java.io.IOException;
import java.net.URLDecoder;
import java.nio.charset.StandardCharsets;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

public class FormParser {
    public static Map<String,String> parse(HttpServletRequest httpServletRequest) throws IOException {
           String body = httpServletRequest.getReader().lines().collect(Collectors.joining());
           Map<String,String> parameters = new HashMap<>();
           for (String parameter : body.split("&")){
               String[]keyValue = parameter.split("=");
               String key = URLDecoder.decode(keyValue[0], StandardCharsets.UTF_8);
               String value = keyValue.length>1 ? URLDecoder.decode(keyValue[1],StandardCharsets.UTF_8) : "";
               parameters.put(key,value);

           }
        return parameters;
    }
}

