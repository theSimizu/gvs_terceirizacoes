package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.util.List;
import java.util.Objects;
import java.util.stream.Stream;
import javafx.scene.image.Image;

final class CompanyIcon {

	private CompanyIcon() {
	}

	static List<Image> load() {
		// O ícone nativo do JavaFX aceita PNG, mas descarta o formato de Canvas.snapshot().
		return Stream.of("/images/icone-gvs-32.png", "/images/icone-gvs-128.png")
				.map(CompanyIcon.class::getResource)
				.filter(Objects::nonNull)
				.map(resource -> new Image(resource.toExternalForm()))
				.filter(icon -> !icon.isError())
				.toList();
	}
}
