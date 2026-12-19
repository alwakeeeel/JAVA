public class Objects {
    public static void main(String[] args){
        /*just like scanner and random */
        Car car =new Car();//an object of the class car.

        System.out.println(car.isRunning);
        car.Start();
        System.out.println(car.isRunning);
        car.Stop();
        System.out.println(car.isRunning);
        
    }
}
