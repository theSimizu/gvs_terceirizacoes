package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.math.BigDecimal;
import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.util.function.Function;
import javafx.collections.ListChangeListener;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;

/** Alterna a tabela por registros com campos identificados quando as colunas não cabem. */
final class ResponsiveTable {
	private ResponsiveTable() {}

	static <T> StackPane wrap(TableView<T> table, Function<T,Node> actions) {
		return cards(table, item -> {
			VBox card = new VBox(12);
			card.getStyleClass().add("responsive-record");
			card.setMinWidth(0);
			TilePane fields = new TilePane(14, 10);
			fields.setTileAlignment(javafx.geometry.Pos.TOP_LEFT);
			fields.setMinWidth(0);
			fields.prefTileWidthProperty().bind(javafx.beans.binding.Bindings.createDoubleBinding(() -> {
				double width = fields.getWidth();
				return width >= 420 ? Math.floor((width - fields.getHgap()) / 2) : width;
			}, fields.widthProperty()));
			for (TableColumn<T,?> column : table.getColumns()) {
				if (!column.isVisible() || column.getCellValueFactory() == null) continue;
				String title = column.getGraphic() instanceof Button b ? String.valueOf(b.getUserData())
						: column.getGraphic() instanceof Label l ? l.getText() : column.getText();
				Label caption = new Label(title);
				caption.getStyleClass().add("form-label");
				caption.setWrapText(true);
				Label value = new Label(format(column,column.getCellData(item)));
				value.setWrapText(true); value.setMinWidth(0); value.setMaxWidth(Double.MAX_VALUE);
				VBox field = new VBox(3, caption, value);
				field.setMinWidth(0);
				fields.getChildren().add(field);
			}
			card.getChildren().add(fields);
			Node buttons = actions.apply(item);
			if (buttons != null) card.getChildren().add(buttons);
			return card;
		});
	}

	static <T> StackPane cards(TableView<T> table, Function<T,Node> factory) {
		VBox records = new VBox(14);
		records.getStyleClass().add("responsive-records");
		records.setMinWidth(0);
		StackPane root = new StackPane(table,records);
		root.setMinWidth(0);
		records.disableProperty().bind(table.disableProperty());
		table.setMinWidth(0);
		table.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY_FLEX_NEXT_COLUMN);
		var minimumWidths = new java.util.LinkedHashMap<TableColumn<T, ?>, Double>();
		for (var column : table.getColumns()) {
			if (!"row-actions".equals(column.getId())) {
				double minimum = column.getMinWidth() > 10
						? column.getMinWidth()
						: Math.max(88, column.getPrefWidth() * .60);
				minimumWidths.put(column, minimum);
			}
		}
		Runnable render = () -> {
			records.getChildren().clear();
			for (T item : table.getItems()) records.getChildren().add(factory.apply(item));
			if (table.getItems().isEmpty()) records.getChildren().add(new Label("Nenhum registro encontrado."));
		};
		Runnable arrange = () -> {
			double required = table.getColumns().stream().filter(TableColumn::isVisible)
					.mapToDouble(TableColumn::getMinWidth).sum();
			required += table.getInsets().getLeft() + table.getInsets().getRight() + 2;
			boolean narrow = root.getWidth() > 0 && root.getWidth() < required;
			if (narrow && !records.isManaged()) render.run();
			table.setVisible(!narrow); table.setManaged(!narrow);
			records.setVisible(narrow); records.setManaged(narrow);
		};
		records.setVisible(false);
		records.setManaged(false);
		table.setMinHeight(Region.USE_PREF_SIZE);
		table.setMaxHeight(Region.USE_PREF_SIZE);
		Runnable sizeRows = () -> {
			double height = Math.ceil(Math.max(60, 68 * UiPreferences.get().current().fontPercent() / 100.0));
			table.setFixedCellSize(height);
			table.setPrefHeight(Math.max(54, 46 * UiPreferences.get().current().fontPercent() / 100.0)
					+ height * Math.max(1, table.getItems().size()));
		};
		table.getItems().addListener((ListChangeListener<T>) change -> {
			sizeRows.run();
			if (records.isManaged()) render.run();
		});
		root.widthProperty().addListener((o,a,b) -> arrange.run());
		UiPreferences.get().observe(root, settings -> {
			double scale = settings.fontPercent() / 100.0;
			minimumWidths.forEach((column, width) -> column.setMinWidth(Math.ceil(width * scale)));
			sizeRows.run();
			arrange.run();
		});
		return root;
	}

	private static String format(TableColumn<?,?> column, Object value) {
		if (value == null) return "—";
		if (value instanceof LocalDate date) return date.format(DateTimeFormatter.ofPattern("dd/MM/yyyy"));
		if (value instanceof Instant instant) return DateTimeFormatter.ofPattern("dd/MM/yyyy HH:mm").withZone(ZoneId.systemDefault()).format(instant);
		if (value instanceof BigDecimal money) return InputMasks.formatCurrency(money);
		if (value instanceof Boolean available) return available ? "Disponível" : "Ocupado";
		if ("action".equals(column.getId())) return HistoryFormats.actionLabel(value.toString());
		if (!"status".equals(column.getId())) return value.toString();
		return switch(value.toString()) {
			case "active" -> "Ativo";
			case "inactive" -> "Inativo";
			case "closed" -> "Encerrado";
			case "pending" -> "Pendente";
			case "in_progress" -> "Em andamento";
			case "completed" -> "Concluída";
			case "canceled" -> "Cancelada";
			default -> value.toString();
		};
	}
}
