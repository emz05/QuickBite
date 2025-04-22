package app;

import javafx.beans.property.*;

public class SalesData {
    private final StringProperty itemName;
    private final IntegerProperty quantitySold;
    private final DoubleProperty revenue;
    
    public SalesData(String itemName, int quantitySold, double revenue) {
        this.itemName = new SimpleStringProperty(itemName);
        this.quantitySold = new SimpleIntegerProperty(quantitySold);
        this.revenue = new SimpleDoubleProperty(revenue);
    }
    
    public StringProperty itemNameProperty() { return itemName; }
    public IntegerProperty quantitySoldProperty() { return quantitySold; }
    public DoubleProperty revenueProperty() { return revenue; }
    
    // Getters
    public String getItemName() { return itemName.get(); }
    public int getQuantitySold() { return quantitySold.get(); }
    public double getRevenue() { return revenue.get(); }
}