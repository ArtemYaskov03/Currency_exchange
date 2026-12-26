package model;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;

public class Currency {
    private final String code;
    private final String name;
    private final String sign;
    private int id;

    @JsonCreator
    public Currency(@JsonProperty(value = "id", required = true) int id, @JsonProperty(value = "code", required = true) String code, @JsonProperty(value = "fullName", required = true) String fullName, @JsonProperty(value = "sign", required = true) String sign) {
        this.id = id;
        this.code = code;
        this.name = fullName;
        this.sign = sign;
    }

    public Currency(String code, String fullName, String sign) {
        this.code = code;
        this.name = fullName;
        this.sign = sign;
    }

    public int getId() {
        return id;
    }

    public String getCode() {
        return code;
    }

    public String getName() {
        return name;
    }

    public String getSign() {
        return sign;
    }

    @Override
    public String toString() {
        return code;
    }
}

