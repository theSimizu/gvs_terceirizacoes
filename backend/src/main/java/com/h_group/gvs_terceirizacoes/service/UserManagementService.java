package com.h_group.gvs_terceirizacoes.service;
import com.h_group.gvs_terceirizacoes.dto.response.UserResponse;
import com.h_group.gvs_terceirizacoes.entity.UserRole;
import com.h_group.gvs_terceirizacoes.exception.ApiException;
import com.h_group.gvs_terceirizacoes.repository.UserRepository;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import java.util.List;
import java.util.UUID;

@Service
public class UserManagementService {
    private final UserRepository users;
    public UserManagementService(UserRepository users) { this.users=users; }
    @Transactional(readOnly=true)
    public List<UserResponse> findAll() { return users.findAll().stream().map(UserResponse::from).toList(); }
    @Transactional
    public UserResponse updateRole(UUID id, UserRole role, UUID actor) {
        var accounts=users.lockAll();
        // Recheck after taking the lock: another administrator may have changed this actor.
        var acting=accounts.stream().filter(u -> u.getId().equals(actor)).findFirst()
                .orElseThrow(() -> new ApiException("Invalid or expired token",HttpStatus.UNAUTHORIZED));
        if (acting.getRole()!=UserRole.ADM) throw new ApiException("Administrator role required",HttpStatus.FORBIDDEN);
        var target=accounts.stream().filter(u -> u.getId().equals(id)).findFirst()
                .orElseThrow(() -> new ApiException("User not found",HttpStatus.NOT_FOUND));
        if (role!=UserRole.ADM && target.getRole()==UserRole.ADM) {
            if (id.equals(actor)) throw new ApiException("You cannot remove your own administrator role",HttpStatus.CONFLICT);
            if (accounts.stream().filter(u -> u.getRole()==UserRole.ADM).count()<=1)
                throw new ApiException("At least one administrator is required",HttpStatus.CONFLICT);
        }
        target.setRole(role);
        return UserResponse.from(target);
    }
}
