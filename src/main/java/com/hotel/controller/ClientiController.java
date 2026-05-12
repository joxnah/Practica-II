package com.hotel.controller;

import com.hotel.db.DatabaseManager;
import com.hotel.model.Client;
import com.hotel.service.ExportService;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.fxml.FXML;
import javafx.geometry.Insets;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import javafx.scene.layout.*;
import javafx.stage.Modality;
import javafx.stage.Stage;

import java.sql.*;

public class ClientiController {

    @FXML private TableView<Client> tableClienti;
    @FXML private TableColumn<Client, Integer> colId, colVizite;
    @FXML private TableColumn<Client, String>  colNume, colPrenume, colEmail, colTelefon;
    @FXML private TableColumn<Client, Void>    colActiuni;
    @FXML private TextField searchField;
    @FXML private Label lblTotal;

    private final ObservableList<Client> clienti = FXCollections.observableArrayList();
    private final ObservableList<Client> allClienti = FXCollections.observableArrayList();
    private final ExportService exportService = new ExportService();

    @FXML
    public void initialize() {
        colId.setCellValueFactory(new PropertyValueFactory<>("idClient"));
        colNume.setCellValueFactory(new PropertyValueFactory<>("nume"));
        colPrenume.setCellValueFactory(new PropertyValueFactory<>("prenume"));
        colEmail.setCellValueFactory(new PropertyValueFactory<>("email"));
        colTelefon.setCellValueFactory(new PropertyValueFactory<>("telefon"));
        colVizite.setCellValueFactory(new PropertyValueFactory<>("nrVizite"));

        colVizite.setCellFactory(col -> new TableCell<>() {
            @Override protected void updateItem(Integer v, boolean empty) {
                super.updateItem(v, empty);
                if (empty || v == null) { setText(null); return; }
                Label badge = new Label(String.valueOf(v));
                badge.setStyle("-fx-background-color:" + (v > 3 ? "#dbeafe" : "#f1f5f9") +
                    ";-fx-text-fill:" + (v > 3 ? "#1d4ed8" : "#475569") +
                    ";-fx-background-radius:20;-fx-padding:2 10;-fx-font-size:12px;-fx-font-weight:bold;");
                setGraphic(badge); setText(null);
            }
        });

        addActiuniColumn();
        tableClienti.setItems(clienti);
        searchField.textProperty().addListener((obs, old, val) -> filterTable(val));
        loadClients();
    }

    private void addActiuniColumn() {
        colActiuni.setCellFactory(col -> new TableCell<>() {
            final Button btnEdit = new Button("✏ Edit");
            final Button btnDel  = new Button("🗑");
            final HBox   box     = new HBox(6, btnEdit, btnDel);
            {
                btnEdit.getStyleClass().addAll("btn-warning", "btn-sm");
                btnDel.getStyleClass().addAll("btn-danger", "btn-sm");
                btnEdit.setOnAction(e -> showDialog(getTableView().getItems().get(getIndex())));
                btnDel.setOnAction(e  -> confirmDelete(getTableView().getItems().get(getIndex())));
                box.setStyle("-fx-alignment:CENTER_LEFT;");
            }
            @Override protected void updateItem(Void v, boolean empty) {
                super.updateItem(v, empty);
                setGraphic(empty ? null : box);
            }
        });
    }

    public void loadClients() {
        clienti.clear();
        allClienti.clear();
        try (Connection conn = DatabaseManager.connect()) {
            if (conn == null) { showError("Nu s-a putut conecta la baza de date!"); return; }
            ResultSet rs = conn.prepareStatement(
                "SELECT * FROM clienti ORDER BY id_client").executeQuery();
            while (rs.next()) {
                Client c = new Client(
                    rs.getInt("id_client"),
                    rs.getString("nume"),
                    rs.getString("prenume"),
                    rs.getString("email"),
                    rs.getString("telefon"),
                    rs.getDate("data_nasterii"),
                    rs.getInt("nr_vizite")
                );
                allClienti.add(c);
                clienti.add(c);
            }
            lblTotal.setText("Total: " + clienti.size() + " clienți");
        } catch (Exception e) {
            showError("Eroare la încărcarea clienților:\n" + e.getMessage());
        }
    }

    private void filterTable(String text) {
        clienti.clear();
        if (text == null || text.isBlank()) {
            clienti.addAll(allClienti);
        } else {
            String q = text.toLowerCase();
            for (Client c : allClienti) {
                if (c.getNume().toLowerCase().contains(q) ||
                    c.getPrenume().toLowerCase().contains(q) ||
                    c.getEmail().toLowerCase().contains(q) ||
                    c.getTelefon().contains(q)) {
                    clienti.add(c);
                }
            }
        }
        lblTotal.setText("Afișați: " + clienti.size() + " / " + allClienti.size());
    }

    @FXML public void addClient()  { showDialog(null); }

    private void showDialog(Client existing) {
        Stage dialog = new Stage();
        dialog.initModality(Modality.APPLICATION_MODAL);
        dialog.setTitle(existing == null ? "Client nou" : "Editează client");

        VBox root = new VBox(14);
        root.setPadding(new Insets(28));
        root.setPrefWidth(420);
        root.setStyle("-fx-background-color:#f8fafc;");

        Label title = new Label(existing == null ? "➕  Client nou" : "✏  Editează client");
        title.setStyle("-fx-font-size:18px;-fx-font-weight:bold;-fx-text-fill:#0f172a;");

        GridPane grid = new GridPane();
        grid.setHgap(12); grid.setVgap(10);
        ColumnConstraints c1 = new ColumnConstraints(110);
        ColumnConstraints c2 = new ColumnConstraints(); c2.setHgrow(Priority.ALWAYS);
        grid.getColumnConstraints().addAll(c1, c2);

        TextField fNume    = styledField(existing != null ? existing.getNume() : "");
        TextField fPrenume = styledField(existing != null ? existing.getPrenume() : "");
        TextField fEmail   = styledField(existing != null ? existing.getEmail() : "");
        TextField fTelefon = styledField(existing != null ? existing.getTelefon() : "");

        // nr_vizite only in edit mode
        TextField fVizite = null;
        if (existing != null) {
            fVizite = styledField(String.valueOf(existing.getNrVizite()));
        }

        grid.addRow(0, lbl("Nume *"),    fNume);
        grid.addRow(1, lbl("Prenume *"), fPrenume);
        grid.addRow(2, lbl("Email *"),   fEmail);
        grid.addRow(3, lbl("Telefon *"), fTelefon);
        if (existing != null) {
            grid.addRow(4, lbl("Nr. vizite"), fVizite);
        }

        Label errLbl = new Label("");
        errLbl.setStyle("-fx-text-fill:#dc2626;-fx-font-size:12px;");

        Button btnSave   = new Button(existing == null ? "💾  Salvează" : "✔  Actualizează");
        btnSave.getStyleClass().add("btn-primary");
        btnSave.setPrefWidth(180);
        Button btnCancel = new Button("Anulează");
        btnCancel.getStyleClass().add("btn-secondary");
        btnCancel.setOnAction(e -> dialog.close());

        final TextField fViziteFinal = fVizite;
        btnSave.setOnAction(e -> {
            String nume    = fNume.getText().trim();
            String prenume = fPrenume.getText().trim();
            String email   = fEmail.getText().trim();
            String tel     = fTelefon.getText().trim();

            if (nume.isEmpty() || prenume.isEmpty() || email.isEmpty() || tel.isEmpty()) {
                errLbl.setText("Toate câmpurile marcate cu * sunt obligatorii!"); return;
            }
            if (!email.matches("^[\\w.+\\-]+@[\\w\\-]+\\.[a-zA-Z]{2,}$")) {
                errLbl.setText("Format email invalid!"); return;
            }

            int vizite = 0;
            if (fViziteFinal != null) {
                try { vizite = Integer.parseInt(fViziteFinal.getText().trim()); }
                catch (NumberFormatException ex) { errLbl.setText("Nr. vizite trebuie să fie un număr!"); return; }
            }

            try (Connection conn = DatabaseManager.connect()) {
                if (existing == null) {
                    PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO clienti(nume,prenume,email,telefon,nr_vizite) VALUES(?,?,?,?,0)");
                    ps.setString(1, nume); ps.setString(2, prenume);
                    ps.setString(3, email); ps.setString(4, tel);
                    ps.executeUpdate();
                } else {
                    PreparedStatement ps = conn.prepareStatement(
                        "UPDATE clienti SET nume=?,prenume=?,email=?,telefon=?,nr_vizite=? WHERE id_client=?");
                    ps.setString(1, nume); ps.setString(2, prenume);
                    ps.setString(3, email); ps.setString(4, tel);
                    ps.setInt(5, vizite);   ps.setInt(6, existing.getIdClient());
                    ps.executeUpdate();
                }
                dialog.close();
                loadClients();
            } catch (Exception ex) {
                errLbl.setText("Eroare BD: " + ex.getMessage());
            }
        });

        HBox btns = new HBox(10, btnSave, btnCancel);
        root.getChildren().addAll(title, new Separator(), grid, errLbl, btns);

        Scene sc = new Scene(root);
        sc.getStylesheets().add(getClass().getResource("/com/hotel/style/style.css").toExternalForm());
        dialog.setScene(sc);
        dialog.setResizable(false);
        dialog.showAndWait();
    }

    private void confirmDelete(Client c) {
        Alert alert = new Alert(Alert.AlertType.CONFIRMATION);
        alert.setTitle("Confirmare ștergere");
        alert.setHeaderText("Ștergi clientul: " + c.getNume() + " " + c.getPrenume() + "?");
        alert.setContentText("Atenție: toate rezervările asociate vor fi șterse!");
        alert.showAndWait().ifPresent(r -> {
            if (r == ButtonType.OK) {
                try (Connection conn = DatabaseManager.connect()) {
                    conn.prepareStatement(
                        "DELETE FROM clienti WHERE id_client=" + c.getIdClient())
                        .executeUpdate();
                    loadClients();
                } catch (Exception e) {
                    showError("Eroare la ștergere: " + e.getMessage());
                }
            }
        });
    }

    @FXML
    public void exportCSV() {
        StringBuilder sb = new StringBuilder("ID,Nume,Prenume,Email,Telefon,Vizite\n");
        for (Client c : allClienti) {
            sb.append(c.getIdClient()).append(",")
              .append(c.getNume()).append(",").append(c.getPrenume()).append(",")
              .append(c.getEmail()).append(",").append(c.getTelefon()).append(",")
              .append(c.getNrVizite()).append("\n");
        }
        exportService.exportCSV(sb.toString());
        new Alert(Alert.AlertType.INFORMATION, "✅ Export CSV realizat cu succes!").showAndWait();
    }

    private TextField styledField(String val) {
        TextField tf = new TextField(val);
        tf.setMaxWidth(Double.MAX_VALUE);
        return tf;
    }
    private Label lbl(String text) {
        Label l = new Label(text);
        l.setStyle("-fx-font-size:12px;-fx-font-weight:bold;-fx-text-fill:#475569;");
        return l;
    }
    private void showError(String msg) {
        new Alert(Alert.AlertType.ERROR, msg).showAndWait();
    }

    @FXML public void prevPage() {}
    @FXML public void nextPage() {}
}
