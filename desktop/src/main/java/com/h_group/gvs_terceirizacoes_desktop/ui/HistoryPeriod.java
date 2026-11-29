package com.h_group.gvs_terceirizacoes_desktop.ui;
import java.time.*;

final class HistoryPeriod {
	private HistoryPeriod() {}
	static boolean includes(Instant instant, LocalDate from, LocalDate to) {
		if (from==null && to==null) return true;
		if (instant==null) return false;
		LocalDate date=instant.atZone(ZoneId.systemDefault()).toLocalDate();
		return (from==null || !date.isBefore(from)) && (to==null || !date.isAfter(to));
	}
}
