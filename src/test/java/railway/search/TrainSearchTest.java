package railway.search;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Tag;
import org.junit.jupiter.api.Test;
import railway.model.Train;

import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static railway.TestData.PLOVDIV_0600;
import static railway.TestData.PLOVDIV_0800;
import static railway.TestData.VARNA_0900;

/**
 * Lab 3 + 4: white-box tests of {@link TrainSearch#search}. All searches are for Plovdiv after 07:00.
 * Decision: A = destination matches && B = departure >= time. Tags = coverage set (SC, DC, CC).
 */
class TrainSearchTest {

    private final TrainSearch trainSearch = new TrainSearch();

    @Test
    @Tag("SC")
    @DisplayName("T1 [SC] one matching train is found")
    void givenOneMatchingTrain_whenSearching_thenItIsFound() {
        // Given
        List<Train> trains = List.of(PLOVDIV_0800);
        // When
        List<Train> result = trainSearch.search(trains, "Plovdiv", 700);
        // Then
        assertEquals(List.of(PLOVDIV_0800), result);
    }

    @Test
    @Tag("DC")
    @DisplayName("T2 [DC] a train to another city is skipped")
    void givenTrainToAnotherCity_whenSearching_thenItIsSkipped() {
        // Given
        List<Train> trains = List.of(PLOVDIV_0800, VARNA_0900);
        // When
        List<Train> result = trainSearch.search(trains, "Plovdiv", 700);
        // Then
        assertEquals(List.of(PLOVDIV_0800), result);
    }

    @Test
    @Tag("CC")
    @DisplayName("T3 [CC] wrong city (A=F) and too early (B=F) are skipped")
    void givenWrongCityAndTooEarlyTrain_whenSearching_thenBothAreSkipped() {
        // Given
        List<Train> trains = List.of(PLOVDIV_0800, VARNA_0900, PLOVDIV_0600);
        // When
        List<Train> result = trainSearch.search(trains, "Plovdiv", 700);
        // Then
        assertEquals(List.of(PLOVDIV_0800), result);
    }
}
