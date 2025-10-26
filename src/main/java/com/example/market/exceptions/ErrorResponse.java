package com.example.market.exceptions;

import lombok.*;

@Data
@AllArgsConstructor
public class ErrorResponse  {
    private String error;
    private String message;

}
