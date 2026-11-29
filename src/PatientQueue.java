import java.util.ArrayList;

/**
 * PatientQueue - the queue of patients for one session.
 *
 * Patients are held in an ArrayList, which grows as needed, so there is
 * no fixed limit and no gaps to manage. Positions are counted from 1
 * when shown to the user.
 */
public class PatientQueue {

    private final ArrayList<Patient> patients = new ArrayList<Patient>();

    public int size() {
        return patients.size();
    }

    public boolean isEmpty() {
        return patients.isEmpty();
    }

    /**
     * Checks whether a position (counting from 1) refers to a real,
     * currently filled patient. Every method that takes a position
     * uses this one rule, so nothing reads or removes outside the list.
     */
    public boolean isValidPosition(int displayedPosition) {
        int index = displayedPosition - 1;
        return index >= 0 && index < patients.size();
    }

    /**
     * Adds a patient at the end of the queue.
     *
     * @return the position (from 1) the patient was added at
     */
    public int add(Patient patient) {
        patients.add(patient);
        return patients.size();
    }

    /** Returns the patient at a position (from 1), or null if there is none. */
    public Patient getAt(int displayedPosition) {
        if (!isValidPosition(displayedPosition)) {
            return null;
        }
        return patients.get(displayedPosition - 1);
    }

    /**
     * Removes the patient at a position (from 1). The list closes the
     * gap itself, so every later patient moves up by one.
     *
     * @return the removed patient, or null if the position was invalid
     */
    public Patient removeAt(int displayedPosition) {
        if (!isValidPosition(displayedPosition)) {
            return null;
        }
        return patients.remove(displayedPosition - 1);
    }

    /**
     * Replaces the whole queue with the given patients, in order. Used
     * after a successful load, so the queue is only ever changed once
     * the whole file has been read and checked.
     */
    public void replaceWith(ArrayList<Patient> newPatients) {
        patients.clear();
        patients.addAll(newPatients);
    }

    /**
     * Finds every patient whose name contains the given text (not case
     * sensitive).
     *
     * @return the matching positions (counting from 1), in queue order;
     *         an empty array if nothing matched
     */
    public int[] searchByName(String text) {
        String search = text.toLowerCase();
        ArrayList<Integer> found = new ArrayList<Integer>();

        for (int i = 0; i < patients.size(); i++) {
            if (patients.get(i).getName().toLowerCase().contains(search)) {
                found.add(i + 1);
            }
        }

        int[] result = new int[found.size()];
        for (int i = 0; i < result.length; i++) {
            result[i] = found.get(i);
        }
        return result;
    }
}
