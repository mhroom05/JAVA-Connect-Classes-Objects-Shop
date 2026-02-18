package model;

import main.Payable;

public class Client extends Person implements Payable {

    private int memberId;
    private Amount balance;

    public static final int MEMBER_ID = 456;
    public static final double BALANCE = 50.00;

    public Client(String name) {
        super(name);
        this.memberId = MEMBER_ID;
        this.balance = new Amount(BALANCE);
    }

    @Override
    public boolean pay(Amount amount) {
        // restar del saldo
        balance.setValue(balance.getValue() - amount.getValue());
        // true si queda saldo positivo (o 0), false si queda negativo
        return balance.getValue() >= 0;
    }

    public int getMemberId() { return memberId; }
    public Amount getBalance() { return balance; }
}

