package org.example;

import com.fasterxml.jackson.annotation.*;

import java.time.LocalDate;

@JsonIgnoreProperties(ignoreUnknown = true)
@JsonInclude(JsonInclude.Include.NON_NULL)
public record FileOrder(
        @JsonProperty("order_id") String orderId,

        @JsonFormat(pattern = "dd-MM-yyyy")
        LocalDate date,
        @JsonIgnore
        String password) {
}
