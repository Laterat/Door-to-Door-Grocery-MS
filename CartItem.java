package Project;

public class CartItem {
    public int itemID;
    public String itemName;
    public int quantity;
    public double unitPrice;

    public CartItem(int itemID, String itemName, int qty, double price) {
        this.itemID = itemID;
        this.itemName = itemName;
        this.quantity = qty;
        this.unitPrice = price;
    }

    public double getTotalPrice() {
        return unitPrice * quantity;
    }
}
