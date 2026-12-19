
public class Var{
    public static void main(String[] args) {

        System.out.println(add(1,2,3,4));
    }
    static double average(double... numbers){
        double sum=0;

        for (double number:numbers) {
            sum+=number;
        }

        
    }
}