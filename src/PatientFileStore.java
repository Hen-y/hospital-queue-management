import java.io.File;
import java.io.FileNotFoundException;
import java.io.FileWriter;
import java.io.IOException;
import java.io.PrintWriter;
import java.util.ArrayList;
import java.util.Scanner;

/**
 * PatientFileStore - saves the queue and the report to text files, and
 * loads them back.
 *
 * Two files in the folder the program is run from:
 *   mediqueue_patients.txt - one patient per line, six fields separated
 *       by |: name, reason, status, urgent (true or false), doctor
 *       (empty if none), consultation start (milliseconds)
 *   mediqueue_report.txt - one completed consultation duration, in
 *       seconds, per line
 *
 * Saving overwrites both files. Loading reads everything into temporary
 * lists first and only replaces the real data if the whole of both files
 * is valid, so a missing file or a damaged row never loses what is
 * already in memory, and loading twice never creates duplicates.
 *
 * Both methods report problems by throwing IOException with a message
 * that is ready to show to the user.
 */
public class PatientFileStore {

    public static final String PATIENT_FILE = "mediqueue_patients.txt";
    public static final String REPORT_FILE = "mediqueue_report.txt";

    private static final int FIELD_COUNT = 6;

    private final PatientQueue queue;
    private final ReportService report;

    public PatientFileStore(PatientQueue queue, ReportService report) {
        this.queue = queue;
        this.report = report;
    }

    /**
     * Writes the queue and the report, overwriting both files.
     *
     * @return a confirmation message
     * @throws IOException if either file cannot be written
     */
    public String save() throws IOException {
        try (PrintWriter out = new PrintWriter(new FileWriter(PATIENT_FILE))) {
            for (int position = 1; position <= queue.size(); position++) {
                Patient patient = queue.getAt(position);
                String doctor = patient.hasDoctor() ? patient.getAssignedDoctor().getName() : "";
                out.println(patient.getName() + "|" + patient.getReason() + "|"
                        + patient.getStatus() + "|" + patient.isUrgent() + "|"
                        + doctor + "|" + patient.getConsultationStart());
            }
            if (out.checkError()) {
                throw new IOException("the file was not written completely");
            }
        } catch (IOException e) {
            throw new IOException("Could not write " + PATIENT_FILE + " (" + e.getMessage() + ").");
        }

        ArrayList<Integer> durations = report.getDurations();
        try (PrintWriter out = new PrintWriter(new FileWriter(REPORT_FILE))) {
            for (int i = 0; i < durations.size(); i++) {
                out.println(durations.get(i));
            }
            if (out.checkError()) {
                throw new IOException("the file was not written completely");
            }
        } catch (IOException e) {
            throw new IOException("Could not write " + REPORT_FILE + " (" + e.getMessage() + ").");
        }

        return "Saved " + countOf(queue.size(), "patient") + " and "
                + countOf(report.getCompletedCount(), "completed consultation") + ".";
    }

    /**
     * Reads both files and replaces the queue and the report with their
     * contents. If anything is wrong nothing is changed.
     *
     * @return a confirmation message
     * @throws IOException if a file is missing or any row is not valid
     */
    public String load() throws IOException {
        ArrayList<Patient> loadedPatients = readPatients();
        ArrayList<Integer> loadedDurations = readDurations();

        queue.replaceWith(loadedPatients);
        report.replaceWith(loadedDurations);

        return "Loaded " + countOf(loadedPatients.size(), "patient") + " and "
                + countOf(loadedDurations.size(), "completed consultation") + ".";
    }

    /** "1 patient" or "3 patients": a number with the right singular or plural word. */
    private String countOf(int number, String word) {
        return number + " " + word + (number == 1 ? "" : "s");
    }

    /** Reads and checks every line of the patient file into a new list. */
    private ArrayList<Patient> readPatients() throws IOException {
        ArrayList<Patient> loaded = new ArrayList<Patient>();

        try (Scanner in = new Scanner(new File(PATIENT_FILE))) {
            int lineNumber = 0;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                lineNumber++;

                String[] fields = line.split("\\|", -1);
                if (fields.length != FIELD_COUNT) {
                    throw new IOException("Line " + lineNumber + " of " + PATIENT_FILE
                            + " should have " + FIELD_COUNT + " fields separated by |.");
                }
                if (!fields[3].equals("true") && !fields[3].equals("false")) {
                    throw new IOException("Line " + lineNumber + " of " + PATIENT_FILE
                            + ": urgent must be true or false.");
                }

                try {
                    loaded.add(Patient.restore(fields[0], fields[1], fields[2],
                            fields[3].equals("true"), fields[4], Long.parseLong(fields[5])));
                } catch (NumberFormatException e) {
                    throw new IOException("Line " + lineNumber + " of " + PATIENT_FILE
                            + ": the consultation start is not a number.");
                } catch (IllegalArgumentException e) {
                    throw new IOException("Line " + lineNumber + " of " + PATIENT_FILE
                            + ": " + e.getMessage());
                }
            }
        } catch (FileNotFoundException e) {
            throw new IOException("The saved file " + PATIENT_FILE + " was not found.");
        }
        return loaded;
    }

    /** Reads and checks every line of the report file into a new list. */
    private ArrayList<Integer> readDurations() throws IOException {
        ArrayList<Integer> loaded = new ArrayList<Integer>();

        try (Scanner in = new Scanner(new File(REPORT_FILE))) {
            int lineNumber = 0;
            while (in.hasNextLine()) {
                String line = in.nextLine();
                lineNumber++;

                try {
                    int seconds = Integer.parseInt(line.trim());
                    if (seconds < 0) {
                        throw new IOException("Line " + lineNumber + " of " + REPORT_FILE
                                + ": a duration cannot be negative.");
                    }
                    loaded.add(seconds);
                } catch (NumberFormatException e) {
                    throw new IOException("Line " + lineNumber + " of " + REPORT_FILE
                            + " is not a whole number.");
                }
            }
        } catch (FileNotFoundException e) {
            throw new IOException("The saved file " + REPORT_FILE + " was not found.");
        }
        return loaded;
    }
}
