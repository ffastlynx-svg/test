import java.time.LocalDate;
import java.util.*;
// Демонстрационные модели: оригинальные классы преподавателя недоступны.
public class FebruaryOrders {
    static class Customer { final String name; Customer(String name){this.name=name;} }
    static class Product { final double price; Product(double price){this.price=price;} }
    static class Order {
        final LocalDate orderDate; final Customer customer; final List<Product> products;
        Order(LocalDate date,Customer c,List<Product> p){orderDate=date;customer=c;products=p;}
    }
    static double total(List<Order> orders){
        return orders.stream().filter(o->!o.orderDate.isBefore(LocalDate.of(2020,2,1)) && o.orderDate.isBefore(LocalDate.of(2020,3,1)))
                .flatMap(o->o.products.stream()).mapToDouble(p->p.price).sum();
    }
    public static void main(String[] args){
        Customer c=new Customer("Demo");
        List<Order> orders=List.of(new Order(LocalDate.of(2020,1,31),c,List.of(new Product(50))),
            new Order(LocalDate.of(2020,2,1),c,List.of(new Product(100),new Product(250))),
            new Order(LocalDate.of(2020,2,29),c,List.of(new Product(150))),
            new Order(LocalDate.of(2020,3,1),c,List.of(new Product(200))));
        System.out.printf(Locale.US,"Сумма заказов за февраль 2020: %.2f%n",total(orders));
    }
}
