package ui;

import atlantafx.base.theme.PrimerLight;
import javafx.application.Application;
import javafx.beans.property.SimpleStringProperty;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.layout.BorderPane;
import javafx.stage.DirectoryChooser;
import javafx.stage.Stage;
import java.io.File;

public class App extends Application {
	@Override
	public void start(Stage stage) {
		Application.setUserAgentStylesheet(new PrimerLight().getUserAgentStylesheet());
		
		var files = new TableView<File>();
		var open = new Button("Open directory");
		open.setOnAction(event -> {
			File directory = new DirectoryChooser().showDialog(stage);
			if (directory != null) {
				File[] found = directory.listFiles(File::isFile);
				if (found != null) {
					files.getItems().setAll(found);
				}
			}
		});
		
		var name = new TableColumn<File, String>("File");
		name.setCellValueFactory(c ->
				new SimpleStringProperty(c.getValue().getName()));
		name.setPrefWidth(500.0);
		files.getColumns().add(name);
		
		stage.setScene(new Scene(new BorderPane(files, new ToolBar(open), null, null, null), 900, 600));
		stage.setTitle("mRedactor");
		stage.show();
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
