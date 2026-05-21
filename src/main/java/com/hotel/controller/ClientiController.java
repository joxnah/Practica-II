package com.hotel.controller;

import com.hotel.db.ConnectionPool;
import com.hotel.model.Client;
import com.hotel.service.ExportService;
import com.hotel.service.ThemeService;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.Alert;
import javafx.scene.control.Button;
import javafx.scene.control.ButtonType;
import javafx.scene.control.Label;
import javafx.scene.control.Separator;
import javafx.scene.control.TableCell;
import javafx.scene.control.TableColumn;
import javafx.scene.control.TableView;
import javafx.scene.control.TextField;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.ColumnConstraints;
import javafx.scene.layout.GridPane;
import javafx.scene.layout.HBox;
import javafx.scene.layout.Priority;
import javafx.scene.layout.VBox;
import javafx.stage.Modality;
import javafx.stage.Stage;
import javafx.stage.Window;

public class ClientiController {

  @FXML private TableView<Client> tableClienti;
  @FXML private TableColumn<Client, Integer> colId;
  @FXML private TableColumn<Client, Integer> colVizite;
  @FXML private TableColumn<Client, String> colNume;
  @FXML private TableColumn<Client, String> colPrenume;
  @FXML private TableColumn<Client, String> colEmail;
  @FXML private TableColumn<Client, String> colTelefon;
  @FXML private TableColumn<Client, Void> colActiuni;
  @FXML private TextField searchField;
  @FXML private Label lblTotal;

  private final ObservableList<Client> all = FXCollections.observableArrayList();
  private final ObservableList<Client> filtered = FXCollections.observableArrayList();
  private final ExportService exportService = new ExportService();

  @FXML
  public void initialize() {
    colId.setCellValueFactory(new PropertyValueFactory<>("idClient"));
    colNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
    colPrenume.setCellValueFactory(new PropertyValueFactory<>("prenume"));
    colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
    colTelefon.setCellValueFactory(new PropertyValueFactory<>("telefon"));
    colVizite.setCellValueFactory(new PropertyValueFactory<>("nrVizite"));

    colVizite.setCellFactory(
        col ->
            new TableCell<>() {
              @Override
              protected void updateItem(Integer visits, boolean empty) {
                super.updateItem(visits, empty);
                if (empty || visits == null) {
                  setGraphic(null);
                  setText(null);
                  return;
                }

                Label badge = new Label(String.valueOf(visits));
                badge.getStyleClass().add(visits > 3 ? "badge-done" : "badge-active");
                setGraphic(badge);
                setText(null);
              }
            });

    addActiuniColumn();
    tableClienti.setItems(filtered);
    searchField.textProperty().addListener((obs, oldValue, newValue) -> applyFilter(newValue));

    loadClients();
  }

  @FXML
  public void addClient() {
    showDialog(null);
  }

  @FXML
  public void exportCSV() {
    StringBuilder sb = new StringBuilder("ID,Nume,Prenume,Email,Telefon,Vizite\n");
    for (Client client : all) {
      sb.append(client.getIdClient())
          .append(",")
          .append(csv(client.getNume()))
          .append(",")
          .append(csv(client.getPrenume()))
          .append(",")
          .append(csv(client.getEmail()))
          .append(",")
          .append(csv(client.getTelefon()))
          .append(",")
          .append(client.getNrVizite())
          .append("\n");
    }

    exportService.exportCSV(sb.toString());
    showInfo("Export CSV realizat cu succes.");
  }

  @FXML
  public void prevPage() {}

  @FXML
  public void nextPage() {}

  public void loadClients() {
    all.clear();

    Connection connection = ConnectionPool.get();
    if (connection == null) {
      showError("Nu s-a putut obtine conexiunea la baza de date.");
      return;
    }

    try (PreparedStatement statement =
            connection.prepareStatement("SELECT * FROM clienti ORDER BY id_client");
        ResultSet rs = statement.executeQuery()) {
      while (rs.next()) {
        all.add(
            new Client(
                rs.getInt("id_client"),
                rs.getString("nume"),
                rs.getString("prenume"),
                rs.getString("email"),
                rs.getString("telefon"),
                rs.getDate("data_nasterii"),
                rs.getInt("nr_vizite")));
      }
    } catch (Exception e) {
      showError("Eroare BD: " + e.getMessage());
    } finally {
      ConnectionPool.release(connection);
    }

    applyFilter(searchField.getText());
  }

  private void addActiuniColumn() {
    colActiuni.setCellFactory(
        col ->
            new TableCell<>() {
              private final Button btnEdit = new Button("Edit");
              private final Button btnDelete = new Button("Sterge");
              private final HBox box = new HBox(6, btnEdit, btnDelete);

              {
                btnEdit.getStyleClass().addAll("btn-warning", "btn-sm");
                btnDelete.getStyleClass().addAll("btn-danger", "btn-sm");
                btnEdit.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
                btnDelete.setOnAction(
                    e -> confirmDelete(getTableView().getItems().get(getIndex())));
              }

              @Override
              protected void updateItem(Void value, boolean empty) {
                super.updateItem(value, empty);
                setGraphic(empty ? null : box);
              }
            });
  }

  private void applyFilter(String text) {
    filtered.clear();

    if (text == null || text.isBlank()) {
      filtered.addAll(all);
    } else {
      String query = text.toLowerCase();
      for (Client client : all) {
        if (contains(client.getNume(), query)
            || contains(client.getPrenume(), query)
            || contains(client.getEmail(), query)
            || contains(client.getTelefon(), query)) {
          filtered.add(client);
        }
      }
    }

    lblTotal.setText(
        filtered.size() == all.size()
            ? "Total: " + all.size() + " clienti"
            : "Afisati: " + filtered.size() + " din " + all.size());
  }

  private void showDialog(Client existingClient) {
    Stage dialog = new Stage();
    dialog.initModality(Modality.APPLICATION_MODAL);
    if (tableClienti.getScene() != null) {
      dialog.initOwner(tableClienti.getScene().getWindow());
    }
    dialog.setTitle(existingClient == null ? "Client nou" : "Editare client");
    dialog.setResizable(false);

    VBox root = new VBox(16);
    root.getStyleClass().add("dialog-root");
    root.setPadding(new Insets(28));
    root.setPrefWidth(430);

    Label title = new Label(existingClient == null ? "Client nou" : "Editare client");
    title.getStyleClass().add("dialog-title");

    GridPane grid = new GridPane();
    grid.setHgap(14);
    grid.setVgap(10);
    ColumnConstraints labels = new ColumnConstraints(110);
    ColumnConstraints fields = new ColumnConstraints();
    fields.setHgrow(Priority.ALWAYS);
    grid.getColumnConstraints().addAll(labels, fields);

    TextField fNume = tf(existingClient != null ? existingClient.getNume() : "");
    TextField fPrenume = tf(existingClient != null ? existingClient.getPrenume() : "");
    TextField fEmail = tf(existingClient != null ? existingClient.getEmail() : "");
    TextField fTelefon = tf(existingClient != null ? existingClient.getTelefon() : "");

    grid.addRow(0, lbl("Nume *"), fNume);
    grid.addRow(1, lbl("Prenume *"), fPrenume);
    grid.addRow(2, lbl("Email *"), fEmail);
    grid.addRow(3, lbl("Telefon *"), fTelefon);

    TextField fVizite = null;
    if (existingClient != null) {
      fVizite = tf(String.valueOf(existingClient.getNrVizite()));
      grid.addRow(4, lbl("Nr. vizite"), fVizite);
    }

    Label validationLabel = new Label("");
    validationLabel.getStyleClass().add("error-message");

    Button btnSave = new Button(existingClient == null ? "Salveaza" : "Actualizeaza");
    btnSave.getStyleClass().add("btn-primary");
    btnSave.setPrefWidth(170);

    Button btnCancel = new Button("Anuleaza");
    btnCancel.getStyleClass().add("btn-secondary");
    btnCancel.setOnAction(e -> dialog.close());

    TextField visitsField = fVizite;
    btnSave.setOnAction(
        e ->
            saveClient(
                dialog,
                validationLabel,
                existingClient,
                fNume,
                fPrenume,
                fEmail,
                fTelefon,
                visitsField));

    HBox actions = new HBox(10, btnSave, btnCancel);
    root.getChildren().addAll(title, new Separator(), grid, validationLabel, actions);

    Scene scene = new Scene(root);
    scene
        .getStylesheets()
        .add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
    ThemeService.applySavedTheme(scene);
    dialog.setScene(scene);
    dialog.showAndWait();
  }

  private void saveClient(Stage dialog, Label validationLabel, Client existingClient, TextField fNume, TextField fPrenume, TextField fEmail, TextField fTelefon, TextField fVizite) {
    String nume = fNume.getText().trim();
    String prenume = fPrenume.getText().trim();
    String email = fEmail.getText().trim();
    String telefon = fTelefon.getText().trim();

    if (nume.isEmpty() || prenume.isEmpty() || email.isEmpty()) {
      showValidation(dialog, validationLabel, "Nume, prenume si email sunt obligatorii.");
      return;
    }

    if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
      showValidation(dialog, validationLabel, "Email invalid.");
      return;
    }

    int vizite = 0;
    if (fVizite != null) {
      try {
        vizite = Integer.parseInt(fVizite.getText().trim());
        if (vizite < 0) {
          showValidation(dialog, validationLabel, "Nr. vizite nu poate fi negativ.");
          return;
        }
      } catch (NumberFormatException ex) {
        showValidation(dialog, validationLabel, "Nr. vizite trebuie sa fie numar.");
        return;
      }
    }

    Connection connection = ConnectionPool.get();
    if (connection == null) {
      showValidation(dialog, validationLabel, "Nu s-a putut obtine conexiunea la baza de date.");
      return;
    }

    try {
      if (existingClient == null) {
        try (PreparedStatement ps =
            connection.prepareStatement(
                "INSERT INTO clienti(nume, prenume, email, telefon, nr_vizite) VALUES (?, ?, ?, ?, 0)")) {
          ps.setString(1, nume);
          ps.setString(2, prenume);
          ps.setString(3, email);
          ps.setString(4, telefon);
          ps.executeUpdate();
        }
        dialog.close();
        loadClients();
        showInfo("Client adaugat cu succes.");
      } else {
        try (PreparedStatement ps =
            connection.prepareStatement(
                "UPDATE clienti SET nume = ?, prenume = ?, email = ?, telefon = ?, nr_vizite = ? WHERE id_client = ?")) {
          ps.setString(1, nume);
          ps.setString(2, prenume);
          ps.setString(3, email);
          ps.setString(4, telefon);
          ps.setInt(5, vizite);
          ps.setInt(6, existingClient.getIdClient());
          ps.executeUpdate();
        }
        dialog.close();
        loadClients();
        showInfo("Client actualizat cu succes.");
      }
    } catch (Exception ex) {
      showValidation(dialog, validationLabel, clientErrorMessage(ex));
    } finally {
      ConnectionPool.release(connection);
    }
  }

  private void confirmDelete(Client client) {
    Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
    alert.setTitle("Confirmare stergere");
    alert.setHeaderText("Stergi clientul " + client.getNume() + " " + client.getPrenume() + "?");
    alert.setContentText("Operatiunea nu poate fi anulata din aplicatie.");
    attachOwner(alert);

    alert
        .showAndWait()
        .ifPresent(
            result -> {
              if (result == ButtonType.OK) {
                deleteClient(client);
              }
            });
  }

  private void deleteClient(Client client) {
    Connection connection = ConnectionPool.get();
    if (connection == null) {
      showError("Nu s-a putut obtine conexiunea la baza de date.");
      return;
    }

    try (PreparedStatement ps =
        connection.prepareStatement("DELETE FROM clienti WHERE id_client = ?")) {
      ps.setInt(1, client.getIdClient());
      ps.executeUpdate();
      loadClients();
      showInfo("Client sters cu succes.");
    } catch (Exception e) {
      showError("Eroare la stergerea clientului: " + e.getMessage());
    } finally {
      ConnectionPool.release(connection);
    }
  }

  private TextField tf(String value) {
    TextField field = new TextField(value);
    field.setMaxWidth(Double.MAX_VALUE);
    return field;
  }

  private Label lbl(String text) {
    Label label = new Label(text);
    label.getStyleClass().add("form-label");
    return label;
  }

  private boolean contains(String value, String query) {
    return value != null && value.toLowerCase().contains(query);
  }

  private String csv(String value) {
    if (value == null) {
      return "";
    }
    return "\"" + value.replace("\"", "\"\"") + "\"";
  }

  private String clientErrorMessage(Exception exception) {
    if (exception instanceof SQLException sqlException
        && "23505".equals(sqlException.getSQLState())) {
      return "Exista deja un client cu acest email.";
    }
    return "Eroare BD: " + exception.getMessage();
  }

  private void showValidation(Window owner, Label validationLabel, String message) {
    validationLabel.setText(message);
    showAlert(Alert.AlertType.ERROR, "Eroare de validare", message, owner);
  }

  private void showInfo(String message) {
    showAlert(Alert.AlertType.INFORMATION, "Confirmare", message, getOwner());
  }

  private void showError(String message) {
    showAlert(Alert.AlertType.ERROR, "Eroare", message, getOwner());
  }

  private void showAlert(Alert.AlertType type, String title, String message, Window owner) {
    Alert alert = new Alert(type);
    alert.setTitle(title);
    alert.setHeaderText(null);
    alert.setContentText(message);
    if (owner != null) {
      alert.initOwner(owner);
    }
    alert.showAndWait();
  }

  private void attachOwner(Alert alert) {
    Window owner = getOwner();
    if (owner != null) {
      alert.initOwner(owner);
    }
  }

  private Window getOwner() {
    return tableClienti != null && tableClienti.getScene() != null
        ? tableClienti.getScene().getWindow()
        : null;
  }
}
