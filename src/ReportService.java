import java.util.ArrayList;

/**
 * ReportService - consultation statistics for the daily report.
 *
 * Kept separate from the queue, since a completed patient may later be
 * removed from the queue but should still count in the report. The
 * durations are held in an ArrayList, so no completed consultation is
 * ever dropped.
 */
public class ReportService {

    /** The consultation duration, in seconds, of every patient completed so far. */
    private final ArrayList<Integer> completedDurations = new ArrayList<Integer>();

    /** Records one completed consultation. */
    public void recordCompletion(int seconds) {
        completedDurations.add(seconds);
    }

    /**
     * Replaces every recorded duration with the given ones. Used after a
     * successful load, so loading twice never adds duplicates.
     */
    public void replaceWith(ArrayList<Integer> newDurations) {
        completedDurations.clear();
        completedDurations.addAll(newDurations);
    }

    /** The recorded durations, in seconds, in the order they were completed. */
    public ArrayList<Integer> getDurations() {
        return new ArrayList<Integer>(completedDurations);
    }

    /** How many completed consultations have been recorded. */
    public int getCompletedCount() {
        return completedDurations.size();
    }

    /** True if at least one consultation has been recorded. */
    public boolean hasData() {
        return !completedDurations.isEmpty();
    }

    /** The shortest recorded consultation, in seconds. Call only if hasData(). */
    public int getShortest() {
        int minimum = completedDurations.get(0);
        for (int i = 1; i < completedDurations.size(); i++) {
            if (completedDurations.get(i) < minimum) {
                minimum = completedDurations.get(i);
            }
        }
        return minimum;
    }

    /** The longest recorded consultation, in seconds. Call only if hasData(). */
    public int getLongest() {
        int maximum = completedDurations.get(0);
        for (int i = 1; i < completedDurations.size(); i++) {
            if (completedDurations.get(i) > maximum) {
                maximum = completedDurations.get(i);
            }
        }
        return maximum;
    }

    /** The average recorded consultation, in seconds. Call only if hasData(). */
    public double getAverage() {
        int total = 0;
        for (int i = 0; i < completedDurations.size(); i++) {
            total += completedDurations.get(i);
        }
        return (double) total / completedDurations.size();
    }
}
