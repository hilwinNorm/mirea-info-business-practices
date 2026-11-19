package ru.edu.pr04;
public class OrderItem {
    private final Product product; private int quantity;
    public OrderItem(Product product,int quantity) {
		if (product == null) {
			throw new IllegalArgumentException("product can't be null");
		}
		this.product=product; 
		
		setQuantity(quantity);
	}
    private void setQuantity(int quantity) {
		/* TODO 2 */ 
		if (quantity < 1 || quantity > 100) {
			throw new IllegalArgumentException("quantity must be in [0, 100] range");
		}
		this.quantity=quantity; 
	}
    public void increase(int delta) {
		/* TODO 3 */ 
		if (delta <= 0) {
			throw new IllegalArgumentException("delta "+ delta +" must be 1 or greater");
		}
		setQuantity(this.quantity + delta);
	}
    public Product getProduct() { return product; }
	public int getQuantity() { return quantity; }
    public double getLineTotal() {
		/* TODO 4 */ 
		return product.getPrice() * quantity;
		//return 0.0; 
	}
}
