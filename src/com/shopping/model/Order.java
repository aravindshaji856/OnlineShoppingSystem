package com.shopping.model;
import java.sql.Timestamp;

public class Order {
    private int orderId;
    private int userId;
    private double totalAmount;
    private Timestamp orderDate;
    private String status;

    public Order() {}

    public Order(int orderId, int userId, double totalAmount, Timestamp orderDate, String status) {
        this.orderId     = orderId;
        this.userId      = userId;
        this.totalAmount = totalAmount;
        this.orderDate   = orderDate;
        this.status      = status;
    }

    public int getOrderId()           
    {
    	return orderId; 
    }
    public void setOrderId(int id)
    {
    	this.orderId = id;
    }

    public int getUserId()  
    {
    	return userId; 
    }
    public void setUserId(int id)
    {
    	this.userId = id;
    }

    public double getTotalAmount()  
    {
    	return totalAmount;
    }
    public void setTotalAmount(double t) 
    {
    	this.totalAmount = t;
    }

    public Timestamp getOrderDate()  
    {
    	return orderDate; 
    }
    public void setOrderDate(Timestamp t)
    {
    	this.orderDate = t;
    }

    public String getStatus() 
    {
    	return status; 
    }
    public void setStatus(String s)
    {
    	this.status = s;
    }

    @Override
    public String toString() {
        return String.format("OrderID:%-5d | Date: %-22s | Amount: Rs.%-10.2f | Status: %s",
                orderId, orderDate, totalAmount, status);
    }
}
