package ci553.happyshop.client.customer;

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

}
