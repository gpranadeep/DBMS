import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.File;
import java.io.FileReader;
import java.io.FileWriter;
import java.io.IOException;
import java.util.ArrayList;
import java.util.Scanner;

class Cust {
    int accNo;
    String name;
    String type;
    double bal;

    Cust(int accNo, String name, String type, double bal) {
        this.accNo = accNo;
        this.name = name;
        this.type = type;
        this.bal = bal;
    }

    void display() {
        System.out.println("-----------------------");
        System.out.println("Account No: " + accNo);
        System.out.println("Name: " + name);
        System.out.println("Type: " + type);
        System.out.println("Balance: " + bal);
        System.out.println("-----------------------");
    }
}

class Csv {
    File file = new File("custs1.csv");
    File main = new File("custs_main.csv");
    ArrayList<Cust> custs = new ArrayList<>();

    void initFile() throws IOException {
        if (file.createNewFile()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(file, true))) {
                bw.write("Account_No,Name,Type,Balance\n");
            }
            System.out.println("File created: " + file.getName());
        }
        if (main.createNewFile()) {
            try (BufferedWriter bw = new BufferedWriter(new FileWriter(main, true))) {
                bw.write("Account_No,Name,Type,Balance\n");
            }
            System.out.println("File created: " + main.getName());
        }
    }

    void load() throws IOException {
        custs.clear();
        try (BufferedReader br = new BufferedReader(new FileReader(file))) {
            String line;
            br.readLine();
            while ((line = br.readLine()) != null) {
                String[] data = line.split(",");
                int accNo = Integer.parseInt(data[0]);
                String name = data[1];
                String type = data[2];
                double bal = Double.parseDouble(data[3]);
                custs.add(new Cust(accNo, name, type, bal));
            }
        }
    }

    void save() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(file))) {
            bw.write("Account_No,Name,Type,Balance\n");
            for (Cust c : custs) {
                bw.write(c.accNo + "," + c.name + "," + c.type + "," + c.bal + "\n");
            }
        }
    }

    void saveMain() throws IOException {
        try (BufferedWriter bw = new BufferedWriter(new FileWriter(main))) {
            bw.write("Account_No,Name,Type,Balance\n");
            for (Cust c : custs) {
                bw.write(c.accNo + "," + c.name + "," + c.type + "," + c.bal + "\n");
            }
        }
    }
}

public class Bank {
    Scanner sc = new Scanner(System.in);
    Csv csv = new Csv();

    void add() throws IOException {
        csv.load();
        System.out.print("Enter account number: ");
        int accNo = sc.nextInt();
        sc.nextLine();
        for (Cust c : csv.custs) {
            if (c.accNo == accNo) {
                System.out.println("Account number already exists!\nTry again.");
                return;
            }
        }
        System.out.print("Enter name: ");
        String name = sc.nextLine();
        System.out.print("Enter account type: ");
        String type = sc.nextLine();
        System.out.print("Enter balance: ");
        double bal = sc.nextDouble();
        csv.custs.add(new Cust(accNo, name, type, bal));
        csv.save();
        System.out.println("Account added successfully!");
    }

    void search(int accNo) throws IOException {
        csv.load();
        for (Cust c : csv.custs) {
            if (c.accNo == accNo) {
                c.display();
                return;
            }
        }
        System.out.println("Account not found.");
    }

    void delete(int accNo) throws IOException {
        csv.load();
        for (int i = 0; i < csv.custs.size(); i++) {
            if (csv.custs.get(i).accNo == accNo) {
                if (csv.custs.get(i).bal < 0) {
                    System.out.println("Cannot delete account with negative balance.");
                    return;
                }
                if (csv.custs.get(i).bal > 0) {
                    System.out.println("Cannot delete,Kindly withdraw the amount.");
                    return;
                }
                csv.custs.remove(i);
                csv.save();
                System.out.println("Account deleted successfully!");
                return;
            }
        }
        System.out.println("Account not found.");
    }

    void updateBal() {
        System.out.print("Enter account number to update balance: ");
        int accNo = sc.nextInt();
        System.out.println("1. Deposit\n2. Withdraw");
        System.out.print("Choose an option: ");
        int choice = sc.nextInt();
        System.out.print("Enter amount: ");
        double amount = sc.nextDouble();

        for (Cust c : csv.custs) {
            if (c.accNo == accNo) {
                if (choice == 1) {
                    c.bal += amount;
                    System.out.println("Amount deposited successfully!");
                } else if (choice == 2) {
                    if (c.bal >= amount) {
                        c.bal -= amount;
                        System.out.println("Amount withdrawn successfully!");
                    } else {
                        System.out.println("Insufficient balance.");
                    }
                } else {
                    System.out.println("Invalid choice.");
                }
                try {
                    csv.save();
                } catch (IOException e) {
                    e.printStackTrace();
                }
                return;
            }
        }
        System.out.println("Account not found.");
    }

    void lowBal() throws IOException {
        csv.load();
        boolean found = false;
        for (Cust c : csv.custs) {
            if (c.bal < 5000) {
                double penalty = 150;
                c.display();
                c.bal -= penalty;
                System.out.println("Penalty of " + penalty + " applied to account " + c.accNo + " New balance: " + c.bal);
                found = true;
            }
        }
        if (!found) {
            System.out.println("No accounts with balance less than 5000.");
        }
        else {
            csv.save();
        }
    }

    void creditInterest() throws IOException {
        csv.load();
        for (Cust c : csv.custs) {
            if (c.type.equalsIgnoreCase("savings")) {
                double interest = c.bal * 0.03;
                c.bal += interest;
                System.out.println("Interest of " + interest + " credited to account " + c.accNo);
            }
        }
        csv.save();
    }

    void displayAll() throws IOException {
        csv.load();
        if (csv.custs.isEmpty()) {
            System.out.println("No records found.");
            return;
        }
        System.out.println("Account No\tName\t      Type\t Balance");
        for (Cust c : csv.custs) {
            System.out.println(c.accNo + "      \t" + c.name + "\t      " + c.type + "\t " + c.bal);
        }
    }

    public static void main(String[] args) {
        Bank bank = new Bank();
        try {
            bank.csv.initFile();
            while (true) {
                System.out.println(
                        "\n1. Add Account\n2. View All Accounts\n3. Search Account\n4. Update Balance\n5. Delete Account\n6. List Accounts with Low Balance\n7. Apply Penalty\n8. Credit Interest\n9. Exit");
                System.out.print("Choose an option: ");
                int choice = bank.sc.nextInt();

                switch (choice) {
                    case 1:
                        bank.add();
                        break;
                    case 2:
                        bank.displayAll();
                        break;
                    case 3:
                        System.out.print("Enter account number to search: ");
                        int accNo = bank.sc.nextInt();
                        bank.search(accNo);
                        break;
                    case 4:
                        bank.updateBal();
                        break;
                    case 5:
                        System.out.print("Enter account number to delete: ");
                        int deleteAccNo = bank.sc.nextInt();
                        bank.delete(deleteAccNo);
                        break;
                    case 6:
                        bank.lowBal();
                        break;
                    case 7:
                        bank.penalty();
                        break;
                    case 8:
                        bank.creditInterest();
                        break;
                    case 9:
                        System.out.println("Are you sure to save all changes in main file? (yes/no)");
                        String confirm = bank.sc.next();
                        if (confirm.equalsIgnoreCase("yes")) {
                            bank.csv.saveMain();
                            System.out.println("Changes saved in main file. Exiting...");
                            return;
                        }
                        System.out.println("Cannot exit without saving changes in main file !!");
                        break;
                    default:
                        System.out.println("Invalid choice.");
                }
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }
}
