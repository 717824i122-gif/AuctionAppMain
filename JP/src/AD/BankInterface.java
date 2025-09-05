package AD;

interface Bank {
    void deposit(double amount);
    void withdraw(double amount);
    double getBalance();
}

class SBI implements Bank {
    private double balance = 0;

    @Override
    public void deposit(double amount) {
        balance += amount;
        System.out.println("SBI: Deposited " + amount);
    }

    @Override
    public void withdraw(double amount) {
        if (balance >= (amount + 5)) {
            balance -= (amount + 5); // ₹5 fee
            System.out.println("SBI: Withdrawn " + amount + " (₹5 fee charged)");
        } else {
            System.out.println("SBI: Insufficient balance");
        }
    }

    @Override
    public double getBalance() {
        return balance;
    }
}

class HDFC implements Bank {
    private double balance = 0;

    @Override
    public void deposit(double amount) {
        balance += amount;
        System.out.println("HDFC: Deposited " + amount);
    }

    @Override
    public void withdraw(double amount) {
        if (balance >= (amount + 10)) {
            balance -= (amount + 10); // ₹10 fee
            System.out.println("HDFC: Withdrawn " + amount + " (₹10 fee charged)");
        } else {
            System.out.println("HDFC: Insufficient balance");
        }
    }

    @Override
    public double getBalance() {
        return balance;
    }
}

public class BankInterface {
    public static void main(String[] args) {
        Bank sbi = new SBI();
        Bank hdfc = new HDFC();

        sbi.deposit(1000);
        sbi.withdraw(200);
        System.out.println("SBI Balance: " + sbi.getBalance());

        System.out.println();

        hdfc.deposit(1000);
        hdfc.withdraw(200);
        System.out.println("HDFC Balance: " + hdfc.getBalance());
    }
}

