class User {
    int id;
    String name;
    public User(int id, String name) { 
        this.id = id; 
        this.name = name; 
    }
}

class Product {
    int id;
    String name;
    double price;
    String imagePath; 

    public Product(int id, String name, double price, String imagePath) {
        this.id = id; 
        this.name = name; 
        this.price = price;
        this.imagePath = imagePath;
    }
}

class CartItem {
    Product product;
    int quantity;
    public CartItem(Product product, int quantity) {
        this.product = product; 
        this.quantity = quantity;
    }
}