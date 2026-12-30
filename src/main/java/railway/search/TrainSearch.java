package railway.search;

import railway.model.Train;

import java.util.ArrayList;
import java.util.List;

/** Train search by destination and departure time (FR2). */
public class TrainSearch {

    /** Returns the trains to {@code destination} that leave at {@code time} or later. */
    public List<Train> search(List<Train> trains, String destination, int time) {
        List<Train> results = new ArrayList<>();
        for (Train train : trains) {
            if (train.destination().equals(destination) && train.departure() >= time) {
                results.add(train);
            }
        }
        return results;
    }
}
