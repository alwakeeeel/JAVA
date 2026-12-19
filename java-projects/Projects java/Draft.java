import java.util.Scanner;
public class Draft{
    //shopping cart
    public static void main(String[] args){
        String item;
        double price;
        int quantity;
        double total;
        char currency='$';

        Scanner scanner=new Scanner(System.in);

    System.out.print("What item do u want? ");
    item=scanner.nextLine();//for strings
    System.out.println(item);

    System.out.print("HOW MANY do u want? ");
    quantity=scanner.nextInt();//for integers
    System.out.println(quantity);

    System.out.print("Price? ");
    price=scanner.nextDouble();//for double
    System.out.println(price);

    total=price*quantity;
    System.out.println(total+currency);
    scanner.close();

    }
}