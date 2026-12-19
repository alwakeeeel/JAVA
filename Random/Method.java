public class Method {
    public static void main(String[] args) {
        
        //methods are functions but inside a class.

        //DRY principle.
        String name="boody";
        int age =20;

        happyBirthday(name,age);//method call

    }

    //methods are outside the main method.

    static void happyBirthday(String name, int age){
        System.out.println("Happy birthday to you!");
        System.out.printf("Happy birthday to %S\n",name);
        System.out.printf("You are %d years.",age);//formatted print.
    }
}
