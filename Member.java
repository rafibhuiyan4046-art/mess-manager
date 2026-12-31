public class Member {
    String name;
    double meals;
    double expense;

    Member(String name) {
        this.name = name;
    }

    double balance(double mealRate) {
        return expense - (meals * mealRate);
    }
}