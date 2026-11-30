package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.time.LocalDate;
import javafx.scene.control.DatePicker;
import javafx.scene.control.Button;
import javafx.scene.control.Skin;
import javafx.scene.control.skin.DatePickerSkin;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.geometry.Pos;

final class DateControls {
	private DateControls() {}
	static void configure(DatePicker picker) {
		if (picker.getProperties().putIfAbsent("gvs-calendar",Boolean.TRUE) != null) return;
		picker.setPromptText("dd/mm/aaaa");
		picker.setConverter(new javafx.util.StringConverter<>() {
			private final java.time.format.DateTimeFormatter format = java.time.format.DateTimeFormatter.ofPattern("dd/MM/uuuu")
					.withResolverStyle(java.time.format.ResolverStyle.STRICT);
			public String toString(LocalDate date) { return date == null ? "" : date.format(format); }
			public LocalDate fromString(String text) { return text == null || text.isBlank() ? null : LocalDate.parse(text.trim(),format); }
		});
		picker.skinProperty().addListener((o,a,b) -> install(picker,b));
		if (picker.getSkin() == null) picker.setSkin(new DatePickerSkin(picker));
		else install(picker,picker.getSkin());
	}

	static java.util.Optional<String> commit(DatePicker picker, String label) {
		var error=validate(picker,label);
		if (error.isEmpty()) picker.setValue(picker.getConverter().fromString(picker.getEditor().getText()));
		return error;
	}

	static java.util.Optional<String> validate(DatePicker picker, String label) {
		try {
			picker.getConverter().fromString(picker.getEditor().getText());
			return java.util.Optional.empty();
		} catch (java.time.DateTimeException | IllegalArgumentException invalid) {
			return java.util.Optional.of(label+": informe uma data válida no formato dd/mm/aaaa.");
		}
	}

	private static void install(DatePicker picker, Skin<?> skin) {
		if (!(skin instanceof DatePickerSkin calendarSkin)) return;
		if (!(calendarSkin.getPopupContent() instanceof javafx.scene.layout.VBox calendar)) return;
		if (calendar.getProperties().putIfAbsent("gvs-today",Boolean.TRUE) != null) return;
		Button today = new Button("Hoje"); today.setId("calendar-today");
		today.getStyleClass().add("btn-secondary");
		today.setOnAction(event -> { picker.setValue(LocalDate.now()); picker.hide(); });
		HBox footer = new HBox(today); footer.setAlignment(Pos.CENTER_RIGHT);
		footer.setStyle("-fx-padding: 10px;"); calendar.getChildren().add(footer);
		UiPreferences.get().attach(calendar);
		calendar.getStylesheets().add(DateControls.class.getResource("/css/app.css").toExternalForm());
	}
}
