package com.h_group.gvs_terceirizacoes_desktop.ui;

import javafx.scene.canvas.Canvas;
import javafx.scene.image.Image;
import javafx.scene.paint.Color;
import javafx.scene.text.Font;
import javafx.scene.text.FontWeight;
import javafx.scene.text.TextAlignment;

/** Ícone nativo quadrado, desenhado sem distorcer a imagem retangular da marca. */
final class CompanyIcon {
	private CompanyIcon() {}
	static Image create(int size) {
		Canvas canvas = new Canvas(size,size);
		var pen = canvas.getGraphicsContext2D();
		pen.setFill(Color.web("#edf4f7")); pen.fillRect(0,0,size,size);
		var resource=CompanyIcon.class.getResource("/images/logo.png");
		if(resource != null) {
			Image logo=new Image(resource.toExternalForm());
			double scale=Math.min(size*.88/logo.getWidth(),size*.88/logo.getHeight());
			double width=logo.getWidth()*scale, height=logo.getHeight()*scale;
			pen.drawImage(logo,(size-width)/2,(size-height)/2,width,height);
		}
		return canvas.snapshot(null,null);
	}
}
