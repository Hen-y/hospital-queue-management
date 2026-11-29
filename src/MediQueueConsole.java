/**
 * MediQueue Console Edition - main entry point.
 *
 * Manages a hospital's outpatient queue for one session: register a
 * patient, view and search the queue, move a patient through the stages
 * of a visit, assign a doctor, and see a simple report.
 *
 * Data is held in memory while the program runs and can be saved to,
 * and loaded from, two text files; it is saved automatically on exit.
 *
 * The work is split across classes, all in this one folder:
 *   Person, Patient, Doctor, Reportable - the model
 *   PatientQueue    - the queue of patients
 *   ReportService   - consultation statistics
 *   PatientFileStore - saving to and loading from the text files
 *   InputReader     - safe keyboard input
 *   ConsoleMenu     - the menu and screen output
 */
public class MediQueueConsole {

    public static void main(String[] args) {
        PatientQueue queue = new PatientQueue();
        ReportService report = new ReportService();
        InputReader input = new InputReader();

        PatientFileStore store = new PatientFileStore(queue, report);

        ConsoleMenu menu = new ConsoleMenu(queue, report, input, store);
        menu.run();
    }
}
