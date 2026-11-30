package com.h_group.gvs_terceirizacoes_desktop.ui;
import com.h_group.gvs_terceirizacoes_desktop.dto.UserDTO;
import com.h_group.gvs_terceirizacoes_desktop.service.UserService;
import com.h_group.gvs_terceirizacoes_desktop.api.ApiException;
import javafx.scene.Node;
import javafx.scene.control.*;
import javafx.scene.layout.*;
import javafx.collections.FXCollections;

final class UsersPage implements Page {
	private final AppShell shell;
	private final UserService service;
	private final VBox entries=new VBox(12);
	private final Button refresh=new Button("Atualizar");
	UsersPage(AppShell shell,UserService service) {
		this.shell=shell; this.service=service;
		refresh.getStyleClass().add("btn-secondary"); refresh.setOnAction(e -> onShow());
	}
	public String title() { return "Perfis de acesso"; }
	public Node action() { return refresh; }
	public Node build() { return entries; }
	public void onShow() {
		shell.clearError(); refresh.setDisable(true); entries.setDisable(true);
		FxAsync.runLatest(this, service::findAll, users -> {
			entries.getChildren().clear(); refresh.setDisable(false); entries.setDisable(false);
			users.forEach(user -> {
				Label name=new Label(user.name()+" · "+user.email()); name.setWrapText(true);
				Label role=new Label(user.isAdministrator()?"Administrador":"Usuário");
				Button change=new Button(user.isAdministrator()?"Tornar usuário":"Tornar administrador");
				change.getStyleClass().add("btn-secondary");
				change.setOnAction(e -> change(user));
				VBox card=new VBox(8,name,role,change); card.getStyleClass().add("stat-card");
				entries.getChildren().add(card);
			});
		}, this::failure);
	}
	private void change(UserDTO user) {
		Alert confirm=new Alert(Alert.AlertType.CONFIRMATION);
		DialogDesign.configure(confirm,shell.window(),"Alterar perfil","Alterar as permissões de "+user.name()+"? A mudança valerá também para sessões já abertas.");
		ButtonType apply=new ButtonType("Alterar perfil",ButtonBar.ButtonData.OK_DONE);
		confirm.getButtonTypes().setAll(apply,ButtonType.CANCEL);
		if (DialogDesignAction.show(confirm).orElse(ButtonType.CANCEL)!=apply) return;
		entries.setDisable(true);
		FxAsync.runLatest(this, () -> service.updateRole(user.id(),user.isAdministrator()?"user":"adm"),saved -> {
			entries.setDisable(false); onShow();
		},this::failure);
	}
	private void failure(Throwable error) {
		entries.setDisable(false); refresh.setDisable(false);
		if(error instanceof ApiException api && api.getStatus()==401) { shell.sessionExpired(); return; }
		String message=error instanceof ApiException api && api.getStatus()==409
			?"Não é possível remover seu próprio perfil de administrador nem o último administrador."
			:"Não foi possível gerenciar os perfis. Confira sua permissão e a conexão.";
		shell.showError(message);
	}
}
