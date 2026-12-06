package com.cocinacapital.ms_usuarios.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Map;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class ErrorDto {
    private Integer status;
    private String mensaje;
    private Map<String, String> errores;
}
