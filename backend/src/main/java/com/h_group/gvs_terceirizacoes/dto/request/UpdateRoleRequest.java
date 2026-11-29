package com.h_group.gvs_terceirizacoes.dto.request;
import com.h_group.gvs_terceirizacoes.entity.UserRole;
import jakarta.validation.constraints.NotNull;
public record UpdateRoleRequest(@NotNull UserRole role) {}
