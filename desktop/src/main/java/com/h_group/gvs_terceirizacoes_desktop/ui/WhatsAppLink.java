package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.awt.Desktop;
import java.io.IOException;
import java.net.URI;
import java.util.Optional;

/** Prepara links de conversa com DDI brasileiro; abrir o link não envia mensagens. */
public final class WhatsAppLink {

	private WhatsAppLink() { }

	public static Optional<URI> forPhone(String phone) {
		if (phone == null || !phone.matches("[+()\\s\\d.-]+")) {
			return Optional.empty();
		}
		String digits = phone.replaceAll("\\D", "");
		if (digits.length() == 10 || digits.length() == 11) {
			if (digits.startsWith("0")) { return Optional.empty(); }
			digits = "55" + digits;
		} else if (!(digits.startsWith("55") && (digits.length() == 12 || digits.length() == 13))) {
			return Optional.empty();
		}
		return Optional.of(URI.create("https://wa.me/" + digits));
	}

	public static void open(String phone) {
		URI uri = forPhone(phone).orElseThrow(() -> new IllegalArgumentException("Informe um telefone com DDD para abrir o WhatsApp."));
		if (!Desktop.isDesktopSupported() || !Desktop.getDesktop().isSupported(Desktop.Action.BROWSE)) {
			throw new IllegalStateException("Não encontrei um navegador. Copie o telefone e abra o WhatsApp manualmente.");
		}
		try { Desktop.getDesktop().browse(uri); }
		catch (IOException exception) {
			throw new IllegalStateException("Não consegui abrir o WhatsApp. Confira seu navegador ou copie o telefone.", exception);
		}
	}
}
