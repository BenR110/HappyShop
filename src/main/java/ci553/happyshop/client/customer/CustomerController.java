package ci553.happyshop.client.customer;

import java.util.ArrayList;
import ci553.happyshop.catalogue.Product;

public class CustomerController {
    public CustomerModel cusModel;

    public void doAction(String action) {
        switch (action) {
            case "Search":
                cusModel.search();
                break;
            case "Add to Trolley":
                cusModel.addToTrolley();
                break;
            case "Cancel":
                cusModel.cancel();
                break;
            case "Check Out":
                cusModel.checkOut();
                break;
            case "OK & Close":
                cusModel.closeReceipt();
                break;
        }
    }
    public void removeFromTrolley(String productId) {
        cusModel.removeFromTrolley(productId);
    }

    //Handles changes to product quantities in the trolley
    public void updateTrolleyQuantity(String productId, int newQuantity) {
        cusModel.updateTrolleyQuantity(productId, newQuantity);
    }

    //Handles product catalogue searches
    public ArrayList<Product> searchCatalogue(String keyword) {
        return cusModel.searchCatalogue(keyword);
    }

    //Handles adding products directly from the catalogue
    public void addCatalogueProduct(String productId, int quantity) {
        cusModel.addCatalogueProduct(productId, quantity);
    }

    //Retrieves the available stock for a catalogue product
    public int getCatalogueAvailableStock(Product product) {
        return cusModel.getCatalogueAvailableStock(product);
    }

}
