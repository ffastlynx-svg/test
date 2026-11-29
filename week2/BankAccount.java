public class BankAccount {
    private final String accountNumber;
    private double balance;
    public BankAccount(String accountNumber) { this.accountNumber = accountNumber; }
    public String getAccountNumber() { return accountNumber; }
    public double getBalance() { return balance; }
    public void deposit(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || !Double.isFinite(balance + amount))
            throw new IllegalArgumentException("Некорректная сумма");
        balance += amount;
    }
    public boolean withdraw(double amount) {
        if (!Double.isFinite(amount) || amount <= 0 || amount > balance) return false;
        balance -= amount; return true;
    }
    public static void main(String[] args) {
        BankAccount a = new BankAccount("1001");
        a.deposit(1500);
        System.out.println("Счет " + a.getAccountNumber() + ": " + a.getBalance());
        System.out.println("Снятие 400: " + a.withdraw(400));
        System.out.println("Снятие 2000: " + a.withdraw(2000));
        System.out.println("Баланс: " + a.getBalance());
    }
}
