package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.net.URL;
import java.util.ArrayList;
import java.util.Arrays;
import javafx.scene.Node;
import javafx.scene.control.Dialog;
import javafx.scene.control.DialogPane;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Screen;
import javafx.stage.Window;

final class DialogDesign {

	private DialogDesign() {
	}

	static DialogPane configure(Dialog<?> dialog, Window owner, String title, String description) {
		dialog.setTitle(title);
		dialog.setResizable(true);
		DialogPane pane = style(dialog, owner);
		double width = Math.min(660, Screen.getPrimary().getVisualBounds().getWidth() - 64);
		pane.setPrefWidth(width);
		pane.setMinWidth(Math.min(520, width));
		UiPreferences.get().observe(pane, value -> {
			double available = Screen.getPrimary().getVisualBounds().getWidth() - 64;
			pane.setPrefWidth(Math.min(660.0 * value.fontPercent() / 100, available));
			pane.setMaxHeight(Screen.getPrimary().getVisualBounds().getHeight() - 64);
		});
		Label eyebrow = new Label("GVS TERCEIRIZAÇÕES");
		eyebrow.getStyleClass().add("dialog-eyebrow");
		Label heading = new Label(title);
		heading.getStyleClass().add("dialog-title");
		heading.setWrapText(true);
		Label subtitle = new Label(description);
		subtitle.getStyleClass().add("dialog-subtitle");
		subtitle.setWrapText(true);
		String normalized = title.toLowerCase(java.util.Locale.ROOT);
		Label icon = new Label(normalized.contains("editar") ? "✎" : normalized.contains("novo") || normalized.contains("nova") ? "+" : "i");
		icon.getStyleClass().addAll("dialog-action-icon", "info-icon");
		javafx.scene.layout.HBox titleRow = new javafx.scene.layout.HBox(12, icon, heading);
		titleRow.setAlignment(javafx.geometry.Pos.CENTER_LEFT);
		VBox header = new VBox(7, titleRow, subtitle);
		header.getStyleClass().add("dialog-heading");
		pane.setHeader(header);
		return pane;
	}

	static DialogPane style(Dialog<?> dialog, Window owner) {
		if (owner != null && dialog.getOwner() == null) {
			dialog.initOwner(owner);
		}
		DialogPane pane = dialog.getDialogPane();
		pane.getStyleClass().add("app-dialog");
		URL stylesheet = DialogDesign.class.getResource("/css/app.css");
		if (stylesheet != null) {
			pane.getStylesheets().add(stylesheet.toExternalForm());
		}
		UiPreferences.get().attach(pane);
		return pane;
	}

	static void validation(Window owner, String message) {
		javafx.scene.control.Alert alert = new javafx.scene.control.Alert(javafx.scene.control.Alert.AlertType.WARNING);
		configure(alert, owner, "Confira os dados", "Revise o campo indicado e tente novamente.");
		Label text = new Label(message);
		text.setWrapText(true);
		alert.getDialogPane().setContent(text);
		alert.getButtonTypes().setAll(new javafx.scene.control.ButtonType("Entendi", javafx.scene.control.ButtonBar.ButtonData.OK_DONE));
		DialogDesignAction.show(alert);
	}

	static void actionIcon(Dialog<?> dialog) {
		String title = dialog.getTitle() == null ? "" : dialog.getTitle().toLowerCase(java.util.Locale.ROOT);
		boolean danger = title.contains("excluir");
		boolean changeStatus = title.contains("status") || title.contains("encerrar")
				|| title.contains("reativar") || title.contains("disponibilidade");
		Label icon = new Label(danger ? "×" : title.contains("editar") ? "✎" : changeStatus ? "↻" : "i");
		icon.getStyleClass().addAll("dialog-action-icon", danger ? "danger-icon" : "info-icon");
		dialog.setGraphic(icon);
		dialog.getDialogPane().getButtonTypes().forEach(type -> {
			if (type.getButtonData() == javafx.scene.control.ButtonBar.ButtonData.OK_DONE) {
				var node = dialog.getDialogPane().lookupButton(type);
				if (node != null) node.getStyleClass().add(danger ? "btn-danger" : "btn-primary");
			}
		});
	}

	static ScrollPane form(VBox fields, int... fullWidthFields) {
		GridPane grid = new GridPane();
		grid.getStyleClass().add("dialog-grid");
		grid.setHgap(18);
		grid.setVgap(16);
		for (int i = 0; i < 2; i++) {
			ColumnConstraints column = new ColumnConstraints();
			column.setPercentWidth(50);
			column.setHgrow(Priority.ALWAYS);
			grid.getColumnConstraints().add(column);
		}
		var children = new ArrayList<>(fields.getChildren());
		fields.getChildren().clear();
		int row = 0;
		int column = 0;
		for (int index = 0; index < children.size(); index++) {
			Node field = children.get(index);
			boolean fullWidth = index == children.size() - 1 || Arrays.binarySearch(fullWidthFields, index) >= 0;
			if (fullWidth) {
				if (column != 0) {
					row++;
				}
				grid.add(field, 0, row++, 2, 1);
				column = 0;
			} else {
				grid.add(field, column++, row);
				if (column == 2) {
					column = 0;
					row++;
				}
			}
		}
		ScrollPane scroll = new ScrollPane(grid);
		scroll.getStyleClass().add("dialog-scroll");
		scroll.setFitToWidth(true);
		scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		scroll.setMinHeight(0);
		scroll.setMaxHeight(Math.max(180, Screen.getPrimary().getVisualBounds().getHeight() - 270));
		return scroll;
	}
}
