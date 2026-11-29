package com.h_group.gvs_terceirizacoes_desktop.validation;

import java.util.Optional;
import java.util.regex.Pattern;
import org.springframework.stereotype.Component;

/**
 * Validação antecipada do formulário de cliente.
 * Confere presença, formato de CPF/CNPJ, e-mail e telefone; não calcula os dígitos verificadores.
 */
@Component
public class ClientValidator {

	private static final Pattern EMAIL_PATTERN =
			Pattern.compile("^[\\w.+-]+@[\\w-]+\\.[\\w.-]+$");

	public Optional<String> validate(String legalName, String cnpj, String email, String phone) {
		if (isBlank(legalName) || legalName.trim().length() < 3) {
			return Optional.of("Informe o nome ou a razão social (mínimo 3 caracteres).");
		}
		if (cnpj == null || !cnpj.trim().matches("(?:\\d{11}|\\d{14}|\\d{3}\\.\\d{3}\\.\\d{3}-\\d{2}|\\d{2}\\.\\d{3}\\.\\d{3}/\\d{4}-\\d{2})")) {
			return Optional.of("Informe um CPF com 11 dígitos ou um CNPJ com 14 dígitos.");
		}
		if (isBlank(email) || !EMAIL_PATTERN.matcher(email.trim()).matches()) {
			return Optional.of("Informe um e-mail válido.");
		}
		int phoneDigits = digitsOnly(phone).length();
		if (phoneDigits < 10 || phoneDigits > 11) {
			return Optional.of("Informe um telefone com DDD.");
		}
		return Optional.empty();
	}

	private String digitsOnly(String value) {
		return value == null ? "" : value.replaceAll("\\D", "");
	}

	private boolean isBlank(String value) {
		return value == null || value.isBlank();
	}

}
