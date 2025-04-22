package app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.scene.chart.PieChart;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.event.ActionEvent;
import java.io.IOException;
import java.text.DecimalFormat;

import javafx.fxml.FXML;
import javafx.scene.control.*;
import javafx.collections.*;
import javafx.scene.chart.*;
import java.util.stream.Collectors;
import java.util.Map;


public class AdminController {
    // set monetary format
    private final DecimalFormat df = new DecimalFormat("0.00");

    @FXML private TableView<InventorySlot> slotTable;
    @FXML private TableColumn<InventorySlot, String> itemNameColumn;
    @FXML private TableColumn<InventorySlot, Number> quantityColumn;
    @FXML private TableColumn<InventorySlot, Number> capacityColumn;
    
    @FXML private TableView<SalesData> salesTable;
    @FXML private TableColumn<SalesData, String> salesItemColumn;
    @FXML private TableColumn<SalesData, Number> salesQuantityColumn;
    @FXML private TableColumn<SalesData, Number> salesRevenueColumn;
    
    @FXML private PieChart salesChart;
    @FXML private Label totalRevenueLabel;
    @FXML private Button reassignSlotsButton;
    @FXML private Button restockAllButton;
    @FXML private TextField restockAmountField;
    
    private FoodTruckModel model;

    public void setModel(FoodTruckModel model) {
        this.model = model;
        initializeTables();
        updateDisplay();
    }

    @FXML
    private void initialize() {
        // insert data that updates

        // slot table columns (item, curr quantity, capacity)
        // populate each row with data from Inventory slot obj, set fx id for each column
        itemNameColumn.setCellValueFactory(cellData -> new SimpleStringProperty(cellData.getValue().getItemName()));
        quantityColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getCurrentQuantity()));
        capacityColumn.setCellValueFactory(cellData -> new SimpleIntegerProperty(cellData.getValue().getMaxCapacity()));
        
        // sales table columns (item, sold num, money made)
        salesItemColumn.setCellValueFactory(cellData -> cellData.getValue().itemNameProperty());
        salesQuantityColumn.setCellValueFactory(cellData -> cellData.getValue().quantitySoldProperty());
        salesRevenueColumn.setCellValueFactory(cellData -> cellData.getValue().revenueProperty());
    }

    private void initializeTables() {
        // give tableview list of InventorySlot obj to display/use
        // observable list allows changes to be automatically reflected in UI
        slotTable.setItems(FXCollections.observableArrayList(model.getAllSlots()));
        updateSalesData();
    }

    private void updateDisplay() {
        updateSalesData();
        updateSalesChart();
        totalRevenueLabel.setText("Total Revenue: $" + df.format(model.getTotalRevenue()));
    }

    private void updateSalesData() {
        ObservableList<SalesData> salesList = FXCollections.observableArrayList();

        Map<String, Integer> salesData = model.getSalesData();

        for(Map.Entry<String, Integer> pair: salesData.entrySet()){
            String item = pair.getKey();
            int quantity = pair.getValue();
            double revenue = quantity * model.getPrice(item);
            salesList.add(new SalesData(item, quantity, revenue));
        }
        // set observable list (salesdata obj) to sales table
        salesTable.setItems(salesList);
    }

    private void updateSalesChart() {
        ObservableList<PieChart.Data> pieData = FXCollections.observableArrayList();
        model.getSalesData().forEach((item, quantity) -> {
            if (!item.equals("Grilled Cheese")) { // Exclude grilled cheese from drink chart
                pieData.add(new PieChart.Data(item, quantity));
            }
        });
        salesChart.setData(pieData);
    }

    @FXML
    private void handleRestockSelected() {
        // get InventorySlot obj(s) user selected in table
        InventorySlot selectedSlot = slotTable.getSelectionModel().getSelectedItem();
        if (selectedSlot != null) {
            try {
                // convert str from text field into int
                int amount = Integer.parseInt(restockAmountField.getText());
                // cannot restock more than capacity of slot item 
                int maxVal = selectedSlot.getMaxCapacity() - selectedSlot.getCurrentQuantity();
                amount = Math.min(amount, maxVal);
                
                // when item is not full, amount to restock isn't greater than capacity
                if (amount > 0) {
                    selectedSlot.restock(amount);
                    slotTable.refresh();
                    showAlert("Success", "Restocked " + amount + " item(s) to " + selectedSlot.getItemName());
                }
                else {
                    showAlert("Error", "Slot is already full or invalid amount");
                }
            } 
            catch (NumberFormatException e) {
                showAlert("Error", "Please enter a valid number");
            }
        } 
        else {
            showAlert("Error", "Please select a slot to restock");
        }
    }

    @FXML
    private void handleRestockAll() {
        model.restockAll();
        slotTable.refresh();
        showAlert("Success", "All slots restocked to item's capacity");
    }

    @FXML
    private void handleReassignSlots() {
        model.reassignDrinkSlots();
        slotTable.setItems(FXCollections.observableArrayList(model.getAllSlots()));
        updateSalesChart();
        showAlert("Success", "Drink slots have been reassigned based on popularity");
    }

    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
    // return to main page
    /*@FXML
    private void backToMain(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("MainView.fxml"));
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }*/
}
