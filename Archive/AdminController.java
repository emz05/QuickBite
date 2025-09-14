package app;

import javafx.fxml.FXML;
import javafx.beans.property.SimpleIntegerProperty;
import javafx.beans.property.SimpleStringProperty;
import javafx.collections.FXCollections;
import javafx.collections.ObservableList;
import javafx.scene.control.*;
import javafx.scene.chart.*;
import java.util.Map;


public class AdminController {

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

    private final Map<String, String> pieColors = Map.of("Water", "#e8fafe","Coke", "#ee6969", "Sprite", "#e0f0e3","Root Beer", "#d09292");
    
    private FoodTruckModel model;

    public void setModel(FoodTruckModel model) {
        this.model = model;
        initializeTables();
        updateDisplay();
    }


    @FXML
    private void initialize() {
        // insert data that updates
        // force columns to resize dynamically to fit table
        slotTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);
        salesTable.setColumnResizePolicy(TableView.CONSTRAINED_RESIZE_POLICY);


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
        totalRevenueLabel.setText("Total Revenue: $" + model.monetaryFormat(model.getTotalRevenue()));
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
        Map<String, Integer> salesData = model.getSalesData();

        for(Map.Entry<String, Integer> pair : salesData.entrySet()){
            String item = pair.getKey();
            Integer quantitySold = pair.getValue();
            if(!item.equals("Grilled Cheese")){
                pieData.add(new PieChart.Data(item, quantitySold));
            }
        }
        salesChart.setData(pieData);
        applyPieChartColors();
    }

    private void applyPieChartColors() {
        for (PieChart.Data data : salesChart.getData()) {
            String color = pieColors.getOrDefault(data.getName(), "white"); 
            data.getNode().setStyle("-fx-pie-color: " + color + ";");
        }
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
                    showAlert(Alert.AlertType.INFORMATION,"Success", "Restocked " + amount + " item(s) to " + selectedSlot.getItemName());
                }
                else {
                    showAlert(Alert.AlertType.ERROR, "Error", "Slot is already full or invalid amount");
                }
            } 
            catch (NumberFormatException e) {
                showAlert(Alert.AlertType.ERROR, "Error", "Please enter a valid number");
            }
        } 
        else {
            showAlert(Alert.AlertType.ERROR, "Error", "Please select a slot to restock");
        }
    }

    @FXML
    private void handleRestockAll() {
        model.restockAll();
        slotTable.refresh();
        showAlert(Alert.AlertType.INFORMATION, "Success", "All slots restocked to item's capacity");
    }

    @FXML
    private void handleReassignSlots() {
        model.reassignDrinkSlots();
        slotTable.setItems(FXCollections.observableArrayList(model.getAllSlots()));
        updateSalesChart();
        showAlert(Alert.AlertType.INFORMATION, "Success", "Drink slots have been reassigned based on popularity");
    }

    private void showAlert(Alert.AlertType type, String title, String message) {
        Alert alert = new Alert(type);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}
