package com.shopping.model;

public class CartItem {
    private int cartId;
    private int userId;
    private int productId;
    private String productName;
    private double price;
    private int quantity;

    public CartItem() {}

    public CartItem(int cartId, int userId, int productId,
                    String productName, double price, int quantity) {
        this.cartId      = cartId;
        this.userId      = userId;
        this.productId   = productId;
        this.productName = productName;
        this.price       = price;
        this.quantity    = quantity;
    }

    public int getCartId()
    {
    	return cartId;
    }
    public void setCartId(int id)
    {
    	this.cartId = id;
    }

    public int getUserId()
    {
    	return userId; 
    }
    public void setUserId(int id)  
    {
    	this.userId = id; 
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

    public double getPrice()   
    {
    	return price; 
   	}
    public void setPrice(double p)
    {
    	this.price = p;
    }
    public int getQuantity()  
    {
    	return quantity;
   	}
    public void setQuantity(int q)
    {
    	this.quantity = q;
   	}

    public double getSubtotal() 
    {
    	return price * quantity;
    }

    @Override
    public String toString() {
        return String.format("CartID:%-4d | %-30s | Price: Rs.%-9.2f | Qty: %-3d | Subtotal: Rs.%.2f",
                cartId, productName, price, quantity, getSubtotal());
    }
}
