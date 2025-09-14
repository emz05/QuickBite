# Grilled Cheese Food Truck

This JavaFX Project uses SceneBuilder to implement a customer and adminstration interface on distinct panels with their respective functions.

## Description

This project simulates a vending machine where items displayed in the slots can be purchased through unique buttons on the interface. Items containing more than one slot prioritizes dispensing from the slot with higher quantity. The Food Truck Manager can manage the store's inventory and data through the adminstration panel interface. The administrator can restock items, track sales history, and reassign drinks by replacing the least favored drink with the most. 

## Features

* Interactive GUI built with JavaFX and SceneBuilder
* Customer panel to place orders off of given menu items

## Additional Features

### Administration Panel

* Drink reassignment off of popularity
* Sales analytics
* Inventory management

### Reset

Instead of exiting the program to reset all interactions made with the interface, the user can refresh all data to the beginning by accessing the reset button.  

### Reciept Display

User can choose to recieve a summary of all items purchased and the total cost as a reference for their convenience.

### Pie Chart

The pie chart accesses the quantity of all the drink sales made to clearly display the current popularity of each drink.

This will allow the adminstrator to quickly reference which drinks should be properly reassigned when the reassignDrink function is implemented.

### Restock

The administrator can select the corresponding slot in the TableView that is wanted to be restocked.

The amount can be provided through an interactive text box. 

It handles the following errors during restocks:
* amount exceeds capacity (difference is set as amount instead)
* slot is not selected or amount not given
* slot is already at capacity

User has the capability to restock a selected item or all of them at once.

### Order Placement

Customers can reference their selections in the side panel.

The panel is interactive as users can remove items if wanted. After user removes an item, it is restocked back into the inventory as displayed by the slot's quantity count. The panel is implemented through a scroll pane in SceneBuilder in case the customer's order exceeds the current formatted display.

The total cost is displayed dynamically.

### Out of Stock Image

Once the quantity for a specific slot is all used up, greyscale is applied to the image to represent that the item is out of stock. 

An error display window shows up when customer attempts to buy an out of stock item. 

## Getting Started
### Dependencies

* Java (JDK 17 recommended)
* JavaFX SDK 
* OS: any system compatible with Java

### Installing

* clone/download all files
* ensure all files are in their corresponding directories as given below
```
Project/
    .vscode/
        launch.json
        settings.json
    bin/
        app/
            (all files)
    src/
        app/
            *.java
            *.fxml
            *.css
            *.png
    README.md
```
* have JavaFX SDK installed and access the path to lib
* configure the launch.json by replacing $path to javafx lib$ with the actual JavaFX lib path
```
"vmArgs": "--module-path $path to javafx lib$ --add-modules javafx.controls,javafx.fxml"
```

### Executing program

```
To compile: javac --module-path $path to javafx lib$ --add-modules javafx.controls,javafx.fxml app/*.java
```
```
To run: java --module-path $path to javafx lib$ --add-modules javafx.controls,javafx.fxml -cp . app.App
```


## Credits

Developed by Emily Ji 
* used JavaFx Application starter file from JDK Guide provided by Professor LightFoot and TAs as the code foundation