package com.upc.faunascan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// Respuesta con un mensaje para mostrar al usuario
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MensajeDTO {
    @Schema(example = "Solicitud enviada al administrador")
    private String mensaje;
}
