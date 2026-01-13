package model;

import java.util.Arrays;

public class Amount {
     private double value;
    private String currency = "euro";

    public Amount(double value) {
        this.value = value;
    }

    public double getValue() {
        return value;
    }

    public String getCurrency() {
        return currency;
    }

    public void setValue(double value) {
        this.value = value;
    }

    public void add(Amount other) {
        this.value += other.value;
    }

    public void multiply(double factor) {
        this.value *= factor;
    }

    @Override
    public String toString() {
        return value + " " + currency;
    }
}
