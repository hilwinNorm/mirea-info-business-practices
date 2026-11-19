package ru.edu.pr04;
public class OrderService { 
	public Order createOrder(Employee e) {
		return new Order(e);
	} 
	public static boolean addDuplicateCheck(Order order, String productid) {
		for (OrderItem item : order.getItems()) {
			if (item.getProduct().getId().equals(productid)) {
				return true;
			}
		}
		return false;
	}
	public static boolean checkConfirmStatus(Order order) {
		if (order.getStatus() == OrderStatus.CONFIRMED) {
			return true;
		}
		return false;
	}
}
