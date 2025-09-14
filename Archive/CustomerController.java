package app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import javafx.scene.Scene;
import javafx.stage.Stage;
import javafx.scene.Node;
import javafx.event.ActionEvent;
import java.io.IOException;
import javafx.scene.control.*;
import javafx.scene.effect.ColorAdjust;
import javafx.scene.layout.*;
import javafx.collections.*;
import java.util.List;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import java.util.Map;
import java.util.HashMap;


public class CustomerController {

    // Select Item Buttons
    @FXML private Button grilledCheeseButton;
    @FXML private Button cokeButton;
    @FXML private Button waterButton;
    @FXML private Button rootBeerButton;
    @FXML private Button spriteButton;

    // Food Quantity Labels
    @FXML private Label grilledCheeseS;
    @FXML private Label grilledCheeseS2;
    
    // Drink Quantity Labels
    @FXML private Label label1Qty;
    @FXML private Label label2Qty;
    @FXML private Label label3Qty;
    @FXML private Label label4Qty;
    @FXML private Label label5Qty;
    @FXML private Label label6Qty;

    // Total Labels
    @FXML private Label grilledCheeseTot;
    @FXML private Label cokeTot;
    @FXML private Label waterTot;
    @FXML private Label rootBeerTot;
    @FXML private Label spriteTot;
    
    // Price Labels
    @FXML private Label grilledCheesePrice;
    @FXML private Label cokePrice;
    @FXML private Label waterPrice;
    @FXML private Label rootBeerPrice;
    @FXML private Label spritePrice;
    
    // Shopping Cart
    @FXML private VBox cartItemsContainer;
    @FXML private Label cartTotalLabel;
    @FXML private Button checkoutButton;
    @FXML private Button printReceiptButton;

    // Images 
    @FXML private ImageView grilledCheeseImage;
    @FXML private ImageView grilledCheeseImage2;
    @FXML private ImageView drinkSlot1;
    @FXML private ImageView drinkSlot2;
    @FXML private ImageView drinkSlot3;
    @FXML private ImageView drinkSlot4;
    @FXML private ImageView drinkSlot5;
    @FXML private ImageView drinkSlot6;

    //@FXML private VBox cartItemsContainer;
    @FXML private ScrollPane cartScrollPane;
    
    private ObservableList<CartItem> cartItems = FXCollections.observableArrayList();
    private final Map<Integer, SlotClass> slotMap = new HashMap<>();
    private FoodTruckModel model = new FoodTruckModel();

    private class SlotClass{
        ImageView imageView;
        Label quantityLabel;
        String currentItem;

        public SlotClass(ImageView imageView, Label quantityLabel){
            this.imageView = imageView;
            this.quantityLabel = quantityLabel;
        }
    }

    
    public void setModel(FoodTruckModel model) {
        this.model = model;
        initialize();
    }
    
    @FXML
    public void initialize() {
        // set prices
        grilledCheesePrice.setText("$" + model.monetaryFormat(model.getGrilledCheesePrice()));
        cokePrice.setText("$" + model.monetaryFormat(model.getDrinkPrice("Coke")));
        waterPrice.setText("$" + model.monetaryFormat(model.getDrinkPrice("Water")));
        rootBeerPrice.setText("$" + model.monetaryFormat(model.getDrinkPrice("Root Beer")));
        spritePrice.setText("$" + model.monetaryFormat(model.getDrinkPrice("Sprite")));
        
        slotMap.put(1, new SlotClass(drinkSlot1, label1Qty));
        slotMap.put(2, new SlotClass(drinkSlot2, label2Qty));
        slotMap.put(3, new SlotClass(drinkSlot3, label3Qty));
        slotMap.put(4, new SlotClass(drinkSlot4, label4Qty));
        slotMap.put(5, new SlotClass(drinkSlot5, label5Qty));
        slotMap.put(6, new SlotClass(drinkSlot6, label6Qty));


        updateInventoryDisplay();
        setupCartView();
    }

    // reset all user interactions
    @FXML
    private void backToMain(ActionEvent event) throws IOException {
        Parent root = FXMLLoader.load(getClass().getResource("MainView.fxml"));
        Stage stage = (Stage)((Node)event.getSource()).getScene().getWindow();
        Scene scene = new Scene(root);
        stage.setScene(scene);
        stage.show();
    }

    private void updateInventoryDisplay() {
        // get all slots asscociated with grilled cheese
        List<InventorySlot> grilledCheeseSlots = model.getSlotsForItem("Grilled Cheese");
        // get quantity of first slot in grilledCheeseSlots 
        grilledCheeseS.setText("Qty: " + grilledCheeseSlots.get(0).getCurrentQuantity());
        grilledCheeseS2.setText("Qty: " + grilledCheeseSlots.get(1).getCurrentQuantity());

        Map<String, Integer> slotCounters = new HashMap<>();
        slotCounters.put("Coke", 0);
        slotCounters.put("Sprite", 0);
        slotCounters.put("Water", 0);
        slotCounters.put("Root Beer", 0);

        // set quantity and image for each drink slot
        List<InventorySlot> drinkSlots = model.getAllDrinkSlots();
        for(int i =0; i < drinkSlots.size(); ++i){
            InventorySlot slot = drinkSlots.get(i);
            SlotClass ui = slotMap.get(i+1);
            ui.currentItem = slot.getItemName();
            ui.quantityLabel.setText("Qty: " + slot.getCurrentQuantity());

            Image image = null;
            try{
                switch(slot.getItemName()){
                    case "Coke": 
                        image = new Image(getClass().getResourceAsStream("coke.png"));
                        break;
                    case "Sprite":
                        image = new Image(getClass().getResourceAsStream("sprite.png"));
                        break;
                    case "Water":
                        image = new Image(getClass().getResourceAsStream("water.png"));
                        break;
                    case "Root Beer":
                        image = new Image(getClass().getResourceAsStream("rootbeer.png"));
                        break;
                }
            }
            catch(Exception e){
                System.out.println("");
            }
            if(image != null){
                ui.imageView.setImage(image);
            }

            ColorAdjust grayscale = new ColorAdjust();
            grayscale.setSaturation(-1);

            if (slot.getCurrentQuantity() == 0) {
                ui.imageView.setEffect(grayscale);     
                ui.imageView.setOpacity(0.4);          
            }
            else {
                ui.imageView.setEffect(null);     
                ui.imageView.setOpacity(1.0);
            }
        }
        // total quantity of each drink
        grilledCheeseTot.setText(model.getGrilledCheeseStock() + "x");
        cokeTot.setText(model.getDrinkStock("Coke") + "x");
        waterTot.setText(model.getDrinkStock("Water") + "x");
        rootBeerTot.setText(model.getDrinkStock("Root Beer") + "x");
        spriteTot.setText(model.getDrinkStock("Sprite") + "x");
    }
    
    @FXML
    private void purchaseGrilledCheese(ActionEvent event) {
        if (model.purchaseItem("Grilled Cheese")) {
            addToCart("Grilled Cheese", model.getGrilledCheesePrice());
        } else {
            showAlert("Sold Out", "Grilled Cheese is out of stock.");
        }
        updateInventoryDisplay();
    }

    @FXML
    private void purchaseCoke(ActionEvent event) {
        drinkPurchase("Coke");
    }
    
    @FXML
    private void purchaseWater(ActionEvent event) {
        drinkPurchase("Water");
    }
    
    @FXML
    private void purchaseRootBeer(ActionEvent event) {
        drinkPurchase("Root Beer");
    }
    
    @FXML
    private void purchaseSprite(ActionEvent event) {
        drinkPurchase("Sprite");
    }

    private void drinkPurchase(String drinkName) {
        if (model.purchaseItem(drinkName)) {
            addToCart(drinkName, model.getDrinkPrice(drinkName));
            updateInventoryDisplay();
        } else {
            showAlert("Sold Out", drinkName + " is out of stock.");
        }
    }
    
    // cart view, updates thru user interaction
    private void setupCartView() {
        // listener allows cart to be updated dynamically
        cartItems.addListener((ListChangeListener<CartItem>) change -> {
            cartItemsContainer.getChildren().clear();
    
            for (CartItem item : cartItems) {
                try {
                    FXMLLoader loader = new FXMLLoader(getClass().getResource("CartItemView.fxml"));
                    Parent itemRow = loader.load();
    
                    CartItemController controller = loader.getController();
                    controller.setData(item, model, () -> {
                        cartItems.remove(item);
                        // incr quantity 
                        model.restockItem(item.getName(), 1);
                        updateCartTotal();
                        updateInventoryDisplay();
                    });
                    // add row to cart
                    cartItemsContainer.getChildren().add(itemRow);
                } catch (IOException e) {
                    e.printStackTrace();
                }
            }
            updateCartTotal();
        });
    }
    
    private double calculateCartTotal() {
        double total = 0.0;
        for (CartItem item : cartItems) {
            total += item.getPrice();
        }
        return total;
    }
    
    private void updateCartTotal(){
        double total = calculateCartTotal();
        cartTotalLabel.setText("Total: $" + model.monetaryFormat(total));
        // disable buttons when cart is empty
        checkoutButton.setDisable(cartItems.isEmpty());
        printReceiptButton.setDisable(cartItems.isEmpty());

    }
    
    private void addToCart(String name, double price) {
        cartItems.add(new CartItem(name, price));
    }
    
    @FXML
    private void handleCheckout(ActionEvent event) {
        showAlert("Transaction Successful", "Thank you!");
        cartItems.clear();
    }
    
    @FXML
    private void handlePrintReceipt(ActionEvent event) {
        StringBuilder receipt = new StringBuilder();
        receipt.append(" ౨ৎ Grilled Cheese Food Truck ౨ৎ\n\n");
        receipt.append("Items:\n");
        receipt.append("---------------------------------\n");
        
        for (CartItem item : cartItems) {
            String formattedLine = String.format("%-24s %8s", item.getName(), "$" + model.monetaryFormat(item.getPrice()));
            receipt.append(formattedLine).append("\n");
        }
        double total = calculateCartTotal();
        receipt.append("---------------------------------\n");
        receipt.append("\nTotal: $").append(model.monetaryFormat(total));
        receipt.append("\n\nThank you for your purchase!\n");
        
        TextArea receiptArea = new TextArea(receipt.toString());
        // user cannot edit receipt
        receiptArea.setEditable(false);
        receiptArea.setStyle("-fx-font-family: 'Courier New'; -fx-font-size: 14px;");
        Stage receiptStage = new Stage();
        receiptStage.setScene(new Scene(new StackPane(receiptArea), 300, 400));
        receiptStage.setTitle("Your Receipt");
        receiptStage.show();
        cartItems.clear();
    }
    
    private void showAlert(String title, String message) {
        Alert alert = new Alert(Alert.AlertType.INFORMATION);
        alert.setTitle(title);
        alert.setHeaderText(null);
        alert.setContentText(message);
        alert.showAndWait();
    }
}