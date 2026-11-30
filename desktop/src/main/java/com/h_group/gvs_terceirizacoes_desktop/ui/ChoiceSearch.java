package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.text.Normalizer;
import java.util.List;
import java.util.Locale;
import java.util.function.Function;
import javafx.collections.FXCollections;
import javafx.collections.transformation.FilteredList;
import javafx.scene.control.ComboBox;
import javafx.scene.control.TextField;

final class ChoiceSearch {
	private ChoiceSearch() {}
	static <T> TextField attach(ComboBox<T> choice, List<T> source, Function<T,String> text, String prompt) {
		T selected = choice.getValue();
		FilteredList<T> filtered = new FilteredList<>(FXCollections.observableArrayList(source));
		choice.setItems(filtered); choice.setValue(selected);
		choice.setMinWidth(0); choice.setVisibleRowCount(7);
		TextField search = new TextField();
		search.setPromptText(prompt); search.setAccessibleText(prompt);
		search.getStyleClass().add("form-input"); search.setMinWidth(0);
		search.textProperty().addListener((o,a,b) -> {
			T current = choice.getValue();
			String query = normalize(b);
			filtered.setPredicate(item -> normalize(text.apply(item)).contains(query));
			choice.setValue(filtered.contains(current) ? current : null);
		});
		return search;
	}
	private static String normalize(String value) {
		return Normalizer.normalize(value == null ? "" : value,Normalizer.Form.NFD)
				.replaceAll("\\p{M}","").replaceAll("[^\\p{L}\\p{N}]", "").toLowerCase(Locale.ROOT).trim();
	}
}
