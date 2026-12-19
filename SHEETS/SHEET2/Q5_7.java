public class Q5_7{
    public static void main(String[] args) {

        //Sheet2:

        //Fees:
        double fees=10000;
        int time=1;
        double inc=0.05;
        double total=0;

        for(int i=0 ; i<10 ; i++){
            double incfees = fees*0.05*time;
            total = fees + incfees;
            fees=total;
            System.out.println("Year fees= " + total );
            time=time+1;
        }

        double incfour = fees*fees*0.05*4;
        double feesfour = total+incfour;

        System.out.println("Fees in four years after the 10 years= " + feesfour );
    
    }
}