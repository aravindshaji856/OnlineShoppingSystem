package com.shopping.model;

public class Product {
    private int productId;
    private String productName;
    private String description;
    private double price;
    private int qoh;
    private int categoryId;
    private String categoryName;

    public Product() {}

    public Product(int productId, String productName, String description,
                   double price, int qoh, int categoryId, String categoryName) {
        this.productId    = productId;
        this.productName  = productName;
        this.description  = description;
        this.price        = price;
        this.qoh          = qoh;
        this.categoryId   = categoryId;
        this.categoryName = categoryName;
    }

    public int getProductId()  
    {
    	return productId;
    }
    public void setProductId(int id)
    {
    	this.productId = id;
    }

    public String getProductName()         
    {
    	return productName; 
    }
    public void setProductName(String n)   
    {
    	this.productName = n;
    }

    public String getDescription()        
    {
    	return description; 
    }
    public void setDescription(String d)   
    {
    	this.description = d;
    }

    public double getPrice()               
    {
    	return price; 
    }
    public void setPrice(double p)         
    {
    	this.price = p; 
    }

    public int getQoh()                    
    {
    	return qoh; 
    }
    public void setQoh(int q)             
    {
    	this.qoh = q; 
    }

    public int getCategoryId()             
    {
    	return categoryId; 
    }
    public void setCategoryId(int c)       
    {
    	this.categoryId = c; 
    }

    public String getCategoryName()       
    {
    	return categoryName; 
    }
    public void setCategoryName(String c)  
    {
    	this.categoryName = c; 
    }

    @Override
    public String toString() {
        return String.format("ID:%-4d | %-30s | %-15s | Price: Rs.%-9.2f | QOH: %d",
                productId, productName, categoryName, price, qoh);
    }
}
