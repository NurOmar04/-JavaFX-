// BooksMultiWindowApp.java — версия с поддержкой изображений
import javafx.application.Application;
import javafx.beans.property.*;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.geometry.Insets;
import javafx.geometry.Pos;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.stage.Stage;

import java.io.File;
import java.time.LocalDate;

public class BooksMultiWindowApp extends Application {

    private final ObservableList<Book> books = FXCollections.observableArrayList();

    private TextField titleField;
    private ComboBox<String> genreCombo;
    private ToggleGroup languageGroup;
    private Slider popularitySlider;
    private DatePicker datePicker;
    private ImageView imageView;

    private Scene welcomeScene, scene2, scene3, scene4, scene5, resultScene;

    @Override
    public void start(Stage primaryStage) {
        primaryStage.setTitle("Анкета — Вариант 13: Книги");

        welcomeScene = createWelcomeScene(primaryStage);
        scene2 = createScene2(primaryStage);
        scene3 = createScene3(primaryStage);
        scene4 = createScene4(primaryStage);
        scene5 = createScene5(primaryStage);
        resultScene = createResultScene(primaryStage);

        primaryStage.setScene(welcomeScene);
        primaryStage.setMinWidth(650);
        primaryStage.setMinHeight(480);
        primaryStage.show();
    }

    private Scene createWelcomeScene(Stage stage) {
        VBox root = new VBox(20);
        root.setPadding(new Insets(24));
        root.setAlignment(Pos.CENTER);

        Label hello = new Label("Добро пожаловать!\nАнкета — Вариант 13: КНИГИ");
        hello.setStyle("-fx-font-size: 22px; -fx-font-weight: bold;");
        Label hint = new Label("Нажмите «Начать», чтобы заполнить анкету по книге.");

        Button startBtn = new Button("Начать");
        startBtn.setOnAction(e -> stage.setScene(scene2));

        root.getChildren().addAll(hello, hint, startBtn);
        return new Scene(root);
    }

    private Scene createScene2(Stage stage) {
        VBox root = new VBox(14);
        root.setPadding(new Insets(18));

        Label header = new Label("Окно 2 — Жанр и изображение книги");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        titleField = new TextField();
        titleField.setPromptText("Введите название книги");

        genreCombo = new ComboBox<>();
        genreCombo.getItems().addAll("Фантастика", "Детектив", "Роман", "Фэнтези", "Биография");
        genreCombo.setPromptText("Выберите жанр");

        // 🔹 Блок с картинкой
        imageView = new ImageView();
        imageView.setFitWidth(180);
        imageView.setFitHeight(250);
        imageView.setPreserveRatio(true);
        imageView.setStyle("-fx-border-color: gray; -fx-border-width: 1;");

        Button chooseImgBtn = new Button("Загрузить картинку");
        chooseImgBtn.setOnAction(e -> {
            File file = new File("C:/Users/Omar/Downloads/book.jpg"); // ⚠️ замени путь на свою картинку
            if (file.exists()) {
                imageView.setImage(new Image(file.toURI().toString()));
            } else {
                Alert a = new Alert(Alert.AlertType.WARNING, "Картинка не найдена по пути:\n" + file);
                a.show();
            }
        });

        HBox imgBox = new HBox(10, imageView, chooseImgBtn);
        imgBox.setAlignment(Pos.CENTER_LEFT);

        HBox nav = navigationButtons(stage, () -> stage.setScene(scene3), () -> stage.setScene(welcomeScene));

        root.getChildren().addAll(header, new Label("Название:"), titleField,
                new Label("Жанр:"), genreCombo, imgBox, nav);
        return new Scene(root);
    }

    private Scene createScene3(Stage stage) {
        VBox root = new VBox(12);
        root.setPadding(new Insets(18));

        Label header = new Label("Окно 3 — Язык книги");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        languageGroup = new ToggleGroup();
        RadioButton rb1 = new RadioButton("Русский");
        RadioButton rb2 = new RadioButton("Английский");
        RadioButton rb3 = new RadioButton("Казахский");
        RadioButton rb4 = new RadioButton("Другой");
        rb1.setToggleGroup(languageGroup);
        rb2.setToggleGroup(languageGroup);
        rb3.setToggleGroup(languageGroup);
        rb4.setToggleGroup(languageGroup);

        VBox radios = new VBox(8, rb1, rb2, rb3, rb4);

        HBox nav = navigationButtons(stage, () -> stage.setScene(scene4), () -> stage.setScene(scene2));

        root.getChildren().addAll(header, radios, nav);
        return new Scene(root);
    }

    private Scene createScene4(Stage stage) {
        VBox root = new VBox(12);
        root.setPadding(new Insets(18));

        Label header = new Label("Окно 4 — Популярность (оценка 1–10)");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        popularitySlider = new Slider(1, 10, 5);
        popularitySlider.setShowTickLabels(true);
        popularitySlider.setShowTickMarks(true);
        popularitySlider.setMajorTickUnit(1);
        popularitySlider.setSnapToTicks(true);

        Label valLabel = new Label("Текущая: 5");
        popularitySlider.valueProperty().addListener((o, ov, nv) ->
                valLabel.setText("Текущая: " + Math.round(nv.doubleValue())));

        HBox nav = navigationButtons(stage, () -> stage.setScene(scene5), () -> stage.setScene(scene3));

        root.getChildren().addAll(header, popularitySlider, valLabel, nav);
        return new Scene(root);
    }

    private Scene createScene5(Stage stage) {
        VBox root = new VBox(12);
        root.setPadding(new Insets(18));

        Label header = new Label("Окно 5 — Дата публикации");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        datePicker = new DatePicker();
        datePicker.setPromptText("Выберите дату");

        Button saveBtn = new Button("Сохранить и показать результат");
        saveBtn.setOnAction(e -> {
            if (validateInputs()) {
                books.add(collectBookFromInputs());
                clearInputs();
                stage.setScene(resultScene);
            }
        });

        HBox nav = navigationButtons(stage, () -> stage.setScene(resultScene), () -> stage.setScene(scene4));
        root.getChildren().addAll(header, datePicker, saveBtn, nav);
        return new Scene(root);
    }

    private Scene createResultScene(Stage stage) {
        VBox root = new VBox(12);
        root.setPadding(new Insets(12));

        Label header = new Label("Результаты");
        header.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

        TableView<Book> table = new TableView<>(books);
        table.setPrefHeight(300);

        TableColumn<Book, String> titleCol = new TableColumn<>("Название");
        titleCol.setCellValueFactory(new PropertyValueFactory<>("title"));

        TableColumn<Book, String> genreCol = new TableColumn<>("Жанр");
        genreCol.setCellValueFactory(new PropertyValueFactory<>("genre"));

        TableColumn<Book, String> langCol = new TableColumn<>("Язык");
        langCol.setCellValueFactory(new PropertyValueFactory<>("language"));

        TableColumn<Book, Integer> rateCol = new TableColumn<>("Рейтинг");
        rateCol.setCellValueFactory(new PropertyValueFactory<>("rating"));

        TableColumn<Book, LocalDate> dateCol = new TableColumn<>("Дата");
        dateCol.setCellValueFactory(new PropertyValueFactory<>("date"));

        table.getColumns().addAll(titleCol, genreCol, langCol, rateCol, dateCol);

        Button addNew = new Button("Добавить новую");
        addNew.setOnAction(e -> stage.setScene(scene2));

        root.getChildren().addAll(header, table, addNew);
        return new Scene(root);
    }

    private HBox navigationButtons(Stage stage, Runnable next, Runnable back) {
        HBox nav = new HBox(10);
        nav.setAlignment(Pos.CENTER_RIGHT);
        Button b1 = new Button("← Назад");
        b1.setOnAction(e -> back.run());
        Button b2 = new Button("Далее →");
        b2.setOnAction(e -> next.run());
        nav.getChildren().addAll(b1, b2);
        return nav;
    }

    private boolean validateInputs() {
        return titleField.getText() != null && !titleField.getText().isEmpty()
                && genreCombo.getValue() != null && languageGroup.getSelectedToggle() != null
                && datePicker.getValue() != null;
    }

    private Book collectBookFromInputs() {
        RadioButton selLang = (RadioButton) languageGroup.getSelectedToggle();
        String imgPath = (imageView.getImage() != null) ? imageView.getImage().getUrl() : "";
        return new Book(
                titleField.getText(),
                genreCombo.getValue(),
                selLang.getText(),
                (int) Math.round(popularitySlider.getValue()),
                datePicker.getValue(),
                imgPath
        );
    }

    private void clearInputs() {
        titleField.clear();
        genreCombo.getSelectionModel().clearSelection();
        languageGroup.selectToggle(null);
        popularitySlider.setValue(5);
        datePicker.setValue(null);
        imageView.setImage(null);
    }

    public static class Book {
        private final SimpleStringProperty title = new SimpleStringProperty();
        private final SimpleStringProperty genre = new SimpleStringProperty();
        private final SimpleStringProperty language = new SimpleStringProperty();
        private final SimpleIntegerProperty rating = new SimpleIntegerProperty();
        private final ObjectProperty<LocalDate> date = new SimpleObjectProperty<>();
        private final SimpleStringProperty imagePath = new SimpleStringProperty();

        public Book(String title, String genre, String language, int rating, LocalDate date, String imgPath) {
            this.title.set(title);
            this.genre.set(genre);
            this.language.set(language);
            this.rating.set(rating);
            this.date.set(date);
            this.imagePath.set(imgPath);
        }

        public String getTitle() { return title.get(); }
        public String getGenre() { return genre.get(); }
        public String getLanguage() { return language.get(); }
        public int getRating() { return rating.get(); }
        public LocalDate getDate() { return date.get(); }
        public String getImagePath() { return imagePath.get(); }
    }

    public static void main(String[] args) {
        launch(args);
    }
}
