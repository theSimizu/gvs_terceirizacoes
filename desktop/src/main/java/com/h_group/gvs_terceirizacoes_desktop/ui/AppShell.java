package com.h_group.gvs_terceirizacoes_desktop.ui;

import com.h_group.gvs_terceirizacoes_desktop.dto.UserDTO;
import com.h_group.gvs_terceirizacoes_desktop.service.AuthService;
import com.h_group.gvs_terceirizacoes_desktop.session.AuthSession;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Parent;
import javafx.scene.control.Button;
import javafx.scene.control.Label;
import javafx.scene.control.ScrollPane;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.FlowPane;
import javafx.scene.layout.Priority;
import javafx.scene.layout.Region;
import javafx.scene.layout.StackPane;
import javafx.scene.layout.VBox;
import javafx.stage.Window;
import javafx.scene.shape.SVGPath;

/**
 * Monta navegação, cabeçalho e área de conteúdo da aplicação autenticada.
 * Os controles administrativos dependem do perfil da sessão; a proteção definitiva
 * continua sendo aplicada pelo backend.
 */
public class AppShell {

	private static final String DASHBOARD = "dashboard";

	private Page activePage;
	private ScrollPane mainScroll;
	private final Navigator navigator;
	private final AuthService authService;
	private final AuthSession authSession;

	private final Map<String, Page> pages = new LinkedHashMap<>();
	private final Map<String, Node> builtPages = new HashMap<>();
	private final List<Button> navButtons = new ArrayList<>();
	private final Label pageTitle = new Label();
	private final Label pageSubtitle = new Label();
	private final HBox actionBox = new HBox(12);
	private final Label loadingLabel = new Label("Carregando dados...");
	private final Label messageLabel = new Label();
	private final VBox appearanceHost = new VBox();
	private final StackPane contentHost = new StackPane();

	public AppShell(
			Navigator navigator,
			AuthService authService,
			AuthSession authSession,
			PageDependencies dependencies) {
		this.navigator = navigator;
		this.authService = authService;
		this.authSession = authSession;

		pages.put(DASHBOARD, new DashboardPage(this, dependencies.dashboardService()));
		pages.put("clientes", new ClientsPage(this, dependencies.clientService(),
				dependencies.clientValidator(), dependencies.auditLog()));
		pages.put("prestadores", new ProvidersPage(this, dependencies.providerService(),
				dependencies.providerValidator(), dependencies.auditLog()));
		pages.put("contratos", new ContractsPage(this, dependencies.contractService(),
				dependencies.contractValidator(), dependencies.clientService(), dependencies.providerService(),
				dependencies.auditLog()));
		pages.put("ordens", new ServiceOrdersPage(this, dependencies.serviceOrderService(),
				dependencies.serviceOrderValidator(), dependencies.contractService(), dependencies.auditLog()));
		pages.put("historico", new HistoryPage(this, dependencies.historyService(), dependencies.contractService()));
		if (authSession.isAdministrator()) pages.put("usuarios", new UsersPage(this, dependencies.userService()));
		pages.put("sobre", new AboutPage());
	}

	public Parent build() {
		BorderPane root = new BorderPane();
		root.getStyleClass().add("dashboard-root");
		root.getProperties().put("appearance-host", appearanceHost);
		root.setTop(buildIdentityHeader());
		root.setLeft(buildSidebar());
		root.setCenter(buildMain());
		navigate(DASHBOARD);
		return root;
	}

	public void navigate(String target) {
		Page page = pages.get(target);
		if (page == null) {
			return;
		}

		if (activePage != null) FxAsync.invalidate(activePage);
		activePage = page;

		for (Button button : navButtons) {
			button.getStyleClass().remove("active");
			if (target.equals(button.getUserData())) {
				button.getStyleClass().add("active");
			}
		}

		pageTitle.setText(page.title());
		pageSubtitle.setText(switch (target) {
			case "clientes" -> "Pessoas, empresas e conexões que fazem seu negócio acontecer.";
			case "prestadores" -> "Encontre profissionais e acompanhe a disponibilidade da equipe.";
			case "contratos" -> "Organize os acordos e mantenha cada parceria por perto.";
			case "ordens" -> "Do planejamento à conclusão, acompanhe cada serviço.";
			case "historico" -> "Consulte os movimentos registrados na sua operação.";
			default -> "Uma visão do seu dia, dos seus serviços e das próximas entregas.";
		});
		actionBox.getChildren().clear();
		Node action = page.action();
		if (action != null) {
			actionBox.getChildren().add(action);
		}

		clearError();
		setLoading(false);
		contentHost.getChildren().setAll(builtPages.computeIfAbsent(target, key -> page.build()));
		page.onShow();
	}

	public void setLoading(boolean loading) {
		loadingLabel.setVisible(loading);
		loadingLabel.setManaged(loading);
	}

	public void showError(String text) {
		if (mainScroll != null) mainScroll.setVvalue(0);
		messageLabel.setText(text);
		messageLabel.setVisible(true);
		messageLabel.setManaged(true);
	}

	public void clearError() {
		messageLabel.setVisible(false);
		messageLabel.setManaged(false);
	}

	public void sessionExpired() {
		pages.values().forEach(FxAsync::invalidate);
		authService.logout();
		navigator.showLogin("Sessão expirada. Faça login novamente.");
	}

	public Window window() {
		return contentHost.getScene() == null ? null : contentHost.getScene().getWindow();
	}

	public boolean canManageRegistries() {
		return authSession.isAdministrator();
	}

	public boolean canDelete() {
		return authSession.isAdministrator();
	}

	private VBox buildSidebar() {
		VBox header = new VBox();
		header.getStyleClass().add("sidebar-header");
		header.setAlignment(Pos.CENTER_LEFT);

		VBox nav = new VBox(8);
		nav.setMinHeight(0);
		nav.getStyleClass().add("sidebar-nav");
		VBox.setVgrow(nav, Priority.ALWAYS);
		pages.forEach((target, page) -> { if (!target.equals("usuarios")) nav.getChildren().add(navButton(page.title(), target)); });

		VBox footer = new VBox(12);
		footer.getStyleClass().add("sidebar-footer");
		footer.getChildren().addAll(buildUserInfo(), buildLogoutButton());

		VBox sidebar = new VBox(header, nav, footer);
		sidebar.setMinHeight(0);
		sidebar.getStyleClass().add("sidebar");
		sidebar.setPrefWidth(244);
		sidebar.setMinWidth(0);
		sidebar.setMaxWidth(Double.MAX_VALUE);
		sidebar.setMinWidth(220);
		sidebar.setMaxWidth(244);
		Runnable arrange = () -> {
			boolean compact = UiPreferences.get().current().fontPercent() >= 150
					|| (sidebar.getHeight() > 0 && sidebar.getHeight() < 620);
			sidebar.getStyleClass().remove("compact-sidebar");
			if(compact) sidebar.getStyleClass().add("compact-sidebar");
			sidebar.setMinWidth(compact ? 112 : 244);
			sidebar.setPrefWidth(compact ? 112 : 244);
			sidebar.setMaxWidth(compact ? 112 : 244);
			header.setStyle("-fx-padding: 0;");

			for (Button button : navButtons) {
				button.setContentDisplay(compact ? javafx.scene.control.ContentDisplay.GRAPHIC_ONLY : javafx.scene.control.ContentDisplay.LEFT);
				button.setTooltip(new javafx.scene.control.Tooltip(button.getText()));
				button.setAccessibleText(button.getText());
			}
			HBox info = (HBox) footer.getChildren().getFirst();
			Node details = info.getChildren().getLast();
			details.setVisible(!compact); details.setManaged(!compact);
			info.setAccessibleText(displayName() + (authSession.isAdministrator() ? ", administrador" : ", usuário"));
		};
		sidebar.heightProperty().addListener((o,a,b) -> arrange.run());
		UiPreferences.get().observe(sidebar, value -> arrange.run());
		return sidebar;
	}

	private Button navButton(String text, String target) {
		Button button = new Button(text);
		button.getStyleClass().add("nav-item");
		button.setUserData(target);
		button.setMaxWidth(Double.MAX_VALUE);
		button.setWrapText(true);
		SVGPath icon = new SVGPath();
		icon.setContent(switch (target) {
			case "clientes" -> "M7 10 A3 3 0 1 0 7 4 A3 3 0 1 0 7 10 M1 19 C1 12 13 12 13 19 M15 5 A3 3 0 0 1 15 11 M17 13 C20 14 21 16 21 19";
			case "prestadores" -> "M3 7 H19 V19 H3 Z M7 7 V3 H15 V7 M3 12 H19 M9 11 V14 H13 V11";
			case "contratos" -> "M5 2 H15 L19 6 V21 H5 Z M14 2 V7 H19 M8 11 H16 M8 15 H16 M8 18 H13";
			case "ordens" -> "M4 3 H20 V21 H4 Z M8 8 L10 10 L14 6 M8 14 H16 M8 18 H16";
			case "sobre" -> "M12 1 A11 11 0 0 0 8.5 22.4 V19.8 C5.5 20.5 5.5 18.3 4.3 17.8 C3.5 17.2 4.5 17.2 4.5 17.2 C5.5 17.3 6 18.3 6 18.3 C7 20 8.7 19.4 9 19 C9.1 18.2 9.5 17.6 10 17.3 C6.8 16.9 3.5 15.7 3.5 10.9 C3.5 9.6 4 8.5 4.8 7.6 C4.6 7 4.2 5.8 4.9 4.4 C4.9 4.4 6 4 8.5 5.7 C10.8 5.1 13.2 5.1 15.5 5.7 C18 4 19.1 4.4 19.1 4.4 C19.8 5.8 19.4 7 19.2 7.6 C20 8.5 20.5 9.6 20.5 10.9 C20.5 15.7 17.2 16.9 14 17.3 C14.8 17.8 15 18.6 15 19.8 V22.4 A11 11 0 0 0 12 1 Z";
			case "historico" -> "M3 10 A9 9 0 1 1 5 19 M3 3 V10 H10 M12 7 V13 L16 15";
			default -> "M2 2 H9 V9 H2 Z M14 2 H21 V9 H14 Z M2 14 H9 V21 H2 Z M14 14 H21 V21 H14 Z";
		});
		icon.getStyleClass().add("nav-icon");
		StackPane iconBox = new StackPane(icon);
		iconBox.setMinSize(24, 24);
		iconBox.setPrefSize(24, 24);
		iconBox.setMaxSize(24, 24);
		button.setGraphic(iconBox);
		button.setGraphicTextGap(12);
		button.setAlignment(Pos.CENTER_LEFT);
		button.setOnAction(event -> navigate(target));
		navButtons.add(button);
		return button;
	}

	private HBox buildUserInfo() {
		Label avatar = new Label(initials());
		avatar.getStyleClass().add("avatar");

		Label name = new Label(displayName());
		name.getStyleClass().add("user-name");
		name.setWrapText(true);

		Label role = new Label(authSession.isAdministrator() ? "Administrador ▾" : "Usuário");
		role.getStyleClass().add("user-role");

		VBox details = new VBox(2, name, role);
		HBox.setHgrow(details, Priority.ALWAYS);

		HBox info = new HBox(12, avatar, details);
		if (authSession.isAdministrator()) {
			javafx.scene.control.MenuItem access = new javafx.scene.control.MenuItem("Gerenciar perfis de acesso");
			access.setOnAction(event -> navigate("usuarios"));
			javafx.scene.control.ContextMenu menu = new javafx.scene.control.ContextMenu(access);
			info.setAccessibleRole(javafx.scene.AccessibleRole.MENU_BUTTON);
			info.setAccessibleText("Perfil administrador. Abrir opções."); info.setFocusTraversable(true);
			info.getStyleClass().add("profile-menu");
			javafx.scene.control.Tooltip.install(info,new javafx.scene.control.Tooltip("Perfil administrador · gerenciar perfis de acesso"));
			info.setOnMouseClicked(event -> menu.show(info, javafx.geometry.Side.TOP,0,0));
			info.setOnKeyPressed(event -> { if(event.getCode()==javafx.scene.input.KeyCode.ENTER || event.getCode()==javafx.scene.input.KeyCode.SPACE) { menu.show(info,javafx.geometry.Side.TOP,0,0); event.consume(); } });
			info.getProperties().put("profile-menu",menu);
		}
		info.setAlignment(Pos.CENTER_LEFT);
		return info;
	}

	private Button buildLogoutButton() {
		Button logoutButton = new Button("Sair");
		logoutButton.getStyleClass().add("logout-button");
		logoutButton.setMaxWidth(Double.MAX_VALUE);
		logoutButton.setOnAction(event -> {
			pages.values().forEach(FxAsync::invalidate);
			authService.logout();
			navigator.showLogin();
		});
		return logoutButton;
	}

	private HBox buildIdentityHeader() {
		Region gap = new Region(); HBox.setHgrow(gap,Priority.ALWAYS);
		appearanceHost.setMinWidth(0); appearanceHost.setMaxWidth(680);
		appearanceHost.setAlignment(Pos.CENTER_RIGHT);
		HBox.setHgrow(appearanceHost,Priority.ALWAYS);
		HBox header = new HBox(20,BrandMark.create(88),gap,appearanceHost);
		header.setAlignment(Pos.CENTER_LEFT); header.getStyleClass().add("identity-header");
		return header;
	}

	private ScrollPane buildMain() {
		pageTitle.getStyleClass().add("page-title");
		pageTitle.setWrapText(true);

		actionBox.setAlignment(Pos.CENTER_RIGHT);

		Label eyebrow = new Label("ESPAÇO DE TRABALHO");
		eyebrow.getStyleClass().add("header-eyebrow");
		pageSubtitle.getStyleClass().add("page-subtitle");
		pageSubtitle.setWrapText(true);
		VBox heading = new VBox(4, pageTitle, pageSubtitle);
		heading.setMinWidth(0);
		HBox.setHgrow(heading, Priority.ALWAYS);
		heading.setMaxWidth(650);
		VBox tools = new VBox(10, actionBox);
		tools.setPrefWidth(460);
		tools.setMinWidth(260);
		tools.setMaxWidth(500);
		tools.setAlignment(Pos.TOP_RIGHT);
		javafx.scene.layout.GridPane header = new javafx.scene.layout.GridPane();
		header.setHgap(20); header.setVgap(12); header.setMinWidth(0);
		header.getStyleClass().add("top-header");
		javafx.scene.layout.ColumnConstraints left = new javafx.scene.layout.ColumnConstraints();
		left.setHgrow(Priority.ALWAYS); left.setMinWidth(0);
		header.getColumnConstraints().addAll(left,new javafx.scene.layout.ColumnConstraints());
		header.add(heading,0,0); header.add(tools,1,0);
		java.util.function.Consumer<Boolean> arrangeHeader = narrow -> {
			javafx.scene.layout.GridPane.setColumnIndex(tools,narrow?0:1);
			javafx.scene.layout.GridPane.setRowIndex(tools,narrow?1:0);
			tools.setMinWidth(0); tools.setPrefWidth(narrow?Region.USE_COMPUTED_SIZE:380);
			tools.setMaxWidth(narrow?Double.MAX_VALUE:460);
		};
		header.widthProperty().addListener((o,a,b) -> arrangeHeader.accept(b.doubleValue()<740));
		arrangeHeader.accept(true);

		loadingLabel.getStyleClass().add("dashboard-loading");
		loadingLabel.setVisible(false);
		loadingLabel.setManaged(false);

		messageLabel.getStyleClass().add("dashboard-error");
		messageLabel.setWrapText(true);
		messageLabel.setVisible(false);
		messageLabel.setManaged(false);

		contentHost.getStyleClass().add("content-area");
		contentHost.setMinWidth(0);
		VBox.setVgrow(contentHost, Priority.ALWAYS);

		VBox main = new VBox(12, header, loadingLabel, messageLabel, contentHost);
		main.getStyleClass().add("main-content");
		main.setMinWidth(0);
		main.setMinHeight(Region.USE_PREF_SIZE);
		ScrollPane scroll = new ScrollPane(main);
		mainScroll = scroll;
		scroll.getStyleClass().add("main-scroll");
		scroll.setFitToWidth(true);
		scroll.setHbarPolicy(ScrollPane.ScrollBarPolicy.NEVER);
		scroll.setMinWidth(0);
		scroll.setFitToHeight(true);
		return scroll;
	}

	private String displayName() {
		UserDTO user = authSession.getUser();
		if (user != null && user.name() != null && !user.name().isBlank()) {
			return user.name();
		}
		return "Usuário";
	}

	private String initials() {
		UserDTO user = authSession.getUser();
		if (user == null || user.name() == null || user.name().isBlank()) {
			return "GVS";
		}
		StringBuilder initials = new StringBuilder();
		for (String part : user.name().trim().split("\\s+")) {
			initials.append(Character.toUpperCase(part.charAt(0)));
			if (initials.length() == 2) {
				break;
			}
		}
		return initials.toString();
	}


}
