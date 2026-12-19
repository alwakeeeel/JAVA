package overload_constructor;

public class User {

    String username;
    String email;
    int age;

    User(String username) {
        this.username = username;
        this.email = "not provided";
        this.age = 0;
    }
}