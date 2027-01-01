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
import java.util.Set;
import java.util.Vector;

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
		
		var modeLabel = new Label("Mode:");
		var modeEditAlbum = new RadioButton("Edit album");
		var modeEditDirectory = new RadioButton("Edit files in directory");
		var modeRemoveMultiplyTags = new RadioButton("Remove multiplied tags");
		
		var modeToggleGroup = new ToggleGroup();
		modeEditAlbum.setToggleGroup(modeToggleGroup);
		modeEditDirectory.setToggleGroup(modeToggleGroup);
		modeRemoveMultiplyTags.setToggleGroup(modeToggleGroup);
		
		var name = new TableColumn<File, String>("File");
		name.setCellValueFactory(c ->
				new SimpleStringProperty(c.getValue().getName()));
		name.setPrefWidth(500.0);
		files.getColumns().add(name);
		
		stage.setScene(new Scene(new BorderPane(
				files,
				new ToolBar(open, modeLabel, modeEditAlbum, modeEditDirectory, modeRemoveMultiplyTags),
				null, null, null),
				900, 600));
		stage.setTitle("mRedactor");
		stage.show();
	}
	
	public static void main(String[] args) {
		launch(args);
	}
}
