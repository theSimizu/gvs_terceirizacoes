package com.h_group.gvs_terceirizacoes.dto.request;

import com.h_group.gvs_terceirizacoes.entity.ClientStatus;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import jakarta.validation.constraints.Size;

public record CreateClientRequest(
        @NotBlank @Size(min = 3) String legalName,
        @NotBlank @Pattern(regexp = "(?:\\d{11}|\\d{14}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2})",
                message = "must be a CPF with 11 digits or a CNPJ with 14 digits") String cnpj,
        @NotBlank @Email String email,
        @NotBlank @Size(min = 10, max = 20) String phone,
        @Size(max = 255) String address,
        ClientStatus status
) {
}
