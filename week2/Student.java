import java.time.LocalDateTime;
import java.time.Period;

public class Student {
    private String name;
    private LocalDateTime birthDate;
    private String group;
    private int studentId;
    private double averageScore;
    public Student(String name, LocalDateTime birthDate, String group, int studentId, double averageScore) {
        setName(name); setBirthDate(birthDate); setGroup(group);
        setStudentId(studentId); setAverageScore(averageScore);
    }
    public String getName() { return name; }
    public void setName(String name) { this.name = name; }
    public LocalDateTime getBirthDate() { return birthDate; }
    public void setBirthDate(LocalDateTime date) {
        if (date == null || date.isAfter(LocalDateTime.now())) throw new IllegalArgumentException("Некорректная дата");
        birthDate = date;
    }
    public String getGroup() { return group; }
    public void setGroup(String group) { this.group = group; }
    public int getStudentId() { return studentId; }
    public void setStudentId(int id) { studentId = id; }
    public double getAverageScore() { return averageScore; }
    public void setAverageScore(double score) { averageScore = score; }
    public int getAge() { return Period.between(birthDate.toLocalDate(), LocalDateTime.now().toLocalDate()).getYears(); }
    public boolean isExcellentStudent() { return averageScore >= 4.8; }
    @Override public String toString() {
        return name + ", дата рождения: " + birthDate + ", группа: " + group
                + "\nКод: " + studentId + ", балл: " + averageScore + ", возраст: " + getAge()
                + ", отличник: " + isExcellentStudent();
    }
    public static void main(String[] args) {
        Student a = new Student("Анна", LocalDateTime.of(2006, 5, 15, 10, 0), "ИС-1", 101, 4.8);
        Student b = new Student("Иван", LocalDateTime.of(2007, 12, 20, 9, 0), "ИС-1", 102, 4.7);
        System.out.println(a); System.out.println(b);
    }
}
