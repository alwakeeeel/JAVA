
package main;

import students.Student;

public class Main{
    public static void main(String[] args){
        
        Student student=new Student("Boody", 20,90);

        student.displayInfo();
        boolean result=student.isPassed();
        System.out.println(result);
        student.introduce("Hello!");
    }
}