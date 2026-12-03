/*
    Car park of the example common to the profiles (IAF implementation of the
    application CarPark): written by hand, generated only once by the IAF.
*/
package ingenias.jade.components;

import ingenias.jade.exception.*;
import ingenias.jade.mental.*;

public class CarParkAppImp extends CarParkApp {

    /** The spots: true when taken. */
    private final boolean[] taken = new boolean[2];

    public CarParkAppImp() {
        super();
    }

    /** Reserves a free spot: its number (1, 2...), or 0 if the car park is full. */
    public synchronized int reserve() {
        for (int i = 0; i < taken.length; i++)
            if (!taken[i]) {
                taken[i] = true;
                return i + 1;
            }
        return 0;
    }

    /** Frees a spot and tells the agents that own the car park (the attendant) with the event SpotFreed. */
    public synchronized void release(int number) {
        taken[number - 1] = false;
        for (ingenias.jade.JADEAgent owner : getMultipleOwners()) {
            SpotFreed event = new SpotFreed();
            event.setnumber(number);
            try {
                owner.getMSM().addMentalEntity(event);
            } catch (Exception e) {
                e.printStackTrace();
            }
        }
    }
}
