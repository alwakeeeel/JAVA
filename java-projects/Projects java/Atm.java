import java.util.Scanner;

public class Atm{
private int balance = 50000;    
public int getBalance() {
    return balance;
}

public boolean deposit(int amount) {
    if (amount <= 0) {
        return false;
    }

    balance += amount;
    return true;
}

public boolean withdraw(int amount) {
    if (amount <= 0 || amount > balance) {
        return false;
    }

    balance -= amount;
    return true;
}

public static void main(String[] args){
    Atm atm = new Atm();
    //Variables

    int deposit;
    int withdraw;
    int exit;

    System.out.println("===== ATM MENU =====");
    System.out.println("1. Check Balance");
    System.out.println("2. Deposit");
    System.out.println("3. Withdraw");
    System.out.println("4. Exit");
    System.out.print("Enter ur choice:");

    Scanner scanner=new Scanner(System.in);//object of scanner.
    int choice=0;//to control the switch.
    
    while(choice!=4){
        
        System.out.println("===== ATM MENU =====");
        System.out.println("1. Check Balance");
        System.out.println("2. Deposit");
        System.out.println("3. Withdraw");
        System.out.println("4. Exit");

            choice=scanner.nextInt();

            switch(choice){
    case 1:
    System.out.println("Your balance is " + atm.getBalance() + " EGP");
    break;

case 2:
    System.out.println("Enter a value:");
    deposit = scanner.nextInt();

    if (atm.deposit(deposit)) {
        System.out.println(
            "Your new balance is " + atm.getBalance() + " EGP"
        );
    } else {
        System.out.println("Invalid amount!");
    }
    break;

case 3:
    System.out.println("Enter a value:");
    withdraw = scanner.nextInt();

    if (atm.withdraw(withdraw)) {
        System.out.println(
            "Your new balance is " + atm.getBalance() + " EGP"
        );
    } else {
        System.out.println("Invalid amount or insufficient balance!");
    }
    break;

case 4:
    System.out.println("Thanks for using Boody Banque!");
    break;

default:
    System.out.println("Error in input!");
}

    }

}
}
