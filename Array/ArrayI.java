//package ;

import java.util.Scanner;

public class Array{
    public static void main(String[] args) {
        
        int c=10,even=0,odd=0;
        int[] array=new int[c];

        Scanner scanner=new Scanner(System.in);

        for (int i=0; i<c ; i++) {
            System.out.println("enter 10 numbers"+(i+1));
            array[i]=scanner.nextInt();
        }

        for(int i=0;i<c;i++){
            System.out.println(array[i]);
            if (array[i]%2==0) {
                even++;
            }else{
                odd++;
            }
        }

        System.out.println(even);
        System.out.println(odd);

    }
}