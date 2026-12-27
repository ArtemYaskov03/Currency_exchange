package model;

public class Currency {
    private final String code;
    private final String name;
    private final String sign;



    public Currency(String code, String fullName, String sign) {
        this.code = code;
        this.name = fullName;
        this.sign = sign;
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

