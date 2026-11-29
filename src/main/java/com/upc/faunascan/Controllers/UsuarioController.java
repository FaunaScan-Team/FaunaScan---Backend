package com.upc.faunascan.Controllers;

import com.upc.faunascan.Services.AvistamientoService;
import com.upc.faunascan.Services.PerfilService;
import com.upc.faunascan.Services.UsuarioService;
import com.upc.faunascan.dto.*;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import io.swagger.v3.oas.annotations.Operation;

@RestController
@RequestMapping("/api/usuarios")
@RequiredArgsConstructor
public class UsuarioController {
    private final UsuarioService usuarioService;
    private final PerfilService perfilService;
    private final AvistamientoService avistamientoService;

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Listar los usuarios (solo ADMIN)")
    public List<UsuarioDTO> listar() {
        return usuarioService.listar();
    }

    // HU-56: investigadores a los que se puede compartir un avistamiento
    @GetMapping("/investigadores")
    @PreAuthorize("hasAnyRole('INVESTIGADOR', 'ADMIN')")
    @Operation(summary = "Listar investigadores activos para compartir un avistamiento (HU-56)")
    public List<InvestigadorDTO> listarInvestigadores(Authentication authentication) {
        return usuarioService.listarInvestigadores(authentication.getName());
    }

    // HU-04: visualizacion de perfil del usuario autenticado
    @GetMapping("/perfil")
    @Operation(summary = "Ver el perfil del usuario autenticado (HU-04)")
    public PerfilUsuarioDTO verPerfil(Authentication authentication) {
        return perfilService.obtenerPerfil(authentication.getName());
    }

    // HU-05: edicion de perfil del usuario autenticado
    @PutMapping("/perfil")
    @Operation(summary = "Editar el perfil del usuario autenticado (HU-05)")
    public PerfilUsuarioDTO editarPerfil(Authentication authentication, @Valid @RequestBody PerfilUsuarioDTO perfilDTO) {
        return perfilService.actualizarPerfil(authentication.getName(), perfilDTO);
    }

    @GetMapping("/{id}")
    @Operation(summary = "Obtener un usuario por su id")
    public UsuarioDTO obtener(@PathVariable Long id) {
        return usuarioService.obtenerPorId(id);
    }

    @PutMapping("/{id}")
    @PreAuthorize("@autorizacion.esUsuario(#id) or hasRole('ADMIN')")
    @Operation(summary = "Actualizar un usuario (el mismo usuario o ADMIN)")
    public UsuarioDTO actualizar(@PathVariable Long id, @Valid @RequestBody UsuarioDTO usuarioDTO) {
        return usuarioService.actualizar(id, usuarioDTO);
    }

    // HU-23: resumen de progreso (avistamientos, especies y zonas)
    @GetMapping("/{idUsuario}/progreso")
    @PreAuthorize("@autorizacion.esUsuario(#idUsuario) or hasRole('ADMIN')")
    @Operation(summary = "Resumen de progreso: avistamientos, especies y zonas (HU-23)")
    public ProgresoDTO progreso(@PathVariable Long idUsuario) {
        return avistamientoService.calcularProgreso(idUsuario);
    }

    // HU-54: resumen de contribucion
    @GetMapping("/{idUsuario}/contribucion")
    @PreAuthorize("@autorizacion.esUsuario(#idUsuario) or hasRole('ADMIN')")
    @Operation(summary = "Resumen de contribución del usuario (HU-54)")
    public ContribucionDTO contribucion(@PathVariable Long idUsuario) {
        return avistamientoService.calcularContribucion(idUsuario);
    }

    // HU-31: el investigador registra su credencial institucional
    @PostMapping("/{idUsuario}/credencial")
    @PreAuthorize("@autorizacion.esUsuario(#idUsuario)")
    @Operation(summary = "Registrar la credencial institucional del investigador (HU-31)")
    public UsuarioDTO registrarCredencial(@PathVariable Long idUsuario,
                                         @Valid @RequestBody CredencialDTO credencialDTO) {
        return usuarioService.registrarCredencial(idUsuario, credencialDTO.getUrlCredencial());
    }

    // HU-32: consultar preferencias de notificaciones
    @GetMapping("/{idUsuario}/preferencias-notificaciones")
    @PreAuthorize("@autorizacion.esUsuario(#idUsuario) or hasRole('ADMIN')")
    @Operation(summary = "Ver las preferencias de notificaciones (HU-32)")
    public PreferenciasNotificacionesDTO verPreferencias(@PathVariable Long idUsuario) {
        return usuarioService.obtenerPreferencias(idUsuario);
    }

    // HU-32: configurar preferencias de notificaciones
    @PutMapping("/{idUsuario}/preferencias-notificaciones")
    @PreAuthorize("@autorizacion.esUsuario(#idUsuario) or hasRole('ADMIN')")
    @Operation(summary = "Configurar las preferencias de notificaciones (HU-32)")
    public PreferenciasNotificacionesDTO actualizarPreferencias(@PathVariable Long idUsuario,
                                                                @RequestBody PreferenciasNotificacionesDTO preferenciasDTO) {
        return usuarioService.actualizarPreferencias(idUsuario, preferenciasDTO);
    }

    // HU-03: el usuario cambia su contraseña (por ejemplo, la temporal que le dio el administrador)
    @PutMapping("/perfil/contrasena")
    @Operation(summary = "Cambiar la contraseña del usuario autenticado (HU-03)")
    public MensajeDTO cambiarContrasena(Authentication authentication, @Valid @RequestBody CambiarContrasenaDTO dto) {
        usuarioService.cambiarContrasena(authentication.getName(), dto);
        return new MensajeDTO("Contraseña actualizada");
    }

    // HU-03: el administrador genera una contraseña temporal para quien la pidió
    @PatchMapping("/{id}/restablecer-contrasena")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Restablecer la contraseña de un usuario (solo ADMIN)")
    public ContrasenaTemporalDTO restablecerContrasena(@PathVariable Long id) {
        return new ContrasenaTemporalDTO(usuarioService.restablecerContrasena(id));
    }

    // HU-31: el administrador aprueba la credencial de un voluntario y lo convierte en investigador
    @PatchMapping("/{id}/aprobar-investigador")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Aprobar a un voluntario como investigador (solo ADMIN)")
    public UsuarioDTO aprobarInvestigador(@PathVariable Long id) {
        return usuarioService.aprobarInvestigador(id);
    }

    @PatchMapping("/{id}/estado")
    @PreAuthorize("hasRole('ADMIN')")
    @Operation(summary = "Activar o desactivar un usuario (solo ADMIN)")
    public UsuarioDTO cambiarEstado(@PathVariable Long id, @RequestParam boolean estado) {
        return usuarioService.cambiarEstado(id, estado);
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    @Operation(summary = "Eliminar un usuario (solo ADMIN)")
    public void eliminar(@PathVariable Long id) {
        usuarioService.eliminar(id);
    }
}
