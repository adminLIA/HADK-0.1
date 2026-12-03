// CArtAgO artifact of carPark (EnvironmentApplication) of the example common to
// the profiles: written by hand, generated only once by the IDK.
package tools;

import cartago.*;

public class CarPark extends Artifact {

    /** The spots: true when taken. */
    private boolean[] taken;

    void init() {
        taken = new boolean[2];
    }

    /** Reserves a free spot: its number (1, 2...), or 0 if the car park is full. */
    @OPERATION
    void reserve(OpFeedbackParam<Integer> result) {
        for (int i = 0; i < taken.length; i++)
            if (!taken[i]) {
                taken[i] = true;
                result.set(i + 1);
                return;
            }
        result.set(0);
    }

    /** Frees a spot and tells the agents that perceive the car park with the signal spotFreed. */
    @OPERATION
    void release(int number) {
        taken[number - 1] = false;
        signal("spotFreed", number);
    }
}
