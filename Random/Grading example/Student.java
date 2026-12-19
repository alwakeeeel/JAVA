
package students;

public class Student {

    String name;
    int age;
    int grade;

    public Student(String name, int age, int grade) {
        this.name = name;
        this.age = age;
        this.grade = grade;
    }

    public void displayInfo() {
        System.out.println(this.name);
        System.out.println(this.age);
        System.out.println(this.grade);
    }

    public boolean isPassed() {
        if (grade >= 50) {
            return true;
        } else {
            return false;
        }
    }

    public void introduce(String message) {
        System.out.println(name + ":" + message);
    }

}