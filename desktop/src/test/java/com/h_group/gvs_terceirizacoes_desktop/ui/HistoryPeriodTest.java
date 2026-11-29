package com.h_group.gvs_terceirizacoes_desktop.ui;
import java.time.*;
import org.junit.jupiter.api.Test;
import static org.junit.jupiter.api.Assertions.*;

class HistoryPeriodTest {
	@Test void includesBothBoundaryDaysInLocalTime() {
		LocalDate day=LocalDate.of(2026,11,29);
		ZoneId zone=ZoneId.systemDefault();
		assertTrue(HistoryPeriod.includes(day.atStartOfDay(zone).toInstant(),day,day));
		assertTrue(HistoryPeriod.includes(day.atTime(23,59,59).atZone(zone).toInstant(),day,day));
		assertFalse(HistoryPeriod.includes(day.plusDays(1).atStartOfDay(zone).toInstant(),day,day));
		assertFalse(HistoryPeriod.includes(day.minusDays(1).atTime(23,59).atZone(zone).toInstant(),day,day));
	}
	@Test void permitsOpenBoundsButDoesNotInventMissingDates() {
		assertTrue(HistoryPeriod.includes(null,null,null));
		assertFalse(HistoryPeriod.includes(null,LocalDate.now(),null));
		assertTrue(HistoryPeriod.includes(Instant.now(),LocalDate.now().minusDays(1),null));
		assertTrue(HistoryPeriod.includes(Instant.now(),null,LocalDate.now().plusDays(1)));
	}
}
