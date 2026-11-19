package ru.edu.pr04;
import java.util.*;
public class Order {
    private final Employee employee; private final List<OrderItem> items=new ArrayList<>(); private OrderStatus status=OrderStatus.DRAFT;
    public Order(Employee employee) { this.employee=Objects.requireNonNull(employee); }
    public void addProduct(Product product,int quantity) {
		/* TODO 5  объединить повтор */ 
		if (this.status == OrderStatus.CONFIRMED) {
			throw new IllegalStateException("order is confirmed");
		}
		if (product == null) {
			throw new IllegalStateException("product can't be null");
		}
		/*
		if (OrderService.addDuplicateCheck(this, product.getId())) {
			throw new IllegalStateException("product "+ product.getName() +" already exist in order");
		}
		*/
		if (OrderService.checkConfirmStatus(this)) {
			throw new IllegalStateException("can't add product to confirmed order");
		}
		
		this.items.add(new OrderItem(product, quantity));
	}
    public void removeProduct(String productId) { 
		/* TODO 6 */ 
		this.items.removeIf(item -> item.getProduct().getId().equals(productId));
	}
    public double total() {
		/* TODO 7 */ 
		double sum = 0;
		for (OrderItem  item : this.getItems()) {
			sum+=item.getLineTotal();
		}
		return sum;
		//return 0.0; 
	}
    public void confirm() {
		/* TODO 8 */ 
		this.status = OrderStatus.CONFIRMED;
	}
    public List<OrderItem> getItems() { return List.copyOf(items); }
    public OrderStatus getStatus() { return status; }
	
	public String addConfrimStatus(Order order) {
		if (this.getStatus() == OrderStatus.DRAFT) {
			return "черновик";
		}
		else if (this.getStatus() == OrderStatus.DRAFT) {
			return "подтверждён";
		}
		return null;
	}
}
