import java.io.IOException;

/**
 * ConsoleMenu - the menu and all screen output.
 *
 * Shows the menu, reads one choice, and runs the matching action until
 * the user exits. Each action is its own small method. Queue data lives
 * in PatientQueue, statistics in ReportService, and keyboard input in
 * InputReader; this class only connects them to the screen.
 */
public class ConsoleMenu {

    private final PatientQueue queue;
    private final ReportService report;
    private final InputReader input;
    private final PatientFileStore store;

    public ConsoleMenu(PatientQueue queue, ReportService report, InputReader input,
                       PatientFileStore store) {
        this.queue = queue;
        this.report = report;
        this.input = input;
        this.store = store;
    }

    /**
     * Shows the menu, reads one choice, and runs the matching action,
     * over and over, until the user chooses to exit.
     */
    public void run() {
        int choice;

        do {
            showMenu();
            System.out.print("Choose an option: ");
            choice = input.readInt();
            handleChoice(choice);
        } while (choice != 0);

        saveData(); // the data is saved automatically on the way out
        System.out.println("Goodbye.");
        input.close();
    }

    /** Prints the numbered list of actions the user can choose from. */
    private void showMenu() {
        System.out.println();
        System.out.println("===== MediQueue =====");
        System.out.println("1. Register a patient");
        System.out.println("2. View the queue");
        System.out.println("3. Select a patient by position");
        System.out.println("4. Remove a patient");
        System.out.println("5. Search for a patient by name");
        System.out.println("6. Update a patient's status");
        System.out.println("7. Mark or unmark a patient urgent");
        System.out.println("8. Assign a doctor");
        System.out.println("9. View the daily report");
        System.out.println("10. View patients and assigned doctors");
        System.out.println("11. Save data to file");
        System.out.println("12. Load data from file");
        System.out.println("0. Exit (saves automatically)");
    }

    /** Runs the action that matches one menu choice. */
    private void handleChoice(int choice) {
        switch (choice) {
            case 1:
                registerPatient();
                break;
            case 2:
                viewQueue();
                break;
            case 3:
                selectAtPosition();
                break;
            case 4:
                removePatient();
                break;
            case 5:
                searchByName();
                break;
            case 6:
                updateStatus();
                break;
            case 7:
                toggleUrgent();
                break;
            case 8:
                assignDoctor();
                break;
            case 9:
                showReport();
                break;
            case 10:
                showPatientsAndDoctors();
                break;
            case 11:
                saveData();
                break;
            case 12:
                loadData();
                break;
            case 0:
                break; // exiting is handled by the loop in run
            default:
                System.out.println("Please choose a number from the menu.");
                break;
        }
    }

    // ---------------------------------------------------------------
    // Registration and queue management
    // ---------------------------------------------------------------

    /**
     * Registers a new patient: asks for their name and reason for
     * visit, then adds them with status Waiting. Refuses blank input
     * (Patient itself rejects a blank name or reason).
     */
    private void registerPatient() {
        System.out.print("Enter patient full name: ");
        String name = input.readLine().trim();

        System.out.print("Enter reason for visit: ");
        String reason = input.readLine().trim();

        Patient patient;
        try {
            patient = new Patient(name, reason);
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " Registration cancelled.");
            return;
        }

        int position = queue.add(patient);

        System.out.println(name + " registered at position " + position
                + " with status " + patient.getStatus() + ".");
    }

    /** Displays every patient currently in the queue, in order. */
    private void viewQueue() {
        if (queue.isEmpty()) {
            System.out.println("The queue is empty.");
            return;
        }

        System.out.printf("%-8s | %-20s | %-19s | %s%n", "Position", "Name", "Status", "Urgent");
        for (int position = 1; position <= queue.size(); position++) {
            Patient patient = queue.getAt(position);
            System.out.printf("%-8d | %-20s | %-19s | %s%n",
                    position, patient.getName(), patient.getStatus(), yesNo(patient.isUrgent()));
        }
    }

    /** Shows the full detail for one patient at a position the user chooses. */
    private void selectAtPosition() {
        int position = askForPosition("Enter position");
        if (position == -1) {
            return;
        }

        Patient patient = queue.getAt(position);
        String doctor = patient.hasDoctor() ? patient.getAssignedDoctor().getName() : "Not yet assigned";

        System.out.println("Name: " + patient.getName());
        System.out.println("Reason for visit: " + patient.getReason());
        System.out.println("Status: " + patient.getStatus());
        System.out.println("Urgent: " + yesNo(patient.isUrgent()));
        System.out.println("Assigned doctor: " + doctor);
    }

    /** Removes the patient at a position the user chooses. */
    private void removePatient() {
        int position = askForPosition("Enter position to remove");
        if (position == -1) {
            return;
        }

        Patient removed = queue.removeAt(position);
        System.out.println(removed.getName() + " removed from the queue.");
    }

    /**
     * Searches the queue for every patient whose name contains the text
     * the user enters (not case sensitive), and reports each match's
     * position.
     */
    private void searchByName() {
        if (queue.isEmpty()) {
            System.out.println("The queue is empty.");
            return;
        }

        System.out.print("Enter a name to search for: ");
        String search = input.readLine().trim().toLowerCase();
        int[] matches = queue.searchByName(search);

        if (matches.length == 0) {
            System.out.println("No patient matching \"" + search + "\" was found.");
            return;
        }

        for (int i = 0; i < matches.length; i++) {
            Patient patient = queue.getAt(matches[i]);
            System.out.println("Found at position " + matches[i] + ": "
                    + patient.getName() + " (" + patient.getStatus() + ")");
        }
    }

    // ---------------------------------------------------------------
    // Status and doctor assignment
    // ---------------------------------------------------------------

    /**
     * Moves a chosen patient forward to the next status. Once a patient
     * reaches Completed, their consultation time is passed to the
     * report so the daily report stays accurate.
     */
    private void updateStatus() {
        int position = askForPosition("Enter position to update");
        if (position == -1) {
            return;
        }

        Patient patient = queue.getAt(position);

        if (!patient.advanceStatus()) {
            System.out.println(patient.getName() + " has already completed their visit.");
            return;
        }

        if (patient.isCompleted()) {
            report.recordCompletion(patient.getConsultationSeconds());
        }

        System.out.println(patient.getName() + " moved to status: " + patient.getStatus());
    }

    /** Flips a chosen patient's urgent flag on or off. */
    private void toggleUrgent() {
        int position = askForPosition("Enter position");
        if (position == -1) {
            return;
        }

        Patient patient = queue.getAt(position);
        patient.toggleUrgent();
        System.out.println(patient.getName() + " is now "
                + (patient.isUrgent() ? "marked urgent." : "no longer marked urgent."));
    }

    /**
     * Assigns, or reassigns, a doctor to a chosen patient. The name the
     * user types becomes a Doctor object; a blank name is rejected by
     * the Doctor (through Person) before any patient is changed.
     */
    private void assignDoctor() {
        int position = askForPosition("Enter position");
        if (position == -1) {
            return;
        }

        System.out.print("Enter doctor's name: ");
        String doctor = input.readLine().trim();

        if (doctor.isBlank()) {
            System.out.println("Doctor's name cannot be blank. Assignment cancelled.");
            return;
        }

        Patient patient = queue.getAt(position);
        try {
            patient.assignDoctor(new Doctor(doctor));
        } catch (IllegalArgumentException e) {
            System.out.println(e.getMessage() + " Assignment cancelled.");
            return;
        }

        System.out.println(doctor + " assigned to " + patient.getName() + ".");
    }

    // ---------------------------------------------------------------
    // Reporting
    // ---------------------------------------------------------------

    /**
     * Displays how many patients have been completed so far, and the
     * shortest, longest, and average consultation duration among them.
     */
    private void showReport() {
        if (!report.hasData()) {
            System.out.println("No patients completed yet in this session.");
            return;
        }

        System.out.println("Patients completed: " + report.getCompletedCount());
        System.out.println("Shortest consultation: " + report.getShortest() + " seconds");
        System.out.println("Longest consultation: " + report.getLongest() + " seconds");
        System.out.printf("Average consultation: %.1f seconds%n", report.getAverage());
    }

    /**
     * Prints one combined listing of every patient in the queue followed
     * by every doctor assigned to them (each doctor listed once). Both
     * kinds are held in one Reportable array, so the same summarize()
     * call works on each without checking which it is.
     */
    private void showPatientsAndDoctors() {
        if (queue.isEmpty()) {
            System.out.println("The queue is empty.");
            return;
        }

        Reportable[] items = new Reportable[queue.size() * 2];
        int count = 0;
        int patientCount = queue.size();

        for (int position = 1; position <= patientCount; position++) {
            items[count] = queue.getAt(position);
            count++;
        }

        for (int position = 1; position <= patientCount; position++) {
            Patient patient = queue.getAt(position);
            if (patient.hasDoctor() && !alreadyListed(items, count, patient.getAssignedDoctor())) {
                items[count] = patient.getAssignedDoctor();
                count++;
            }
        }

        for (int i = 0; i < count; i++) {
            System.out.println(items[i].summarize());
        }
    }

    /** True if a doctor with the same name (not case sensitive) is already in the listing. */
    private boolean alreadyListed(Reportable[] items, int count, Doctor doctor) {
        for (int i = 0; i < count; i++) {
            if (items[i] instanceof Doctor
                    && ((Doctor) items[i]).getName().equalsIgnoreCase(doctor.getName())) {
                return true;
            }
        }
        return false;
    }

    // ---------------------------------------------------------------
    // Saving and loading
    // ---------------------------------------------------------------

    /** Saves the queue and the report to their files and reports the result. */
    private void saveData() {
        try {
            System.out.println(store.save());
        } catch (IOException e) {
            System.out.println("Could not save: " + e.getMessage());
        }
    }

    /**
     * Loads the queue and the report from their files. If anything goes
     * wrong the message says so and the current data is left untouched.
     */
    private void loadData() {
        try {
            System.out.println(store.load());
        } catch (IOException e) {
            System.out.println("Could not load: " + e.getMessage() + " Nothing was changed.");
        }
    }

    // ---------------------------------------------------------------
    // Small shared helpers
    // ---------------------------------------------------------------

    /**
     * Asks the user for a position in the queue. Prints the right
     * message and returns -1 if the queue is empty or the position does
     * not exist; otherwise returns the valid position (counting from 1).
     */
    private int askForPosition(String promptText) {
        if (queue.isEmpty()) {
            System.out.println("The queue is empty.");
            return -1;
        }

        System.out.print(promptText + " (1 to " + queue.size() + "): ");
        int position = input.readInt();

        if (!queue.isValidPosition(position)) {
            System.out.println("There is no patient at that position.");
            return -1;
        }
        return position;
    }

    /** Turns a true/false value into "Yes" or "No" for display. */
    private String yesNo(boolean value) {
        return value ? "Yes" : "No";
    }
}
