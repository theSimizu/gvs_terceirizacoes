package com.h_group.gvs_terceirizacoes_desktop.service;
import com.h_group.gvs_terceirizacoes_desktop.api.UserClient;
import com.h_group.gvs_terceirizacoes_desktop.dto.UserDTO;
import java.util.List;
import java.util.Map;
import org.springframework.stereotype.Service;
@Service
public class UserService {
	private final UserClient client;
	public UserService(UserClient client) { this.client=client; }
	public List<UserDTO> findAll() { return client.findAll(); }
	public UserDTO updateRole(String id,String role) { return client.updateRole(id,Map.of("role",role)); }
}
