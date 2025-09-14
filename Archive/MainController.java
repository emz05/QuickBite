package app;

import javafx.fxml.FXML;
import javafx.fxml.FXMLLoader;
import javafx.scene.Parent;
import java.io.IOException;
import javafx.scene.layout.StackPane;


public class MainController {
    @FXML private StackPane contentPane;

    private FoodTruckModel model = new FoodTruckModel();

    @FXML
    public void initialize() {
        // default view
        showCustomerView();
    }

    @FXML
    private void showCustomerView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("CustomerView.fxml"));
            Parent customerView = loader.load();
            CustomerController customerController = loader.getController();
            customerController.setModel(model);
            contentPane.getChildren().setAll(customerView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    @FXML
    private void showAdminView() {
        try {
            FXMLLoader loader = new FXMLLoader(getClass().getResource("AdminView.fxml"));
            Parent adminView = loader.load();
            AdminController adminController = loader.getController();
            adminController.setModel(model);
            contentPane.getChildren().setAll(adminView);
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
