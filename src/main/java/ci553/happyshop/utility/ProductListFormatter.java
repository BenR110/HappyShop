package ci553.happyshop.utility;

import ci553.happyshop.catalogue.Product;

import java.util.ArrayList;

/**
 * This class builds a formatted, receipt-like summary from a list of products.
 * It is used by:
 * 1. CustomerModel – to display the trolley and receipt
 * 2. The Order class – to generate a summary for writing to an order's file
 */

public class ProductListFormatter {
    /**
     * Builds a formatted string showing each product's ID, description,
     * quantity ordered, and total price. Also includes a total price at the end.
     * @param proList a List of products
     * @return A nicely formatted string representation of the product list with totals
     */
    public static String buildString(ArrayList<Product> proList) {
        StringBuilder sb = new StringBuilder();
        double totalPrice=0;


        java.util.Map<String, Integer> quantities = new java.util.LinkedHashMap<>();
        java.util.Map<String, Product> products = new java.util.LinkedHashMap<>();

        for (Product pr : proList) {
            String id = pr.getProductId();

            quantities.put(id, quantities.getOrDefault(id, 0)
                    + pr.getOrderedQuantity());

            products.putIfAbsent(id, pr);
        }

        for (String id : quantities.keySet()) {
            Product pr = products.get(id);
            int quantity = quantities.get(id);
            double lineTotal = pr.getUnitPrice() * quantity;

            String aProduct = String.format(
                    "%-7s %-18.18s (x%d) £%.2f%n",
                    id,
                    pr.getProductDescription(),
                    quantity,
                    lineTotal
            );

            sb.append(aProduct);
            totalPrice += lineTotal;
        }

        String lineSeparator = "-".repeat(44) + "\n";
        String total = String.format(" %-35s £%7.2f\n", "Total", totalPrice);

        sb.append(lineSeparator);
        sb.append(total);
        return sb.toString();
    }
}
