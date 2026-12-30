package railway.customer;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import railway.model.Customer;
import railway.model.PassengerType;
import railway.model.RailCard;

import static org.junit.jupiter.api.Assertions.assertAll;
import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertThrows;

/** Lab 5: customer profiles (FR12). */
class CustomerServiceTest {

    private CustomerService customerService;

    @BeforeEach
    void setUp() {
        customerService = new CustomerService();
    }

    @Test
    @DisplayName("C1 add a customer -> it can be viewed")
    void givenValidData_whenAddingCustomer_thenItCanBeViewed() {
        // When
        Customer added = customerService.addCustomer("Ivan", "ivan@mail.bg", 30, PassengerType.ADULT, RailCard.NONE);
        // Then
        Customer viewed = customerService.getCustomer(added.id());
        assertAll(
                () -> assertEquals("C-1", viewed.id()),
                () -> assertEquals("Ivan", viewed.name()),
                () -> assertEquals(30, viewed.age()));
    }

    @Test
    @DisplayName("C2 edit a customer -> new data, same id")
    void givenCustomer_whenEditing_thenDataIsChanged() {
        // Given
        Customer ivan = customerService.addCustomer("Ivan", "ivan@mail.bg", 30, PassengerType.ADULT, RailCard.NONE);
        // When
        customerService.editCustomer(ivan.id(), "Ivan Petrov", "ivan@mail.bg", 30, PassengerType.STUDENT, RailCard.NONE);
        // Then
        Customer edited = customerService.getCustomer("C-1");
        assertAll(
                () -> assertEquals("Ivan Petrov", edited.name()),
                () -> assertEquals(PassengerType.STUDENT, edited.passengerType()));
    }

    @Test
    @DisplayName("C3 email without @ -> error")
    void givenInvalidEmail_whenAddingCustomer_thenError() {
        IllegalArgumentException error = assertThrows(IllegalArgumentException.class,
                () -> customerService.addCustomer("Ivan", "ivan.mail.bg", 30, PassengerType.ADULT, RailCard.NONE));
        assertEquals("Invalid email: ivan.mail.bg", error.getMessage());
    }
}
