public class Octagon {
    private double innerRadius;
    public Octagon(double innerRadius) { setInnerRadius(innerRadius); }
    public double getInnerRadius() { return innerRadius; }
    public void setInnerRadius(double r) {
        if (!Double.isFinite(r) || r <= 0) throw new IllegalArgumentException("Радиус должен быть положительным");
        innerRadius = r;
    }
    public double calculatePerimeter() { return 16 * innerRadius * Math.tan(Math.PI / 8); }
    public double calculateArea() { return calculatePerimeter() * innerRadius / 2; }
    public static void main(String[] args) {
        Octagon o = new Octagon(5);
        System.out.printf(java.util.Locale.US, "Радиус: %.2f%nПлощадь: %.6f%nПериметр: %.6f%n",
                o.getInnerRadius(), o.calculateArea(), o.calculatePerimeter());
    }
}
