package com.h_group.gvs_terceirizacoes.controller;
import com.h_group.gvs_terceirizacoes.dto.request.UpdateRoleRequest;
import com.h_group.gvs_terceirizacoes.dto.response.UserResponse;
import com.h_group.gvs_terceirizacoes.service.UserManagementService;
import io.swagger.v3.oas.annotations.security.SecurityRequirement;
import io.swagger.v3.oas.annotations.tags.Tag;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.UUID;

@RestController @RequestMapping("/api/usuarios")
@SecurityRequirement(name="bearerAuth") @Tag(name="Users")
public class UserManagementController {
    private final UserManagementService service;
    public UserManagementController(UserManagementService service) { this.service=service; }
    @GetMapping public List<UserResponse> findAll() { return service.findAll(); }
    @PutMapping("/{id}/perfil")
    public UserResponse update(@PathVariable UUID id, @Valid @RequestBody UpdateRoleRequest request,
            @RequestAttribute("authenticatedUserId") UUID actor) {
        return service.updateRole(id,request.role(),actor);
    }
}
