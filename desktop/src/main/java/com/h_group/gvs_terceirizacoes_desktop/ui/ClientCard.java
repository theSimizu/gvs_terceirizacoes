package com.h_group.gvs_terceirizacoes_desktop.ui;

import com.h_group.gvs_terceirizacoes_desktop.dto.ClientDTO;
import java.util.Locale;
import java.util.function.Consumer;
import javafx.geometry.Pos;
import javafx.scene.control.Button;
import javafx.scene.control.Hyperlink;
import javafx.scene.control.Label;
import javafx.scene.control.Tooltip;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.VBox;

final class ClientCard {

	private ClientCard() { }

	static VBox create(ClientDTO client, boolean editable, Runnable edit, Runnable toggle,
			Runnable delete, Consumer<String> openWhatsApp) {
		boolean active = "active".equalsIgnoreCase(client.status());
		String name = client.legalName() == null ? "Cliente" : client.legalName();
		String digits = client.cnpj() == null ? "" : client.cnpj().replaceAll("\\D", "");
		String[] words = name.trim().split("\\s+");
		String initials = words[0].isEmpty() ? "CL" : words[0].substring(0, 1)
				+ (words.length > 1 ? words[words.length - 1].substring(0, 1) : "");
		Label avatar = new Label(initials.toUpperCase(Locale.ROOT));
		avatar.getStyleClass().add("client-avatar");
		Label type = label(digits.length() == 11 ? "PESSOA FÍSICA" : "PESSOA JURÍDICA", "client-type");
		Label status = label(active ? "Ativo" : "Inativo", "status-badge");
		status.getStyleClass().add(active ? "status-active" : "status-inactive");
		Region space = new Region();
		HBox.setHgrow(space, Priority.ALWAYS);
		HBox top = new HBox(10, avatar, space, status);
		top.setAlignment(Pos.CENTER_LEFT);
		Label title = label(name, "client-name");
		Label document = label((digits.length() == 11 ? "CPF  " : "CNPJ  ") + InputMasks.formatCpfCnpj(digits), "client-document");
		Label email = label(client.email() == null ? "E-mail não informado" : client.email(), "client-email");
		Hyperlink phone = new Hyperlink("WhatsApp · " + (client.phone() == null ? "Sem telefone" : client.phone()));
		phone.getStyleClass().add("whatsapp-link");
		phone.setWrapText(true);
		phone.setAccessibleText("Abrir conversa no WhatsApp com " + name + ", telefone " + client.phone());
		phone.setDisable(WhatsAppLink.forPhone(client.phone()).isEmpty());
		phone.setTooltip(new Tooltip(phone.isDisable() ? "Telefone com DDD não disponível" : "Abrir conversa; a mensagem será escrita por você no WhatsApp"));
		phone.setOnAction(event -> openWhatsApp.accept(client.phone()));
		VBox card = new VBox(10, top, type, title, document, email, phone);
		card.getStyleClass().add("client-card");
		if(client.address()!=null && !client.address().isBlank()) card.getChildren().add(label(client.address(),"client-address"));
		card.setMinWidth(0);
		card.setMaxWidth(Double.MAX_VALUE);
		if (editable) {
			Button editButton = button("Editar", "btn-secondary", edit);
			Button toggleButton = button(active ? "Desativar" : "Ativar", "btn-link-warning", toggle);
			Button deleteButton = button("Excluir", "btn-link-danger", delete);
			FlowPane actions = new FlowPane(12, 8, editButton, toggleButton, deleteButton);
			actions.getStyleClass().add("client-card-actions");
			card.getChildren().add(actions);
		}
		return card;
	}

	private static Label label(String text, String style) {
		Label label = new Label(text);
		label.getStyleClass().add(style);
		label.setWrapText(true);
		label.setMinWidth(0);
		label.setMaxWidth(Double.MAX_VALUE);
		return label;
	}

	private static Button button(String text, String style, Runnable action) {
		Button button = new Button(text);
		button.getStyleClass().addAll(style, "action-button");
		button.setOnAction(event -> action.run());
		return button;
	}
}
