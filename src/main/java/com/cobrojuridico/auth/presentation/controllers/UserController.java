package com.cobrojuridico.auth.presentation.controllers;

import com.cobrojuridico.auth.application.dtos.CreateUserRequest;
import com.cobrojuridico.auth.application.usecases.CreateUserUseCase;
import com.cobrojuridico.auth.domain.entities.Usuario;
import com.cobrojuridico.auth.domain.repositories.RolRepository;
import com.cobrojuridico.auth.domain.repositories.UsuarioRepository;
import com.cobrojuridico.auth.infrastructure.config.RequirePermission;
import com.cobrojuridico.auth.infrastructure.config.SecurityUtils;
import com.cobrojuridico.auth.presentation.dtos.ApiResponse;
import com.cobrojuridico.auth.presentation.dtos.UserResponse;
import io.swagger.v3.oas.annotations.Operation;
import io.swagger.v3.oas.annotations.Parameter;
import io.swagger.v3.oas.annotations.responses.ApiResponses;

import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.Pageable;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.prepost.PreAuthorize;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Controlador REST para gestión de usuarios.
 * 
 * @author Equipo de Desarrollo
 * @version 1.0.0
 */
@RestController
@RequestMapping("/users")
@Tag(name = "Gestión de Usuarios", description = "Endpoints para administración de usuarios")
@SecurityRequirement(name = "bearerAuth")
public class UserController {

    private final CreateUserUseCase createUserUseCase;
    private final UsuarioRepository usuarioRepository;
    private final RolRepository rolRepository;
    private final SecurityUtils securityUtils;

    @Autowired
    public UserController(CreateUserUseCase createUserUseCase,
                         UsuarioRepository usuarioRepository,
                         RolRepository rolRepository,
                         SecurityUtils securityUtils) {
        this.createUserUseCase = createUserUseCase;
        this.usuarioRepository = usuarioRepository;
        this.rolRepository = rolRepository;
        this.securityUtils = securityUtils;
    }

    @PostMapping
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "user", action = "create")
    @Operation(summary = "Crear usuario", description = "Crea un nuevo usuario en el sistema")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "201", description = "Usuario creado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "400", description = "Datos inválidos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "409", description = "Usuario ya existe")
    })
    public ResponseEntity<ApiResponse<String>> createUser(@Valid @RequestBody CreateUserRequest request) {
        try {
            String userId = createUserUseCase.execute(request, securityUtils.getCurrentUserId());
            return ResponseEntity.status(201).body(ApiResponse.success("Usuario creado exitosamente", userId));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "user", action = "read")
    @Operation(summary = "Listar usuarios", description = "Obtiene la lista de usuarios del sistema")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Lista obtenida exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<Page<UserResponse>>> getUsers(
            @Parameter(description = "Término de búsqueda") @RequestParam(required = false) String search,
            Pageable pageable) {
        try {
            List<Usuario> usuarios;
            if (search != null && !search.trim().isEmpty()) {
                usuarios = usuarioRepository.findByNombresContainingOrApellidosContaining(search.trim());
            } else {
                usuarios = usuarioRepository.findAllActive();
            }

            List<UserResponse> userResponses = usuarios.stream()
                    .map(this::mapToUserResponse)
                    .collect(Collectors.toList());

            // Simulación de paginación (en producción usar PageRequest)
            int start = (int) pageable.getOffset();
            int end = Math.min((start + pageable.getPageSize()), userResponses.size());
            List<UserResponse> pageContent = userResponses.subList(start, end);
            
            Page<UserResponse> page = new PageImpl<>(pageContent, pageable, userResponses.size());
            
            return ResponseEntity.ok(ApiResponse.success("Usuarios obtenidos exitosamente", page));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @GetMapping("/{id}")
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "user", action = "read")
    @Operation(summary = "Obtener usuario", description = "Obtiene la información de un usuario específico")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario obtenido exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<UserResponse>> getUser(
            @Parameter(description = "ID del usuario") @PathVariable String id) {
        try {
            // DEBUG: Información de autorización
            String currentUserId = securityUtils.getCurrentUserId();
            System.out.println("🔍 DEBUG AUTH - Usuario actual: " + currentUserId);
            System.out.println("🔍 DEBUG AUTH - Usuario solicitado: " + id);
            System.out.println("🔍 DEBUG AUTH - ¿Es el mismo usuario?: " + id.equals(currentUserId));
            System.out.println("🔍 DEBUG AUTH - Roles del usuario: " + securityUtils.getCurrentUserRoles());
            System.out.println("🔍 DEBUG AUTH - Permisos del usuario: " + securityUtils.getCurrentUserPermissions());
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            UserResponse response = mapToUserResponse(usuario);
            return ResponseEntity.ok(ApiResponse.success("Usuario obtenido exitosamente", response));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/activate")
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "user", action = "update")
    @Operation(summary = "Activar usuario", description = "Activa un usuario desactivado")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario activado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<Void>> activateUser(
            @Parameter(description = "ID del usuario") @PathVariable String id) {
        try {
            Usuario usuario = usuarioRepository.findById(id)
                    .orElseThrow(() -> new RuntimeException("Usuario no encontrado"));
            
            usuario.setActivo('S');
            usuario.desbloquear();
            usuarioRepository.save(usuario);
            
            return ResponseEntity.ok(ApiResponse.success("Usuario activado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    @PutMapping("/{id}/deactivate")
    @PreAuthorize("hasRole('ADMIN')")
    @RequirePermission(resource = "user", action = "update")
    @Operation(summary = "Desactivar usuario", description = "Desactiva un usuario del sistema")
    @ApiResponses(value = {
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "200", description = "Usuario desactivado exitosamente"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "404", description = "Usuario no encontrado"),
        @io.swagger.v3.oas.annotations.responses.ApiResponse(responseCode = "403", description = "Sin permisos")
    })
    public ResponseEntity<ApiResponse<Void>> deactivateUser(
            @Parameter(description = "ID del usuario") @PathVariable String id) {
        try {
            usuarioRepository.deleteById(id);
            return ResponseEntity.ok(ApiResponse.success("Usuario desactivado exitosamente", null));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(ApiResponse.error(e.getMessage()));
        }
    }

    private UserResponse mapToUserResponse(Usuario usuario) {
        UserResponse response = new UserResponse();
        response.setId(usuario.getIdUsuario());
        response.setNombres(usuario.getNombres());
        response.setApellidos(usuario.getApellidos());
        response.setCorreoElectronico(usuario.getCorreoElectronico());
        response.setBloqueado(usuario.estaBloqueado());
        response.setFechaUltimoLogin(usuario.getFechaUltimoLogin());
        response.setPrimerAcceso(usuario.esPrimerAcceso());
        response.setFechaCreacion(usuario.getFechaCreacion());
        response.setActivo(usuario.estaActivo());
        
        // Obtener roles
        List<String> roles = rolRepository.findByUsuarioId(usuario.getIdUsuario())
                .stream()
                .map(rol -> rol.getNombreRol())
                .collect(Collectors.toList());
        response.setRoles(roles);
        
        return response;
    }
}