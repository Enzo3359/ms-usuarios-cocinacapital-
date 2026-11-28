package com.cocinacapital.ms_usuarios.dto;

import java.util.Map;

public record ErrorDto(
        Integer status,
        String mensaje,
        Map<String, String> errores
) {
}
