package com.h_group.gvs_terceirizacoes_desktop.ui;

import java.util.Optional;
import javafx.scene.control.Alert;
import javafx.scene.control.ButtonType;

final class DialogDesignAction {
	private DialogDesignAction() {}
	static Optional<ButtonType> show(Alert alert) {
		DialogDesign.actionIcon(alert);
		return alert.showAndWait();
	}
}
