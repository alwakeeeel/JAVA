
//package Guess;

import java.util.Random;
import java.util.Scanner;

public class Guess {
    public static void main(String[] args){

        Random random=new Random();
        Scanner scanner=new Scanner(System.in);
        int min=1;
        int max=100;
        int guess, attempts=0,randomNum=random.nextInt(min,max+1);


        System.out.println("Number guessing game!");
        System.out.printf("Guess a number from %d-%d:\n",min,max);
        
        do { 

            System.out.print("Enter a guess: ");
            guess=scanner.nextInt();
            attempts++;

            if (guess<randomNum) {
                System.out.println("Too low! Try again");
            }else if(guess>randomNum){
                System.out.println("Too high! Try again");
            }else{
                System.out.println("You have won!");
                System.out.println("#Number of attempts: "+attempts);
            }


        } while (guess !=randomNum);
        
            scanner.close();
    }
}
