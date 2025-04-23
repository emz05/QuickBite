package app;

import javafx.fxml.FXML;
import javafx.scene.control.*;


public class CartItemController {
    @FXML private Label nameLabel;
    @FXML private Label priceLabel;
    @FXML private Button removeButton;

    public void setData(CartItem item, FoodTruckModel model, Runnable onRemove) {
        nameLabel.setText(item.getName());
        priceLabel.setText("$" + model.monetaryFormat(item.getPrice()));
        removeButton.setOnAction(e -> onRemove.run());
    }
}

