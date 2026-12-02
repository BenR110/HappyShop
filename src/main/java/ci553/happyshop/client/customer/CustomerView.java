package ci553.happyshop.client.customer;

import ci553.happyshop.utility.StorageLocation;
import ci553.happyshop.utility.UIStyle;
import ci553.happyshop.utility.WinPosManager;
import ci553.happyshop.utility.WindowBounds;
import javafx.event.ActionEvent;
import javafx.geometry.Pos;
import javafx.scene.Node;
import javafx.scene.Scene;
import javafx.scene.control.*;
import javafx.scene.image.Image;
import javafx.scene.image.ImageView;
import javafx.scene.layout.*;
import javafx.scene.paint.Color;
import javafx.scene.shape.Line;
import javafx.stage.Stage;
import java.time.YearMonth;
import javafx.animation.KeyFrame;
import javafx.animation.Timeline;
import javafx.stage.WindowEvent;
import javafx.util.Duration;

/**
 * The CustomerView is separated into two sections by a line :
 *
 * 1. Search Page – Always visible, allowing customers to browse and search for products.
 * 2. the second page – display either the Trolley Page or the Receipt Page
 *    depending on the current context. Only one of these is shown at a time.
 */

public class CustomerView  {
    public CustomerController cusController;

    private final int WIDTH = UIStyle.customerWinWidth;
    private final int HEIGHT = UIStyle.customerWinHeight;
    private final int COLUMN_WIDTH = WIDTH / 2 - 10;

    private HBox hbRoot; // Top-level layout manager
    private VBox vbTrolleyPage;  //vbTrolleyPage and vbReceiptPage will swap with each other when need
    private VBox vbReceiptPage;
    private VBox vbPaymentPage;

    //Card payment input fields.
    //Made accessible throughout CustomerView so the customers details can be checked before payment.
    private TextField tfCardName;
    private TextField tfCardNumber;
    private TextField tfExpiry;
    private PasswordField tfCVV;

    TextField tfId; //for user input on the search page. Made accessible so it can be accessed or modified by CustomerModel
    TextField tfKeyword; // part of the product description
                         // for user input on the search page.
                         // Optional extension: made accessible so it can be accessed by CustomerModel.
    Button btnAddToTrolley;
    ComboBox<Integer> cbQuantity;
    //four UI controls needs updating when program going on
    private ImageView ivProduct; //image area in searchPage
    private Label lbProductText;//product text info in searchPage
    private TextArea taTrolley;//in trolley Page
    private VBox vbTrolleyItems;//Holds individual product rows and there bin icons
    private Label lbTrolleyTotal;//will display total price
    private VBox vbCatalogueItems;//Holds individual product cards
    private Timeline catalogueRefreshTimer;//Automatically refreshes the catalogue at regular intervals
    private String previousCatalogueState = "";//Stores the previous catalogue state to detect changes
    private TextArea taReceipt;//in receipt page

    // Holds a reference to this CustomerView window for future access and management
    // (e.g., positioning the removeProductNotifier when needed).
    private Stage viewWindow;

    public void start(Stage window) {
        VBox vbSearchPage = createSearchPage();
        vbTrolleyPage = CreateTrolleyPage();
        vbReceiptPage = createReceiptPage();
        vbPaymentPage = createPaymentPage();



        hbRoot = new HBox(10, vbSearchPage, vbTrolleyPage); //initialize to show trolleyPage
        hbRoot.setAlignment(Pos.CENTER);
        hbRoot.setStyle(UIStyle.rootStyleGreen);

        Scene scene = new Scene(hbRoot, WIDTH, HEIGHT);
        window.setScene(scene);
        window.setTitle("🛒 HappyShop Standard Customer Client");
        WinPosManager.registerWindow(window,WIDTH,HEIGHT); //calculate position x and y for this window
        window.show();
        viewWindow=window;// Sets viewWindow to this window for future reference and management.

        //Displays the full product catalogue on startup
        updateCatalogue();

        startCatlogueRefresh();

        window.addEventHandler(
                WindowEvent.WINDOW_HIDDEN,
                e -> catalogueRefreshTimer.stop());

     }

    private VBox createSearchPage() {
        Label laPageTitle = new Label("🔍 Browse & Search Products 🔍");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        Label laId = new Label("Product Number:");
        laId.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        laId.setMinWidth(140);
        tfId = new TextField();
        tfId.setPromptText("Enter product number");
        tfId.setStyle(UIStyle.customerTextFieldStyle);

        HBox hbId = new HBox(10, laId, tfId);

        Label laKeyword = new Label("Product Name:");
        laKeyword.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        tfKeyword = new TextField();
        laKeyword.setMinWidth(140);
        tfKeyword.setPrefWidth(180);
        tfKeyword.setMinWidth(180);
        tfKeyword.setMaxWidth(180);
        tfKeyword.setPromptText("Enter product name");
        tfKeyword.setStyle(UIStyle.customerTextFieldStyle);

        HBox hbName = new HBox(10, laKeyword, tfKeyword);

        Label laQuantity = new Label("Quantity:");
        laQuantity.setStyle("-fx-font-weight: bold; -fx-font-size: 14px; -fx-text-fill: white;");
        laQuantity.setMinWidth(140);

        cbQuantity = new ComboBox<>();
        cbQuantity.getItems().add(1);
        cbQuantity.setValue(1);
        cbQuantity.setDisable(true);

        HBox hbQuantity = new HBox(10, laQuantity, cbQuantity);

        Label laPlaceHolder = new Label(  " ".repeat(15)); //create left-side spacing so that this HBox aligns with others in the layout.
        Button btnSearch = new Button("Search");
        btnSearch.setStyle(UIStyle.buttonStyle);
        btnSearch.setOnAction(e -> updateCatalogue());
        tfKeyword.setOnAction(e -> updateCatalogue());

        btnAddToTrolley = new Button("Add to Trolley");
        btnAddToTrolley.setDisable(true);
        btnAddToTrolley.setStyle(UIStyle.buttonStyle);
        btnAddToTrolley.setOnAction(this::buttonClicked);
        HBox hbBtns = new HBox(10, laPlaceHolder,btnSearch, btnAddToTrolley);

        ivProduct = new ImageView("imageHolder.jpg");
        ivProduct.setFitHeight(60);
        ivProduct.setFitWidth(60);
        ivProduct.setPreserveRatio(true); // Image keeps its original shape and fits inside 60×60
        ivProduct.setSmooth(true); //make it smooth and nice-looking

        lbProductText = new Label("Thank you for using Happy Shop.");
        lbProductText.setWrapText(true);
        lbProductText.setMinHeight(Label.USE_PREF_SIZE);// Allow auto-resize
        lbProductText.setStyle(
                "-fx-background-color: transparent;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-size: 14px;"
        );
        HBox hbSearchResult = new HBox(5, ivProduct, lbProductText);
        hbSearchResult.setAlignment(Pos.CENTER_LEFT);

        //Creates a scrollable product catalogue
        vbCatalogueItems = new VBox(10);
        vbCatalogueItems.setStyle("-fx-padding: 10px;");

        ScrollPane spCatalogue = new ScrollPane(vbCatalogueItems);
        spCatalogue.setFitToWidth(true);
        spCatalogue.setPrefHeight(HEIGHT - 150);

        //Creates a heading for the product catalogue
        Label lbCatalogueTitle = new Label("Happy Shop Catalogue");

        lbCatalogueTitle.setStyle(
                "-fx-font-size: 18px;" +
                "-fx-font-weight: bold;" +
                "-fx-text-fill: white;"
        );

        lbCatalogueTitle.setMaxWidth(Double.MAX_VALUE);
        lbCatalogueTitle.setAlignment(Pos.CENTER_LEFT);

        VBox vbSearchPage = new VBox(15, laPageTitle, hbName, btnSearch, lbCatalogueTitle, spCatalogue);
        vbSearchPage.setPrefWidth(COLUMN_WIDTH);
        vbSearchPage.setAlignment(Pos.TOP_CENTER);
        vbSearchPage.setStyle("-fx-padding: 15px;");

        return vbSearchPage;
    }

    private VBox CreateTrolleyPage() {
        Label laPageTitle = new Label("🛒🛒  Trolley 🛒🛒");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        taTrolley = new TextArea();
        taTrolley.setEditable(false);
        taTrolley.setPrefSize(250, HEIGHT-50);

        vbTrolleyItems = new VBox(10);
        vbTrolleyItems.setStyle("-fx-padding: 10px;");

        lbTrolleyTotal = new Label("Total Cost: £0.00");
        lbTrolleyTotal.setStyle("-fx-font-weight: bold;" +
                "-fx-text-fill: white;"+
                "-fx-font-size: 20px;");

        ScrollPane spTrolley = new ScrollPane(vbTrolleyItems);
        spTrolley.setFitToWidth(true);
        spTrolley.setPrefSize(250, HEIGHT-50);

        Button btnCancel = new Button("Cancel");
        btnCancel.setOnAction(this::buttonClicked);
        btnCancel.setStyle(
                "-fx-background-color: #D9534F;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 5px;"
        );
        btnCancel.setMinWidth(100);

        Button btnCheckout = new Button("Check Out");
        btnCheckout.setOnAction(this::buttonClicked);
        btnCheckout.setStyle(
                "-fx-background-color: #28A745;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 5px;"
        );
        btnCheckout.setMinWidth(130);

        HBox hbBtns = new HBox(10, btnCancel,btnCheckout);
        hbBtns.setStyle("-fx-padding: 15px;");
        hbBtns.setAlignment(Pos.CENTER);

        vbTrolleyPage = new VBox(15, laPageTitle, spTrolley, lbTrolleyTotal, hbBtns);
        vbTrolleyPage.setPrefWidth(COLUMN_WIDTH);
        vbTrolleyPage.setAlignment(Pos.TOP_CENTER);
        vbTrolleyPage.setStyle("-fx-padding: 15px;");
        return vbTrolleyPage;
    }

    private VBox createReceiptPage() {
        Label laPageTitle = new Label("Receipt");
        laPageTitle.setStyle(UIStyle.labelTitleStyle);

        taReceipt = new TextArea();
        taReceipt.setEditable(false);
        taReceipt.setPrefSize(WIDTH/2, HEIGHT-50);

        Button btnCloseReceipt = new Button("OK & Close"); //btn for closing receipt and showing trolley page
        btnCloseReceipt.setStyle(UIStyle.buttonStyle);

        btnCloseReceipt.setOnAction(this::buttonClicked);

        vbReceiptPage = new VBox(15, laPageTitle, taReceipt, btnCloseReceipt);
        vbReceiptPage.setPrefWidth(COLUMN_WIDTH);
        vbReceiptPage.setAlignment(Pos.TOP_CENTER);
        vbReceiptPage.setStyle(UIStyle.rootStyleYellow);
        return vbReceiptPage;
    }

    private VBox createPaymentPage() {

        Label laPaymentTitle = new Label("💳 Card Payment");
        laPaymentTitle.setStyle(UIStyle.labelTitleStyle);

        Label laMessage = new Label(
                "Demo payment only - no real card details required"
        );
        laMessage.setStyle("-fx-text-fill: white;");

        //CardHolder name
        Label laCardName = new Label("Cardholder Name");
        laCardName.setStyle("-fx-text-fill: white;");

        tfCardName = new TextField();
        tfCardName.setPromptText("Enter cardholder name");
        tfCardName.setMaxWidth(250);

        //Card Number
        Label laCardNumber = new Label("Card Number");
        laCardNumber.setStyle("-fx-text-fill: white;");

        tfCardNumber = new TextField();
        tfCardNumber.setPromptText("Enter 16-digit card number");
        tfCardNumber.setMaxWidth(250);

        //Expiry Date
        Label laExpiry = new Label("Expiry Date");
        laExpiry.setStyle("-fx-text-fill: white;");

        tfExpiry = new TextField();
        tfExpiry.setPromptText("MM/YY");
        tfExpiry.setMaxWidth(250);

        // CVV
        Label laCVV = new Label("CVV");
        laCVV.setStyle("-fx-text-fill: white;");

        tfCVV = new PasswordField();
        tfCVV.setPromptText("Enter 3-digit CVV");
        tfCVV.setMaxWidth(250);

        Button btnPay = new Button("Confirm Payment");
        btnPay.setStyle(
                "-fx-background-color: #28A745;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 5px;"
        );
        btnPay.setMinWidth(180);
        btnPay.setOnAction(this::buttonClicked);

        Button btnBack = new Button("Back to Trolley");
        btnBack.setStyle(
                "-fx-background-color: #D9534F;" +
                        "-fx-text-fill: white;" +
                        "-fx-font-weight: bold;" +
                        "-fx-background-radius: 5px;"
        );
        btnBack.setOnAction(this::buttonClicked);

        HBox hbButtons = new HBox(10, btnBack, btnPay);
        hbButtons.setAlignment(Pos.CENTER);

        VBox vbPaymentPage = new VBox(
            20,
            laPaymentTitle,
            laMessage,
            laCardName,
            tfCardName,
            laCardNumber,
            tfCardNumber,
            laExpiry,
            tfExpiry,
            laCVV,
            tfCVV,
            hbButtons
        );

        vbPaymentPage.setPrefWidth(COLUMN_WIDTH);
        vbPaymentPage.setAlignment(Pos.TOP_CENTER);
        vbPaymentPage.setStyle("-fx-padding: 20px;");

        return vbPaymentPage;
    }

    // Checks that the customer has entered valid card details
    private boolean validatePayment() {
        String name = tfCardName.getText().trim();
        String number = tfCardNumber.getText().trim();
        String expiry = tfExpiry.getText().trim();
        String cvv = tfCVV.getText().trim();

        String error = "";

        //Check cardholder name
        if (name.isEmpty()) {
            error = "Please enter the cardholder name";
        }

        //Check card number contains exactly 16 digits
        else if (!number.matches("\\d{16}")) {
            error = "Card number must contain 16 digits";
        }

        //Checks expiry date is in MM/YY format
        else if (!expiry.matches("(0[1-9]|1[0-2])/\\d{2}")) {
            error = "Expiry date must be in MM/YY format.";
        }

        //Checks that the card has not expired
        else if (YearMonth.of(
                2000 + Integer.parseInt(expiry.substring(3, 5)),
                Integer.parseInt(expiry.substring(0, 2))
        ).isBefore(YearMonth.now())) {

            error = "This card has expired please enter a valid card.";
        }

        //Checks CVV contains exactly 3 digits
        else if (!cvv.matches("\\d{3}")) {
            error = "CVV must contain 3 digits.";
        }

        //Displays an error message if any details are invalid
        if (!error.isEmpty()) {
            Alert alert = new Alert(Alert.AlertType.ERROR);
            alert.setTitle("Payment Error");
            alert.setHeaderText("Invalid Payment Details");
            alert.setContentText(error);
            alert.showAndWait();

            return false;
        }

        //All details passed validation
        return true;
    }

    private void buttonClicked(ActionEvent event) {
        Button btn = (Button)event.getSource();
        String action = btn.getText();

        if (action.equals("Search")) {
            updateCatalogue();//Searches the product by name
            return;
        }
        if(action.equals("Add to Trolley")){
            showTrolleyOrReceiptPage(vbTrolleyPage); //ensure trolleyPage shows if the last customer did not close their receiptPage
        }
        if (action.equals("Check Out")) {
            showTrolleyOrReceiptPage(vbPaymentPage);
            return;
        }
        if (action.equals("Back to Trolly")) {
            showTrolleyOrReceiptPage(vbTrolleyPage);
            return;
        }
        if (action.equals("Confirm Payment")) {
            if (validatePayment()) {
                cusController.doAction("Check Out");
            }
            return;
        }

        if(action.equals("OK & Close")){
            showTrolleyOrReceiptPage(vbTrolleyPage);
        }
        cusController.doAction(action);
    }


    public void update(String productImageName, String productTextInfo, String trolley, String receipt) {
        ivProduct.setImage(new Image(productImageName));
        lbProductText.setText(productTextInfo);
        taTrolley.setText(trolley);
        updateTrolleyItems();
        updateCatalogue();

        if (!receipt.equals("")) {
            showTrolleyOrReceiptPage(vbReceiptPage);
            taReceipt.setText(receipt);
        }
    }

    //Checks whether the catalogue information has changed
    private String getCatalogueState() {
        String keyword = tfKeyword.getText().trim();

        var products = cusController.searchCatalogue(keyword);

        StringBuilder state = new StringBuilder();

        for (var product : products) {
            state.append(product.getProductId())
                    .append(product.getProductDescription())
                    .append(product.getProductImageName())
                    .append(product.getUnitPrice())
                    .append(cusController.getCatalogueAvailableStock(product))
                    .append("|");
        }
        return state.toString();
    }

    //Automatically checks for catalogue changes every 5 seconds
    private void startCatlogueRefresh() {

        previousCatalogueState = getCatalogueState();

        catalogueRefreshTimer = new Timeline(
                new KeyFrame(Duration.seconds(5), e -> {

                    String currentState = getCatalogueState();

                    if (!currentState.equals(previousCatalogueState)) {
                        updateCatalogue();
                        previousCatalogueState = currentState;
                    }
                })
        );

        catalogueRefreshTimer.setCycleCount(Timeline.INDEFINITE);
        catalogueRefreshTimer.play();
    }

    //Displays products matching the customer's search
    private void updateCatalogue() {
        vbCatalogueItems.getChildren().clear();

        String keyword = tfKeyword.getText().trim();

        var products = cusController.searchCatalogue(keyword);

        if (products.isEmpty()) {
            vbCatalogueItems.getChildren().add(
                    new Label("No products found"));
            return;
        }

        //Creates a card for each matching product
        for (var product : products) {

            //Displays the product image
            String imagePath = StorageLocation.imageFolder
                    + product.getProductImageName();

            ImageView ivCatalogueProduct = new ImageView(
                    new Image(new java.io.File(imagePath).toURI().toString()));

            ivCatalogueProduct.setFitWidth(80);
            ivCatalogueProduct.setFitHeight(80);
            ivCatalogueProduct.setPreserveRatio(true);
            ivCatalogueProduct.setSmooth(true);

            Label lbName = new Label(product.getProductDescription());
            lbName.setStyle("-fx-font-size: 16px; -fx-font-weight: bold;");

            Label lbPrice = new Label(
                    String.format("£%.2f", product.getUnitPrice()));

            //Calculates the remaining stock available to the customer
            int availableStock = cusController.getCatalogueAvailableStock(product);

            Label lbStock = new Label(
                    "Stock remaining: " + availableStock);

            //Allows customers to select a product quantity in the catalogue
            ComboBox<Integer> cbCatalogueQuantity = new ComboBox<>();

            for (int i = 1; i <= availableStock; i++) {
                cbCatalogueQuantity.getItems().add(i);
            }

            if (availableStock > 0) {
                cbCatalogueQuantity.setValue(1);
            }

            cbCatalogueQuantity.setPrefWidth(75);
            cbCatalogueQuantity.setDisable(availableStock <= 0);

            //Creates an individual Add to Trolley button
            Button btnCatalogueAdd = new Button("Add to Trolley");

            btnCatalogueAdd.setStyle(
                    "-fx-background-color: #28A745;" +
                    "-fx-text-fill: white;" +
                    "-fx-background-radius: 5px;"
            );

            btnCatalogueAdd.setDisable(availableStock <= 0);

            //Adds the selected product and quantity to the trolley
            btnCatalogueAdd.setOnAction(e -> {
                Integer quantity = cbCatalogueQuantity.getValue();

                if (quantity != null) {
                    cusController.addCatalogueProduct(
                            product.getProductId(), quantity);

                    showTrolleyOrReceiptPage(vbTrolleyPage);
                    updateCatalogue();
                }
            });

            HBox catalogueControls = new HBox (10,
            cbCatalogueQuantity, btnCatalogueAdd);

            catalogueControls.setAlignment(Pos.CENTER_LEFT);

            VBox productDetails = new VBox(5, lbName, lbPrice,
                    lbStock, catalogueControls);

            HBox productCard = new HBox(15, ivCatalogueProduct, productDetails);
            productCard.setAlignment(Pos.CENTER_LEFT);
            productCard.setStyle(
                    "-fx-background-color: white;" +
                    "-fx-padding: 10px;" +
                    "-fx-background-radius: 5px;"
            );
            vbCatalogueItems.getChildren().add(productCard);
        }
    }

    //Updates the trolley with individual product rows
    private void updateTrolleyItems() {
        vbTrolleyItems.getChildren().clear();
        lbTrolleyTotal.setText("Total Cost: £0.00");

        var products = cusController.cusModel.getTrolley().getProducts();

        double total = 0;

        var groupedProducts = products.stream()
                .collect(java.util.stream.Collectors.groupingBy(
                        product -> product.getProductId()));

        for (var entry : groupedProducts.entrySet()) {
            var product = entry.getValue().get(0);

            int quantity = entry.getValue().stream()
                    .mapToInt(p -> p.getOrderedQuantity()).sum();

            double price = product.getUnitPrice() * quantity;
            total += price;

            Label lbItem = new Label(
                    product.getProductId() + " " +
                            product.getProductDescription()
            );

            Label lbPrice = new Label(String.format("£%.2f", price));
            lbItem.setStyle("-fx-font-size: 16px;");
            lbPrice.setStyle("-fx-font-size: 16px;");

            //Allows customers to edit the quantity in the trolley
            ComboBox<Integer> cbTrolleyQuantity = new ComboBox<>();

            for (int i = 1; i <= Math.max(quantity, product.getStockQuantity()); i++) {
                cbTrolleyQuantity.getItems().add(i);
            }

            cbTrolleyQuantity.setValue(quantity);
            cbTrolleyQuantity.setPrefWidth(75);
            cbTrolleyQuantity.setStyle("-fx-font-size: 16px;");

            cbTrolleyQuantity.setOnAction(e -> {
                Integer selectedQuantity = cbTrolleyQuantity.getValue();

                if (selectedQuantity != null && selectedQuantity != quantity) {
                    cusController.updateTrolleyQuantity(
                            product.getProductId(), selectedQuantity);

                    updateTrolleyItems();
                }
            });

            Button btnDelete = new Button("\uD83D\uDDD1");
            btnDelete.setStyle("-fx-background-color: #D9534F;" +
                    "-fx-text-fill: white;");

            btnDelete.setOnAction(e ->
                    cusController.removeFromTrolley(product.getProductId()));

            HBox row = new HBox(10, lbItem, cbTrolleyQuantity, lbPrice, btnDelete);
            row.setAlignment(Pos.CENTER_LEFT);

            vbTrolleyItems.getChildren().add(row);
        }

        lbTrolleyTotal.setText(String.format("Total Cost: £%.2f", total));
    }

    // Replaces the last child of hbRoot with the specified page.
    // the last child is either vbTrolleyPage or vbReceiptPage.
    private void showTrolleyOrReceiptPage(Node pageToShow) {
        int lastIndex = hbRoot.getChildren().size() - 1;
        if (lastIndex >= 0) {
            hbRoot.getChildren().set(lastIndex, pageToShow);
        }
    }

    WindowBounds getWindowBounds() {
        return new WindowBounds(viewWindow.getX(), viewWindow.getY(),
                  viewWindow.getWidth(), viewWindow.getHeight());
    }
}
