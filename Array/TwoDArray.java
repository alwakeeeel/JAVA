public class TwoDArray {
    public static void main(String[] args) {

        String[] fruits = { "apple" };
        String[] vegetables = { "potato" };
        String[] meats = { "beef" };

        String[][] groceries = { fruits, vegetables, meats };

        for (String[] food : groceries) {
            for (String item : food) {
                System.out.println(item + " ");
            }
        }

    }

}