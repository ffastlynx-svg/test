import java.time.LocalDate;
import java.util.List;
import java.util.Set;
import java.util.Locale;

public class FebruaryOrders {
    public static double total(List<Order> orders) {
        return orders.stream()
                .filter(o -> !o.getOrderDate().isBefore(LocalDate.of(2020, 2, 1))
                        && o.getOrderDate().isBefore(LocalDate.of(2020, 3, 1)))
                .flatMap(o -> o.getProducts().stream())
                .mapToDouble(Product::getPrice)
                .sum();
    }

    private static Product product(long id, double price) {
        Product p = new Product();
        p.setId(id);
        p.setName("Product " + id);
        p.setCategory("Demo");
        p.setPrice(price);
        return p;
    }

    private static Order order(long id, LocalDate date, Customer c, Set<Product> products) {
        Order o = new Order();
        o.setId(id);
        o.setOrderDate(date);
        o.setDeliveryDate(date.plusDays(2));
        o.setStatus("DELIVERED");
        o.setCustomer(c);
        o.setProducts(products);
        return o;
    }

    public static void main(String[] args) {
        Customer c = new Customer();
        c.setId(1L);
        c.setName("Demo");
        c.setTier(1);
        List<Order> orders = List.of(
                order(1, LocalDate.of(2020, 1, 31), c, Set.of(product(1, 50))),
                order(2, LocalDate.of(2020, 2, 1), c, Set.of(product(2, 100), product(3, 250))),
                order(3, LocalDate.of(2020, 2, 29), c, Set.of(product(4, 150))),
                order(4, LocalDate.of(2020, 3, 1), c, Set.of(product(5, 200))));
        System.out.printf(Locale.US, "Сумма заказов за февраль 2020: %.2f%n", total(orders));
    }
}
