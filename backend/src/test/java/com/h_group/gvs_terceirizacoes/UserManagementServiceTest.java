package com.h_group.gvs_terceirizacoes;

import com.h_group.gvs_terceirizacoes.entity.User;
import com.h_group.gvs_terceirizacoes.entity.UserRole;
import com.h_group.gvs_terceirizacoes.exception.ApiException;
import com.h_group.gvs_terceirizacoes.repository.UserRepository;
import com.h_group.gvs_terceirizacoes.service.UserManagementService;
import java.util.List;
import java.util.UUID;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.Mockito.*;

class UserManagementServiceTest {
    @Test
    void accountRemovedBetweenAuthenticationAndWriteReturnsUnauthorized() {
        UserRepository users=mock(UserRepository.class);
        when(users.lockAll()).thenReturn(List.of());
        ApiException failure=assertThrows(ApiException.class,()->new UserManagementService(users).updateRole(UUID.randomUUID(),UserRole.ADM,UUID.randomUUID()));
        assertEquals(org.springframework.http.HttpStatus.UNAUTHORIZED,failure.getStatus());
    }

    @Test
    void actorDemotedBeforeTheLockCannotChangeAnotherProfile() {
        User actor=new User(); actor.setId(UUID.randomUUID()); actor.setRole(UserRole.USER);
        User target=new User(); target.setId(UUID.randomUUID()); target.setRole(UserRole.USER);
        UserRepository users=mock(UserRepository.class);
        when(users.lockAll()).thenReturn(List.of(actor,target));
        ApiException failure=assertThrows(ApiException.class,()->new UserManagementService(users).updateRole(target.getId(),UserRole.ADM,actor.getId()));
        assertEquals(org.springframework.http.HttpStatus.FORBIDDEN,failure.getStatus());
        assertEquals(UserRole.USER,target.getRole());
    }
}
