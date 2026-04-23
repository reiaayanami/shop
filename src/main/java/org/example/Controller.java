package org.example;

import javafx.collections.*;
import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.scene.control.cell.PropertyValueFactory;
import java.sql.*;
import java.time.LocalDate;

public class Controller {

    @FXML private TableView<Product> productTable;
    @FXML private TableView<Buyer> buyerTable;
    @FXML private TableView<Deal> dealTable;

    @FXML private TextField pName, pWholesale, pRetail;
    @FXML private TextField bPhone, bPerson;
    @FXML private TextField quantity;

    @FXML private ComboBox<String> productBox, buyerBox;
    @FXML private CheckBox wholesale;

    private ObservableList<Product> products = FXCollections.observableArrayList();
    private ObservableList<Buyer> buyers = FXCollections.observableArrayList();
    private ObservableList<Deal> deals = FXCollections.observableArrayList();

    @FXML
    public void initialize() {
        setupColumns();
        loadProducts();
        loadBuyers();
        loadDeals();

        productTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                pName.setText(newVal.getName());
                pWholesale.setText(String.valueOf(newVal.getWholesalePrice()));
                pRetail.setText(String.valueOf(newVal.getRetailPrice()));
            }
        });

        buyerTable.getSelectionModel().selectedItemProperty().addListener((obs, oldVal, newVal) -> {
            if (newVal != null) {
                bPhone.setText(newVal.getPhone());
                bPerson.setText(newVal.getContactPerson());
            }
        });
    }

    private void setupColumns() {
        TableColumn<Product, String> c1 = new TableColumn<>("Назва");
        c1.setCellValueFactory(new PropertyValueFactory<>("name"));
        TableColumn<Product, Double> c2 = new TableColumn<>("Гурт");
        c2.setCellValueFactory(new PropertyValueFactory<>("wholesalePrice"));
        TableColumn<Product, Double> c3 = new TableColumn<>("Роздріб");
        c3.setCellValueFactory(new PropertyValueFactory<>("retailPrice"));
        productTable.getColumns().setAll(c1, c2, c3);

        TableColumn<Buyer, String> b1 = new TableColumn<>("Телефон");
        b1.setCellValueFactory(new PropertyValueFactory<>("phone"));
        TableColumn<Buyer, String> b2 = new TableColumn<>("Контакт");
        b2.setCellValueFactory(new PropertyValueFactory<>("contactPerson"));
        buyerTable.getColumns().setAll(b1, b2);

        TableColumn<Deal, String> d1 = new TableColumn<>("Товар");
        d1.setCellValueFactory(new PropertyValueFactory<>("product"));
        TableColumn<Deal, Integer> d2 = new TableColumn<>("Кількість");
        d2.setCellValueFactory(new PropertyValueFactory<>("quantity"));
        TableColumn<Deal, String> d3 = new TableColumn<>("Покупець");
        d3.setCellValueFactory(new PropertyValueFactory<>("buyer"));

        // ЗАМІНА TRUE/FALSE НА ТЕКСТ "Гурт" / "Роздріб"
        TableColumn<Deal, String> d4 = new TableColumn<>("Тип");
        d4.setCellValueFactory(cellData -> {
            boolean isWholesale = cellData.getValue().isWholesale();
            return new javafx.beans.property.SimpleStringProperty(isWholesale ? "Гурт" : "Роздріб");
        });

        dealTable.getColumns().setAll(d1, d2, d3, d4);
    }

    @FXML void addProduct() { executeUpdate("INSERT INTO products(name,wholesale_price,retail_price) VALUES(?,?,?)", pName.getText(), pWholesale.getText(), pRetail.getText()); loadProducts(); }

    @FXML void editProduct() {
        Product s = productTable.getSelectionModel().getSelectedItem();
        if(s != null) { executeUpdate("UPDATE products SET name=?, wholesale_price=?, retail_price=? WHERE id=?", pName.getText(), pWholesale.getText(), pRetail.getText(), s.getId()); loadProducts(); }
    }

    @FXML void deleteProduct() {
        Product s = productTable.getSelectionModel().getSelectedItem();
        if(s != null) { executeUpdate("DELETE FROM products WHERE id=?", s.getId()); loadProducts(); }
    }

    @FXML void addBuyer() { executeUpdate("INSERT INTO buyers(phone,contact_person) VALUES(?,?)", bPhone.getText(),
            bPerson.getText()); loadBuyers(); }

    @FXML void editBuyer() {
        Buyer s = buyerTable.getSelectionModel().getSelectedItem();
        if(s != null) { executeUpdate("UPDATE buyers SET phone=?, contact_person=? WHERE id=?", bPhone.getText(),
                bPerson.getText(), s.getId()); loadBuyers(); }
    }

    @FXML void deleteBuyer() {
        Buyer s = buyerTable.getSelectionModel().getSelectedItem();
        if(s != null) { executeUpdate("DELETE FROM buyers WHERE id=?", s.getId()); loadBuyers(); }
    }

    @FXML void addDeal() {
        if(productBox.getValue() == null || buyerBox.getValue() == null) return;
        try (Connection c = DatabaseConnector.connect()) {
            PreparedStatement ps = c.prepareStatement("INSERT INTO deals(date,product_id,quantity,buyer_id,is_wholesale) VALUES(?,?,?,?,?)");
            ps.setDate(1, Date.valueOf(LocalDate.now()));
            ps.setInt(2, getIdByName("products", "name", productBox.getValue()));
            ps.setInt(3, Integer.parseInt(quantity.getText()));
            ps.setInt(4, getIdByName("buyers", "contact_person", buyerBox.getValue()));
            ps.setBoolean(5, wholesale.isSelected());
            ps.executeUpdate(); loadDeals();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadProducts() {
        products.clear(); ObservableList<String> names = FXCollections.observableArrayList();
        try (Connection c = DatabaseConnector.connect(); ResultSet rs = c.createStatement().executeQuery("SELECT * FROM products")) {
            while (rs.next()) {
                Product p = new Product(rs.getInt(1), rs.getString(2), rs.getDouble(3),
                        rs.getDouble(4));
                products.add(p); names.add(p.getName());
            }
            productTable.setItems(products); productBox.setItems(names);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadBuyers() {
        buyers.clear(); ObservableList<String> names = FXCollections.observableArrayList();
        try (Connection c = DatabaseConnector.connect(); ResultSet rs = c.createStatement().executeQuery("SELECT * FROM buyers")) {
            while (rs.next()) {
                Buyer b = new Buyer(rs.getInt(1), rs.getString(2), rs.getString(3));
                buyers.add(b); names.add(b.getContactPerson());
            }
            buyerTable.setItems(buyers); buyerBox.setItems(names);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void loadDeals() {
        deals.clear();
        try (Connection c = DatabaseConnector.connect(); ResultSet rs = c.createStatement().executeQuery("SELECT d.id, d.date, p.name," +
                " d.quantity, b.contact_person, d.is_wholesale FROM deals d JOIN products p ON d.product_id=p.id JOIN buyers b ON d.buyer_id=b.id")) {
            while (rs.next()) deals.add(new Deal(rs.getInt(1), rs.getDate(2).toLocalDate(), rs.getString(3),
                    rs.getInt(4), rs.getString(5), rs.getBoolean(6)));
            dealTable.setItems(deals);
        } catch (Exception e) { e.printStackTrace(); }
    }

    private void executeUpdate(String sql, Object... p) {
        try (Connection c = DatabaseConnector.connect(); PreparedStatement ps = c.prepareStatement(sql)) {
            for (int i = 0; i < p.length; i++) ps.setObject(i + 1, p[i]);
            ps.executeUpdate();
        } catch (Exception e) { e.printStackTrace(); }
    }

    private int getIdByName(String table, String col, String val) throws Exception {
        try (Connection c = DatabaseConnector.connect()) {
            PreparedStatement ps = c.prepareStatement("SELECT id FROM " + table + " WHERE " + col + "=?");
            ps.setString(1, val); ResultSet rs = ps.executeQuery();
            return rs.next() ? rs.getInt(1) : 0;
        }
    }
}