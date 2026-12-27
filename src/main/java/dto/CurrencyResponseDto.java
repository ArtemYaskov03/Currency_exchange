package dto;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import org.jetbrains.annotations.NotNull;

public record CurrencyResponseDto(int id, String code, String name, String sign) {
    @JsonCreator
    public CurrencyResponseDto(@JsonProperty(value = "id", required = true) int id, @JsonProperty(value = "code", required = true) String code, @JsonProperty(value = "name", required = true) String name, @JsonProperty(value = "sign", required = true) String sign) {
        this.id = id;
        this.code = code;
        this.name = name;
        this.sign = sign;
    }

    @Override
    public @NotNull String toString() {
        return code;
    }
}
