package com.h_group.gvs_terceirizacoes_desktop.ui;

import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class WhatsAppLinkTest {
	@Test
	void createsBrazilianMobileAndLandlineLinks() {
		assertEquals("https://wa.me/5511912345678", WhatsAppLink.forPhone("(11) 91234-5678").orElseThrow().toString());
		assertEquals("https://wa.me/551133334444", WhatsAppLink.forPhone("(11) 3333-4444").orElseThrow().toString());
	}

	@Test
	void preservesCountryCodeAndDoesNotConfuseAreaCode55() {
		assertEquals("https://wa.me/5511912345678", WhatsAppLink.forPhone("+55 (11) 91234-5678").orElseThrow().toString());
		assertEquals("https://wa.me/5555912345678", WhatsAppLink.forPhone("(55) 91234-5678").orElseThrow().toString());
	}

	@Test
	void rejectsInvalidOrInjectedDestinations() {
		for (String value : new String[]{"", "123", "(00) 91234-5678", "https://evil.test/11912345678", "11912345678?text=oi", "00115511912345678"}) {
			assertTrue(WhatsAppLink.forPhone(value).isEmpty());
		}
		assertTrue(WhatsAppLink.forPhone(null).isEmpty());
	}
}
