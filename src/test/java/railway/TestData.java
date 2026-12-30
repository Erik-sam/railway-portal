package railway;

import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;
import railway.model.Train;

/** Test data shared by all tests. */
public final class TestData {

    public static final Train PLOVDIV_0600 = new Train("T1", "Plovdiv", 600, 12);
    public static final Train PLOVDIV_0800 = new Train("T2", "Plovdiv", 800, 12);
    public static final Train PLOVDIV_1200 = new Train("T3", "Plovdiv", 1200, 12);
    public static final Train VARNA_0900 = new Train("T4", "Varna", 900, 30);

    /** A train with base fare 100, so the expected prices are easy to calculate. */
    public static Train train100(int departure) {
        return new Train("T100", "Plovdiv", departure, 100);
    }

    public static Customer customer(int age, PassengerType type, RailCard card) {
        return new Customer("C-1", "Test", "test@mail.bg", age, type, card);
    }

    private TestData() {
    }
}
