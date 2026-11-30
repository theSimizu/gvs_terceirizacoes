package com.h_group.gvs_terceirizacoes_desktop.dto;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateContractRequest(
		UUID clientId,
		UUID providerId,
		LocalDate startDate,
		LocalDate endDate,
		BigDecimal agreedValue,
		String status,
		Boolean clearEndDate
) {
	public UpdateContractRequest(UUID clientId, UUID providerId, LocalDate startDate, LocalDate endDate, BigDecimal agreedValue, String status) {
		this(clientId,providerId,startDate,endDate,agreedValue,status,false);
	}
}
