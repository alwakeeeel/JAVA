import java.util.Scanner;

public class While{
    public static void main(String[] args){

        Scanner scanner=new Scanner(System.in);
        
        String name="";
        if (name.isEmpty()) {
            System.out.print("Enter your name");
            name=scanner.nextLine();
        }
        System.out.println("Hello "+name);

        scanner.close();

    }
}