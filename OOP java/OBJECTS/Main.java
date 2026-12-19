public class Main {
    public static void main(String[] args) {

        Dog dog = new Dog();
        dog.name = "Max";
        dog.breed = "watermelon";
        dog.age = 11;
        System.out.println(dog.name);
        System.out.println(dog.breed);
        System.out.println(dog.age);

        Dog dogI = new Dog();
        dogI.name = "Budddy";
        dogI.breed = "MELON";
        dogI.age = 6;
        System.out.println(dogI.name);
        System.out.println(dogI.breed);
        System.out.println(dogI.age);

        dog.bark();
        dog.eat();

        dogI.bark();
        dogI.eat();

    }
}