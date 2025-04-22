package app;

import javafx.beans.property.*;

public class SalesData {
    // use properties to bind data to UI
    private final StringProperty itemName;
    private final IntegerProperty quantitySold;
    private final DoubleProperty revenue;
    
    public SalesData(String itemName, int quantitySold, double revenue) {
        // initialize properties by new SSP(property) to allow dynamic data changes in UI
        this.itemName = new SimpleStringProperty(itemName);
        this.quantitySold = new SimpleIntegerProperty(quantitySold);
        this.revenue = new SimpleDoubleProperty(revenue);
    }
    
    public StringProperty itemNameProperty(){ 
        // return property to bind to UI
        return itemName;
    }
    public IntegerProperty quantitySoldProperty(){
        return quantitySold; 
    }
    public DoubleProperty revenueProperty(){
        return revenue;
    }
    
    
    public String getItemName(){
        // .get() returns value stored within property
        return itemName.get();
    }
    public int getQuantitySold(){
        return quantitySold.get();
    }
    public double getRevenue(){
        return revenue.get();
    }
}