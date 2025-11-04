package com.cobrojuridico.auth.presentation.controllers;

import com.cobrojuridico.auth.application.dtos.CreateRolRequest;
import com.cobrojuridico.auth.application.usecases.CreateRolUseCase;
import com.cobrojuridico.auth.application.usecases.DeleteRolUseCase;
import com.cobrojuridico.auth.application.usecases.GetRolUseCase;
import com.cobrojuridico.auth.application.usecases.UpdateRolUseCase;
import com.cobrojuridico.auth.domain.entities.Rol;
import com.cobrojuridico.auth.infrastructure.config.RequirePermission;
import com.cobrojuridico.auth.infrastructure.config.SecurityUtils;
import com.cobrojuridico.auth.presentation.dtos.ApiResponse;
import com.cobrojuridico.auth.presentation.dtos.RolResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para gestión de roles.
 */
@RestController
@RequestMapping("/roles")
@Tag(name = "Gestión de Roles", description = "Endpoints para administración de roles")
@SecurityRequirement(name = "bearerAuth")
public class RolController {

    private final CreateRolUseCase createRolUseCase;
    private final GetRolUseCase getRolUseCase;
    private final UpdateRolUseCase updateRolUseCase;
    private final DeleteRolUseCase deleteRolUseCase;
    private final SecurityUtils securityUtils;

    @Autowired
    public RolController(CreateRolUseCase createRolUseCase,
                        GetRolUseCase getRolUseCase,
                        UpdateRolUseCase updateRolUseCase,
                        DeleteRolUseCase deleteRolUseCase,
                        SecurityUtils securityUtils) {
        this.createRolUseCase = createRolUseCase;
        this.getRolUseCase = getRolUseCase;
        this.updateRolUseCase = updateRolUseCase;
        this.deleteRolUseCase = deleteRolUseCase;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "rol", action = "create")
    @Operation(summary = "Crear rol", description = "Crea un nuevo rol en el sistema")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Rol creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Rol ya existe")
    })
    public ResponseEntity<ApiResponse<String>> createRol(@Valid @RequestBody CreateRolRequest request) {
        try {
            String rolId = createRolUseCase.execute(request, securityUtils.getCurrentUserId());
            return ResponseEntity.status(201).body(ApiResponse.success("Rol creado exitosamente", rolId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "rol", action = "read")
    @Operation(summary = "Listar roles", description = "Obtiene la lista de roles activos del sistema")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<List<RolResponse>>> getRoles() {
        try {
            List<Rol> roles = getRolUseCase.findAllActive();
            List<RolResponse> response = roles.stream()
                    .map(this::mapToRolResponse)
                    .collect(Collectors.toList());
            
            return ResponseEntity.ok(ApiResponse.success("Roles obtenidos exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "rol", action = "read")
    @Operation(summary = "Obtener rol", description = "Obtiene la información de un rol específico")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rol obtenido exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Rol no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<RolResponse>> getRol(
            @Parameter(description = "ID del rol") @PathVariable String id) {
        try {
            Rol rol = getRolUseCase.findById(id)
                    .orElseThrow(() -> new RuntimeException("Rol no encontrado"));
            
            RolResponse response = mapToRolResponse(rol);
            return ResponseEntity.ok(ApiResponse.success("Rol obtenido exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "rol", action = "update")
    @Operation(summary = "Actualizar rol", description = "Actualiza la información de un rol")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rol actualizado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Rol no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<Void>> updateRol(
            @Parameter(description = "ID del rol") @PathVariable String id,
            @Valid @RequestBody CreateRolRequest request) {
        try {
            updateRolUseCase.execute(id, request, securityUtils.getCurrentUserId());
            return ResponseEntity.ok(ApiResponse.success("Rol actualizado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @DeleteMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "rol", action = "delete")
    @Operation(summary = "Eliminar rol", description = "Elimina un rol del sistema (borrado lógico)")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Rol eliminado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Rol no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<Void>> deleteRol(
            @Parameter(description = "ID del rol") @PathVariable String id) {
        try {
            deleteRolUseCase.execute(id);
            return ResponseEntity.ok(ApiResponse.success("Rol eliminado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    private RolResponse mapToRolResponse(Rol rol) {
        RolResponse response = new RolResponse();
        response.setIdRol(rol.getIdRol());
        response.setNombreRol(rol.getNombreRol());
        response.setDescripcion(rol.getDescripcion());
        response.setFechaCreacion(rol.getFechaCreacion());
        response.setUsuarioCreacion(rol.getUsuarioCreacion());
        response.setFechaModificacion(rol.getFechaModificacion());
        response.setUsuarioModificacion(rol.getUsuarioModificacion());
        response.setActivo(rol.estaActivo());
        return response;
    }
}