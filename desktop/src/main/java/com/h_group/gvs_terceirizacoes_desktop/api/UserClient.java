package com.h_group.gvs_terceirizacoes_desktop.api;
import com.h_group.gvs_terceirizacoes_desktop.config.FeignConfig;
import com.h_group.gvs_terceirizacoes_desktop.dto.UserDTO;
import java.util.List;
import java.util.Map;
import org.springframework.cloud.openfeign.FeignClient;
import org.springframework.web.bind.annotation.*;
@FeignClient(name="userClient",url="${gvs.api.base-url}",configuration=FeignConfig.class)
public interface UserClient {
	@GetMapping("/usuarios") List<UserDTO> findAll();
	@PutMapping("/usuarios/{id}/perfil") UserDTO updateRole(@PathVariable("id") String id,@RequestBody Map<String,String> request);
}
