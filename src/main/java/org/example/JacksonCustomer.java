package org.example;

import com.fasterxml.jackson.annotation.JsonCreator;
import com.fasterxml.jackson.annotation.JsonProperty;
import lombok.Setter;

@Setter
public class JacksonCustomer {

    private String name;

    private String email;

    // 1. dorzucic konstrukt bezargumentowy i setter
    JacksonCustomer() {

    }

    @JsonCreator
    JacksonCustomer(@JsonProperty("name") String name, @JsonProperty("email") String email) {
        this.name = name;
        this.email = email;
    }
}
