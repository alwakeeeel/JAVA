import java.util.Scanner;

public class Domino_piling{
    public static void main(String[] args){
        
        //codeforces task 1:

        int M , N , squares, DominoCount ;

        Scanner scanner = new Scanner(System.in);

        System.out.println("Welcome to Domino_piling");

        System.out.println("Enter ROWS ");
        M=scanner.nextInt();

        System.out.println("Enter Columns ");
        N=scanner.nextInt();
        
        squares=M*N;

        DominoCount=squares/2;

        System.out.println("DominoCount="+DominoCount);

    }
}