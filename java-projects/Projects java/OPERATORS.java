public class OPERATORS {
    public static void main(String[] args) {
    //Arthimetic opperators

        int x = 10;
        int y=1;
        int z;

        z=x+y; //same as * and / and % and ++ and --
        System.out.println("The sum of x and y is: "+z);
        //operations order
        // 1. ()
        // 2. *, /, %
        // 3. +, - //from left to right priority.
        //EXample
        double result=3+4*(7-5)/2.0;
        System.out.println(result);
        
    }
}
