import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.Scanner;

public class Main {
    static Scanner input = new Scanner(System.in);
    static ArrayList<Member> members = new ArrayList<>();
    static final Path DATA_FILE = Path.of("members.txt");

    public static void main(String[] args) {
        loadData();
        while (true) {
            System.out.println("\n===== Mess Manager =====");
            System.out.println("1. Add member");
            System.out.println("2. Add meals");
            System.out.println("3. Add grocery expense");
            System.out.println("4. Show report");
            System.out.println("5. Start new month");
            System.out.println("0. Exit");
            String choice = readText("Enter your choice: ");

            if (choice.equals("0")) {
                System.out.println("Goodbye!");
                break;
            } else if (choice.equals("1")) {
                addMember();
            } else if (choice.equals("2")) {
                Member m = selectMember();
                if (m != null) {
                    m.meals += readAmount("Number of meals: ");
                    System.out.println("Meals added.");
                }
            } else if (choice.equals("3")) {
                Member m = selectMember();
                if (m != null) {
                    m.expense += readAmount("Expense amount: ");
                    System.out.println("Expense added.");
                }
            } else if (choice.equals("4")) {
                showReport();
            } else if (choice.equals("5")) {
                startNewMonth();
            } else {
                System.out.println("Invalid choice.");
            }
            saveData();
        }
    }

    static String readText(String message) {
        System.out.print(message);
        if (!input.hasNextLine()) {
            System.exit(0);
        }
        return input.nextLine().trim();
    }

    static double readAmount(String message) {
        while (true) {
            try {
                double value = Double.parseDouble(readText(message));
                if (value >= 0 && Double.isFinite(value)) {
                    return value;
                }
            } catch (NumberFormatException e) {
                // Not a number, so ask again
            }
            System.out.println("Please enter a positive number.");
        }
    }

    static void addMember() {
        String name = readText("Member name: ");
        if (name.isEmpty() || name.contains(",")) {
            System.out.println("Name cannot be empty or contain a comma.");
            return;
        }
        for (Member m : members) {
            if (m.name.equalsIgnoreCase(name)) {
                System.out.println("This member already exists.");
                return;
            }
        }
        members.add(new Member(name));
        System.out.println("Member added.");
    }

    static Member selectMember() {
        if (members.isEmpty()) {
            System.out.println("Please add a member first.");
            return null;
        }
        for (int i = 0; i < members.size(); i++) {
            System.out.println((i + 1) + ". " + members.get(i).name);
        }
        String choice = readText("Member number: ");
        for (int i = 0; i < members.size(); i++) {
            if (choice.equals(String.valueOf(i + 1))) {
                return members.get(i);
            }
        }
        System.out.println("Member not found.");
        return null;
    }

    static void showReport() {
        double totalMeals = 0;
        double totalExpense = 0;
        for (Member m : members) {
            totalMeals += m.meals;
            totalExpense += m.expense;
        }
        if (totalMeals == 0) {
            System.out.println("No meals recorded yet.");
            return;
        }
        double mealRate = totalExpense / totalMeals;
        System.out.printf("Total meals: %.2f%n", totalMeals);
        System.out.printf("Total expense: %.2f%n", totalExpense);
        System.out.printf("Meal rate: %.2f%n", mealRate);
        for (Member m : members) {
            double balance = m.balance(mealRate);
            if (Math.abs(balance) < 0.005) {
                System.out.println(m.name + " is settled.");
            } else if (balance > 0) {
                System.out.printf("%s will receive %.2f%n", m.name, balance);
            } else {
                System.out.printf("%s has to pay %.2f%n", m.name, -balance);
            }
        }
    }

    static void startNewMonth() {
        String answer = readText("This will erase all meals and expenses. Are you sure? (yes/no): ");
        if (!answer.equalsIgnoreCase("yes")) {
            System.out.println("Cancelled.");
            return;
        }
        for (Member m : members) {
            m.meals = 0;
            m.expense = 0;
        }
        System.out.println("New month started.");
    }

    static void saveData() {
        ArrayList<String> lines = new ArrayList<>();
        for (Member m : members) {
            lines.add(m.name + "," + m.meals + "," + m.expense);
        }
        try {
            Files.write(DATA_FILE, lines);
        } catch (IOException e) {
            System.out.println("Could not save data.");
        }
    }

    static void loadData() {
        if (!Files.exists(DATA_FILE)) {
            return;
        }
        try {
            for (String line : Files.readAllLines(DATA_FILE)) {
                try {
                    String[] parts = line.split(",");
                    Member m = new Member(parts[0]);
                    m.meals = Double.parseDouble(parts[1]);
                    m.expense = Double.parseDouble(parts[2]);
                    members.add(m);
                } catch (ArrayIndexOutOfBoundsException | NumberFormatException e) {
                    // Keep a copy of the file, because the next save drops the bad line
                    Files.copy(DATA_FILE, Path.of("members-backup.txt"), StandardCopyOption.REPLACE_EXISTING);
                    System.out.println("Skipped a damaged line. A copy is in members-backup.txt");
                }
            }
        } catch (IOException e) {
            System.out.println("Could not load data.");
        }
    }
}