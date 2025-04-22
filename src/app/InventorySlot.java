package app;

public class InventorySlot {
    private String itemName;
    private int currentQuantity;
    private final int maxCapacity;
    
    public InventorySlot(String itemName, int maxCapacity) {
        this.itemName = itemName;
        this.maxCapacity = maxCapacity;
        this.currentQuantity = maxCapacity;
    }
    
    public boolean dispense() {
        if (currentQuantity > 0) {
            currentQuantity--;
            return true;
        }
        return false;
    }
    /*public void setCurrentQuantity(int quantity) {
        this.currentQuantity = quantity;
    }*/
    
        
    
    public void restock(int amount) {
        currentQuantity = Math.min(currentQuantity + amount, maxCapacity);
    }
    
    public void restockToMax() {
        currentQuantity = maxCapacity;
    }
    
    // Getters and setters
    public String getItemName() { return itemName; }
    public void setItemName(String itemName) { this.itemName = itemName; }
    public int getCurrentQuantity() { return currentQuantity; }
    public int getMaxCapacity() { return maxCapacity; }
}