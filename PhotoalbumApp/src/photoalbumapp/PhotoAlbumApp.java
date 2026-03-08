
package photoalbumapp;
import javafx.application.Application;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.SnapshotParameters;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.image.WritableImage;
import javafx.scene.layout.BorderPane;
import javafx.scene.layout.HBox;
import javafx.stage.FileChooser;
import javafx.stage.Stage;
import javafx.scene.transform.Rotate;

import java.io.File;
import java.util.ArrayList;

public class PhotoAlbumApp extends Application {
    private ArrayList<Photo> photos = new ArrayList<>();
    private int currentPhotoIndex = 0;
    private ImageView imageView;
    private Label descriptionLabel;

    public static void main(String[] args) {
        launch(args);
    }

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Photo Album");

        BorderPane root = new BorderPane();
        imageView = new ImageView();
        imageView.setPreserveRatio(true);
        imageView.setFitWidth(600);
        imageView.setFitHeight(400);
        root.setCenter(imageView);

        descriptionLabel = new Label();
        root.setBottom(descriptionLabel);
        BorderPane.setAlignment(descriptionLabel, Pos.CENTER);

        HBox controlPanel = new HBox();
        controlPanel.setAlignment(Pos.CENTER);
        controlPanel.setSpacing(10);
        root.setTop(controlPanel);

        Button addButton = new Button("Add Photo");
        Button deleteButton = new Button("Delete Photo");
        Button prevButton = new Button("Previous");
        Button nextButton = new Button("Next");
        Button rotateButton = new Button("Rotate Photo");
        Button zoomInButton = new Button("Zoom In");
        Button zoomOutButton = new Button("Zoom Out");
        Button descButton = new Button("Add Description");

        addButton.setOnAction(e -> addPhoto(primaryStage));
        deleteButton.setOnAction(e -> deletePhoto());
        prevButton.setOnAction(e -> prevPhoto());
        nextButton.setOnAction(e -> nextPhoto());
        rotateButton.setOnAction(e -> rotatePhoto());
        zoomInButton.setOnAction(e -> zoomIn());
        zoomOutButton.setOnAction(e -> zoomOut());
        descButton.setOnAction(e -> addDescription());

        controlPanel.getChildren().addAll(addButton, deleteButton, prevButton, nextButton, rotateButton, zoomInButton, zoomOutButton, descButton);

        Scene scene = new Scene(root, 800, 600);
        primaryStage.setScene(scene);
        primaryStage.show();
    }

    private void addPhoto(Stage stage) {
        FileChooser fileChooser = new FileChooser();
        fileChooser.getExtensionFilters().add(new FileChooser.ExtensionFilter("Image Files", "*.jpg", "*.jpeg", "*.png", "*.bmp"));
        File file = fileChooser.showOpenDialog(stage);
        if (file != null) {
            Image image = new Image(file.toURI().toString());
            photos.add(new Photo(image, ""));
            displayPhoto(photos.size() - 1);
        }
    }

    private void deletePhoto() {
        if (!photos.isEmpty()) {
            photos.remove(currentPhotoIndex);
            if (!photos.isEmpty()) {
                displayPhoto(0);
            } else {
                imageView.setImage(null);
                descriptionLabel.setText("");
            }
        }
    }

    private void prevPhoto() {
        if (!photos.isEmpty()) {
            currentPhotoIndex = (currentPhotoIndex - 1 + photos.size()) % photos.size();
            displayPhoto(currentPhotoIndex);
        }
    }

    private void nextPhoto() {
        if (!photos.isEmpty()) {
            currentPhotoIndex = (currentPhotoIndex + 1) % photos.size();
            displayPhoto(currentPhotoIndex);
        }
    }

    private void rotatePhoto() {
        if (!photos.isEmpty()) {
            Photo photo = photos.get(currentPhotoIndex);
            photo.rotate();
            displayPhoto(currentPhotoIndex);
        }
    }

    private void zoomIn() {
        if (!photos.isEmpty()) {
            imageView.setFitWidth(imageView.getFitWidth() + 50);
            imageView.setFitHeight(imageView.getFitHeight() + 50);
        }
    }

    private void zoomOut() {
        if (!photos.isEmpty()) {
            imageView.setFitWidth(imageView.getFitWidth() - 50);
            imageView.setFitHeight(imageView.getFitHeight() - 50);
        }
    }

    private void addDescription() {
        if (!photos.isEmpty()) {
            TextInputDialog dialog = new TextInputDialog();
            dialog.setTitle("Add Description");
            dialog.setHeaderText("Enter a description for this photo:");
            dialog.setContentText("Description:");
            dialog.showAndWait().ifPresent(description -> {
                photos.get(currentPhotoIndex).setDescription(description);
                descriptionLabel.setText(description);
            });
        }
    }

    private void displayPhoto(int index) {
        currentPhotoIndex = index;
        Photo photo = photos.get(index);
        imageView.setImage(photo.getImage());
        descriptionLabel.setText(photo.getDescription());
    }

    private static class Photo {
        private Image image;
        private String description;
        private double rotation = 0;

        public Photo(Image image, String description) {
            this.image = image;
            this.description = description;
        }

        public Image getImage() {
            return image;
        }

        public String getDescription() {
            return description;
        }

        public void setDescription(String description) {
            this.description = description;
        }

        public void rotate() {
            rotation += 90;
            if (rotation == 360) {
                rotation = 0;
            }
            image = rotateImage(image, rotation);
        }

        private Image rotateImage(Image image, double angle) {
            ImageView imageView = new ImageView(image);
            imageView.getTransforms().add(new Rotate(angle, image.getWidth() / 2, image.getHeight() / 2));
            SnapshotParameters params = new SnapshotParameters();
            params.setFill(javafx.scene.paint.Color.TRANSPARENT);
            WritableImage rotatedImage = imageView.snapshot(params, null);
            return rotatedImage;
        }
    }
}
