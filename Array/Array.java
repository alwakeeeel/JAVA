
package Array;

import java.util.Scanner;

public class Array {
    public static void main(String[] args) {

        // array
        /*
         * 1. Asks the user to enter 10 integers.
         * 2. Stores them in an array.
         * 3. Prints all the elements.
         */

        int c=10;
        Scanner scanner=new Scanner(System.in);

        int[] array=new int[c];

        for (int i=0;i<c;i++) {
            array[i] = scanner.nextInt();
        }

        for (int i=0; i<c ; i++) {

            System.out.println(array[i]);
        
        }

        scanner.close();
    }
}