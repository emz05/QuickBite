package app;

import javafx.collections.FXCollections;
import javafx.collections.ObservableMap;

import java.text.DecimalFormat;
import java.util.*;

public class FoodTruckModel {
    private final List<InventorySlot> grilledCheeseSlots;
    private final List<InventorySlot> drinkSlots;
    private final Map<String, Double> prices;
    private final ObservableMap<String, Integer> salesData;
    // store num of slots for each drink
    private final Map<String, Integer> slotAssignments;
    
    
    public FoodTruckModel() {
        grilledCheeseSlots = new ArrayList<>();
        drinkSlots = new ArrayList<>();
        prices = new HashMap<>();
        salesData = FXCollections.observableHashMap();
        slotAssignments = new HashMap<>();
        
        initializePrices();
        initializeSlots();
        initializeSalesData();
    }

    public String monetaryFormat(double amount) {
        DecimalFormat formatVal = new DecimalFormat("0.00");
        return formatVal.format(amount);
    }

    private void initializePrices() {
        prices.put("Grilled Cheese", 5.99);
        prices.put("Coke", 1.99);
        prices.put("Water", 1.49);
        prices.put("Root Beer", 2.29);
        prices.put("Sprite", 1.99);
    }
    
    // set initial sales amount in admin panel to 0
    private void initializeSalesData() {
        for(String item : prices.keySet()){
            salesData.put(item, 0);
        }
    }
    
    private void initializeSlots() {
        // 2 grilled cheese slots
        grilledCheeseSlots.add(new InventorySlot("Grilled Cheese", 32));
        grilledCheeseSlots.add(new InventorySlot("Grilled Cheese", 32));
        
        // 6 drink slots
        drinkSlots.add(new InventorySlot("Coke", 16));
        drinkSlots.add(new InventorySlot("Coke", 16));
        drinkSlots.add(new InventorySlot("Water", 16));
        drinkSlots.add(new InventorySlot("Root Beer", 16));
        drinkSlots.add(new InventorySlot("Sprite", 16));
        drinkSlots.add(new InventorySlot("Sprite", 16));
        
        // set initial num of slots for drinks created above
        slotAssignments.put("Coke", 2);
        slotAssignments.put("Water", 1);
        slotAssignments.put("Root Beer", 1);
        slotAssignments.put("Sprite", 2);
    }
    
    // sell item (if more than 1 slot, sell from slot with most quantity)
    public boolean purchaseItem(String itemName) {
        // select slot with most quantity
        InventorySlot slot = findSlotWithMostQuantity(itemName);
        // if slot exists & decrements quantity, purchase was successful 
        if (slot != null && slot.dispense()) {
            // update sales data
            salesData.put(itemName, salesData.get(itemName) + 1);
            return true;
        }
        return false;
    }

    private InventorySlot findSlotWithMostQuantity(String itemName) {
        // get current quantity of each slot of item
        List<InventorySlot> slots = getSlotsForItem(itemName);
        InventorySlot maxSlot = null;
        int maxQuantity = 0;

        // in all slots associated with item, find slot with most quantity
        for(InventorySlot slot : slots){
            int quantity = slot.getCurrentQuantity();
            // quantity of curr slot > max quantity && quantity > 0
            if(quantity > maxQuantity){
                maxSlot = slot;
                // reassign max quantity to quantity of curr slot
                maxQuantity = quantity;
            }
        }
        return maxSlot;
    }

    // when removing from cart, increment quantity of item in slot
    public void restockItem(String itemName, int amount) {
        List<InventorySlot> slots = getSlotsForItem(itemName);
        for (InventorySlot slot : slots) {
            // capacity of slot - curr quantity 
            int space = slot.getMaxCapacity() - slot.getCurrentQuantity();
            // slot has space to restock
            if (space > 0) {
                // can't restock more than available space
                int min = Math.min(space, amount);
                slot.restock(min);
                amount -= min;
            }
            if (amount <= 0){
                break;
            }
        }
    }
    
    // restock all slots to max capacity
    public void restockAll(){
        for(InventorySlot slot: grilledCheeseSlots){
            // curr quantity = max capacity method in InventorySlot
            slot.restockToMax();
        }
        for(InventorySlot slot: drinkSlots){
            slot.restockToMax();
        }
    }
    
    public void reassignDrinkSlots() {
        //System.out.println("Before reassignment: " + slotAssignments);
    
        String unused = getLeastPopularDrink();
        String popular = getPopularDrink();
        
        // reassignment only if drinks are diff & least popular drink has at least 1 slot
        if (!unused.equals(popular) && slotAssignments.getOrDefault(unused, 0) > 0) {
            // decrement/increment slots for item
            for(InventorySlot slot: drinkSlots){
                if(slot.getItemName().equals(unused)){
                    // decrement slot for least popular drink
                    slotAssignments.put(unused, slotAssignments.get(unused)-1);
                    // increment slot for most popular drink
                    slotAssignments.put(popular, slotAssignments.get(popular)+1);

                    // change replaced slot to popular and restock to capacity
                    slot.setItemName(popular);
                    slot.restockToMax();
                    break;
                }
            }
        }
       
        //System.out.println("After reassignment: " + slotAssignments);
    }
    
    private String getPopularDrink() {
        String popularDrink = "Coke"; 
        int maxQuantity = -1;

        for(String item: salesData.keySet()){
            // reassignment only applies to drinks
            if(!item.equals("Grilled Cheese")){
                int quantity = salesData.get(item);
                if(quantity > maxQuantity){
                    maxQuantity = quantity;
                    popularDrink = item;
                }
            }
        }   
        return popularDrink;
    }

    private String getLeastPopularDrink() {
        String leastPopularDrink = "Water"; 
        int minQuantity = Integer.MAX_VALUE;

        for(String item: salesData.keySet()){
            if(!item.equals("Grilled Cheese")){
                int quantity = salesData.get(item);
                if(quantity < minQuantity){
                    minQuantity = quantity;
                    leastPopularDrink = item;
                }
            }
        }
        return leastPopularDrink;
    }
    
    public int getGrilledCheeseStock() {
        int total = 0;
        for (InventorySlot slot : grilledCheeseSlots) {
            total += slot.getCurrentQuantity();
        }
        return total;
    }
    
    public int getDrinkStock(String drinkName) {
        int total = 0;
        for (InventorySlot slot : drinkSlots) {
            if (slot.getItemName().equals(drinkName)) {
                total += slot.getCurrentQuantity();
            }
        }
        return total;
    }
    
    
    public boolean isGrilledCheeseOutOfStock() {
        return getGrilledCheeseStock() <= 0;
    }
    
    public boolean isDrinkOutOfStock(String drinkName) {
        return getDrinkStock(drinkName) <= 0;
    }
    
    public double getGrilledCheesePrice() {
        // prices <GC, $>
        return prices.get("Grilled Cheese");
    }
    
    public double getDrinkPrice(String drinkName) {
        return prices.get(drinkName);
    }
    
    public ObservableMap<String, Integer> getSalesData() {
        return salesData;
    }
    
    public double getTotalRevenue() {
        double total = 0.0;
        // Loop over keys in the map
        // access all names of items sold (key only in pair)
        for (String itemName : salesData.keySet()) {
            int soldNum = salesData.get(itemName);  
            double price = prices.get(itemName);        
            total += soldNum * price;              
        }
        return total;
    }
    
    public Map<String, Integer> getSlotAssignments() {
        // return copy of slot assignment so original is not modified
        return Collections.unmodifiableMap(slotAssignments);
    }
    
    // get all slots for given item
    public List<InventorySlot> getSlotsForItem(String itemName) {
        List<InventorySlot> slots = new ArrayList<>();
        if (itemName.equals("Grilled Cheese")) {
            slots.addAll(grilledCheeseSlots);
        } else {
            for(InventorySlot slot : drinkSlots){
                if(slot.getItemName().equals(itemName)){
                    slots.add(slot);
                }
            }
        }
        return slots;
    }

    public List<InventorySlot> getAllSlots() {
        List<InventorySlot> allSlots = new ArrayList<>();
        allSlots.addAll(grilledCheeseSlots);
        allSlots.addAll(drinkSlots);
        return allSlots;
    }

    public List<InventorySlot> getAllDrinkSlots() {
        // copy of drink slots
        return new ArrayList<>(drinkSlots);
    }

    public double getPrice(String itemName) {
        if(prices.containsKey(itemName)){
            return prices.get(itemName);
        }
        else{
            return 0.00; 
        }
    }
}