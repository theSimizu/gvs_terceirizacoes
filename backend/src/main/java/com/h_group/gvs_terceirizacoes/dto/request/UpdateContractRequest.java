package com.h_group.gvs_terceirizacoes.dto.request;

import com.h_group.gvs_terceirizacoes.entity.ContractStatus;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.time.LocalDate;
import java.util.UUID;

public record UpdateContractRequest(
        UUID clientId,
        UUID providerId,
        LocalDate startDate,
        LocalDate endDate,
        @DecimalMin("0.00") BigDecimal agreedValue,
        ContractStatus status,
        Boolean clearEndDate
) {
    public UpdateContractRequest(UUID clientId, UUID providerId, LocalDate startDate, LocalDate endDate, BigDecimal agreedValue, ContractStatus status) {
        this(clientId,providerId,startDate,endDate,agreedValue,status,false);
    }
}
