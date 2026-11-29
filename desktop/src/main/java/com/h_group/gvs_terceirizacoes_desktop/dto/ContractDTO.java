package com.h_group.gvs_terceirizacoes_desktop.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record ContractDTO(
		UUID id,
		UUID clientId,
		ClientDTO client,
		UUID providerId,
		ProviderDTO provider,
		LocalDate startDate,
		LocalDate endDate,
		BigDecimal agreedValue,
		String status,
		String number
) {
	public ContractDTO(UUID id, UUID clientId, ClientDTO client, UUID providerId, ProviderDTO provider,
			LocalDate startDate, LocalDate endDate, BigDecimal agreedValue, String status) {
		this(id,clientId,client,providerId,provider,startDate,endDate,agreedValue,status,null);
	}
	public String displayNumber() { return number == null || number.isBlank() ? "Sem número" : number; }
}
