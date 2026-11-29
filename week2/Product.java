public class Product {
    private String name;
    private double price;
    public Product() { this("Без названия", 0); }
    public Product(String name, double price) { this.name = name; setPrice(price); }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public double getPrice() { return price; }
    public void setPrice(double price) {
        if (!Double.isFinite(price) || price < 0) throw new IllegalArgumentException("Некорректная цена");
        this.price = price;
    }
    public static void main(String[] args) {
        Product a = new Product();
        a.setName("Тетрадь"); a.setPrice(80);
        Product b = new Product("Ручка", 45);
        System.out.println(a.getName() + ": " + a.getPrice());
        System.out.println(b.getName() + ": " + b.getPrice());
    }
}
