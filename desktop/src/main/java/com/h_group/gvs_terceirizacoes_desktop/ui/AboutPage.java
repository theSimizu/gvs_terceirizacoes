package com.h_group.gvs_terceirizacoes_desktop.ui;
import javafx.scene.Node;
import javafx.scene.control.Label;
import javafx.scene.control.Hyperlink;
import javafx.scene.layout.VBox;
import java.awt.Desktop;
import java.net.URI;

final class AboutPage implements Page {
	public String title() { return "Sobre"; }
	public Node action() { return null; }
	public void onShow() {}
	public Node build() {
		Label title=new Label("GVS Terceirizações · Grupo H"); title.getStyleClass().add("page-title");
		Label description=new Label("Projeto Interdisciplinar do 3º semestre de ADS — FATEC Indaiatuba (2026).\n\nGestão de clientes, prestadores, contratos e ordens de serviço. O desktop JavaFX acessa uma API Java Spring Boot; os dados ficam no MySQL do servidor. As estações compartilham a mesma API na rede.\n\nAdministradores mantêm cadastros e perfis; usuários consultam os dados e operam as ordens de serviço.");
		description.setWrapText(true);
		Hyperlink link=new Hyperlink("Abrir projeto no GitHub");
		Label feedback=new Label(); feedback.setWrapText(true);
		link.setOnAction(e -> { try { Desktop.getDesktop().browse(URI.create("https://github.com/theSimizu/gvs_terceirizacoes")); }
			catch(Exception ex) { feedback.setText("Acesse github.com/theSimizu/gvs_terceirizacoes no navegador."); } });
		VBox card=new VBox(20,BrandMark.create(140),title,description,link,feedback);
		card.getStyleClass().add("chart-card"); return card;
	}
}
