package com.h_group.gvs_terceirizacoes_desktop.ui;

import com.h_group.gvs_terceirizacoes_desktop.dto.ClientDTO;
import com.h_group.gvs_terceirizacoes_desktop.dto.CreateClientRequest;
import com.h_group.gvs_terceirizacoes_desktop.dto.UpdateClientRequest;
import java.util.LinkedHashMap;
import java.util.Map;

public record ClientForm(
		String legalName,
		String cnpj,
		String email,
		String phone,
		String status,
		String address) {

	public ClientForm(String legalName,String cnpj,String email,String phone,String status) {
		this(legalName,cnpj,email,phone,status,null);
	}

	public CreateClientRequest toCreateRequest() {
		return new CreateClientRequest(legalName, cnpj, email, phone, address, status);
	}

	public UpdateClientRequest toUpdateRequest() {
		return new UpdateClientRequest(legalName, cnpj, email, phone, address, status);
	}

	public static ClientForm from(ClientDTO client, String status) {
		return new ClientForm(client.legalName(), client.cnpj(), client.email(), client.phone(), status, client.address());
	}

	public Map<String, Object> toDetails() {
		Map<String, Object> details = new LinkedHashMap<>();
		details.put("legalName", legalName);
		details.put("cnpj", cnpj);
		details.put("email", email);
		details.put("phone", phone);
		details.put("status", status);
		if(address!=null) details.put("address",address);
		return details;
	}

}
