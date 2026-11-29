class Author {
    private String name;
    private int birthYear;
    public Author(String name, int birthYear) { this.name = name; this.birthYear = birthYear; }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public int getBirthYear() { return birthYear; }
    public void setBirthYear(int year) { birthYear = year; }
}
public class Book {
    private String title;
    private Author author;
    public Book(String title, Author author) { this.title = title; setAuthor(author); }
    public Author getAuthor() { return author; }
    public void setAuthor(Author author) { this.author = author; }
    public void displayInfo() {
        System.out.println(title + " — " + getAuthor().getName() + ", " + getAuthor().getBirthYear());
    }
    public static void main(String[] args) {
        Book book = new Book("Капитанская дочка", new Author("А. С. Пушкин", 1799));
        book.displayInfo();
        book = new Book("Мёртвые души", book.getAuthor());
        book.setAuthor(new Author("Н. В. Гоголь", 1809));
        book.displayInfo();
    }
}
