package model;

public record Currency(String code, String name, String sign) {

    @Override
    public String toString() {
        return code;
    }
}

