package com.upc.faunascan.dto;

import io.swagger.v3.oas.annotations.media.Schema;
import lombok.AllArgsConstructor;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import java.math.BigDecimal;
import java.time.LocalDateTime;

// HU-14/HU-17/HU-42: marcador del mapa
@Setter
@Getter
@AllArgsConstructor
@NoArgsConstructor
public class MapaAvistamientoDTO {
    @Schema(example = "1")
    private Long idAvistamiento;
    @Schema(example = "Cóndor andino")
    private String nombreComun;
    @Schema(example = "Vulnerable")
    private String estadoConservacion;
    @Schema(example = "-15.6122")
    private BigDecimal latitud;
    @Schema(example = "-71.9060")
    private BigDecimal longitud;
    @Schema(example = "Vultur gryphus")
    private String nombreCientifico;
    @Schema(example = "2026-11-10T08:30:00")
    private LocalDateTime fechaAvistamiento;
    @Schema(example = "Ana Torres")
    private String nombreUsuario;
    // Foto principal del avistamiento; se llena en el ServiceImpl
    @Schema(example = "https://res.cloudinary.com/demo/image/upload/condor.jpg")
    private String rutaImagen;

    // Constructor que usa el @Query "select new" del repositorio (la foto se agrega despues)
    public MapaAvistamientoDTO(Long idAvistamiento, String nombreComun, String estadoConservacion,
                               BigDecimal latitud, BigDecimal longitud, String nombreCientifico,
                               LocalDateTime fechaAvistamiento, String nombreUsuario) {
        this.idAvistamiento = idAvistamiento;
        this.nombreComun = nombreComun;
        this.estadoConservacion = estadoConservacion;
        this.latitud = latitud;
        this.longitud = longitud;
        this.nombreCientifico = nombreCientifico;
        this.fechaAvistamiento = fechaAvistamiento;
        this.nombreUsuario = nombreUsuario;
    }
}
