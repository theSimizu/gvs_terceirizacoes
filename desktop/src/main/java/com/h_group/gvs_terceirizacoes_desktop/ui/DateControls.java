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
		picker.setSkin(new DatePickerSkin(picker) {
			private BorderPane popup;
			@Override public javafx.scene.Node getPopupContent() {
				if (popup == null) {
					Button today = new Button("Hoje");
					today.getStyleClass().add("btn-secondary");
					today.setOnAction(event -> { picker.setValue(LocalDate.now()); picker.hide(); });
					HBox footer = new HBox(today);
					footer.setAlignment(Pos.CENTER_RIGHT);
					footer.setStyle("-fx-padding: 10px;");
					popup = new BorderPane(super.getPopupContent());
					popup.setBottom(footer);
					UiPreferences.get().attach(popup);
					popup.getStylesheets().add(DateControls.class.getResource("/css/app.css").toExternalForm());
				}
				return popup;
			}
		});
	}
}
