package com.upc.faunascan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;

// HU-03: el usuario cambia la contraseña temporal que le dio el administrador
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class CambiarContrasenaDTO {
    @NotBlank(message = "La contraseña actual es obligatoria")
    @Schema(example = "a1b2c3d4")
    private String contrasenaActual;
    @NotBlank(message = "La contraseña nueva es obligatoria")
    @Size(min = 8, message = "La contraseña nueva debe tener al menos 8 caracteres")
    @Schema(example = "Fauna2026!")
    private String contrasenaNueva;
}
