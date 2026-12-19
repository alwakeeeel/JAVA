public class Car{

    /*attribute of the class */
    String make="Ford";
    String model="Mustang";
    int year=2025;
    double price=58000.99;
    boolean isRunning=false;

    void Start(){
        System.out.println("You start the engine!");
        isRunning=true;
    }

    void Stop(){
        System.out.println("You stopped the engine!");
        isRunning=false;
    }

    void drive(){
        System.out.println("You drive the "+model);
    }

    void brake(){
        System.out.println("Your brake the "+model);
    }
}
