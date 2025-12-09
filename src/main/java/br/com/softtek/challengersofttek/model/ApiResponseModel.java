package br.com.softtek.challengersofttek.model;

import lombok.AllArgsConstructor;
import lombok.Data;

import java.time.LocalDateTime;

@Data
@AllArgsConstructor
public class ApiResponseModel<T> {
    private LocalDateTime timestamp;
    private int status;
    private String message;
    private T data;
}
