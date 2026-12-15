package ui;

import parser.Parser;
import service.IncidentManager;
import service.RescueTeamManager;
import ui.helper.DisplayHelper;
import ui.helper.InputHelper;
import ui.helper.IncidentDisplayHelper;
import ui.helper.TableDisplay;
import util.ReportGenerator;

import java.util.Scanner;

public class ConsoleUI {

    private final DisplayHelper displayHelper;
    private final InputHelper inputHelper;

    private final ReporterUI reporterUI;
    private final CoordinatorUI coordinatorUI;
    private final RescueTeamMemberUI rescueTeamMemberUI;

    public ConsoleUI(Parser parser, IncidentManager incidentManager, RescueTeamManager rescueTeamManager, ReportGenerator reportGenerator) {

        Scanner scanner = new Scanner(System.in);

        displayHelper = new DisplayHelper();
        TableDisplay tableDisplay = new TableDisplay();

        inputHelper = new InputHelper(scanner);

        IncidentDisplayHelper incidentDisplayHelper = new IncidentDisplayHelper(tableDisplay, displayHelper);

        reporterUI = new ReporterUI(displayHelper, inputHelper, incidentDisplayHelper, incidentManager, parser);

        coordinatorUI = new CoordinatorUI(displayHelper, inputHelper, incidentDisplayHelper, tableDisplay, incidentManager, rescueTeamManager, reportGenerator);

        rescueTeamMemberUI = new RescueTeamMemberUI(displayHelper, inputHelper, incidentDisplayHelper, incidentManager);
    }

    public void start() {

        displayHelper.displayLogo();

        displayHelper.displayHeading("URBAN WILDLIFE RESCUE COORDINATION SYSTEM");

        displayHelper.displayMessage("Welcome to the Urban Wildlife Rescue Coordination System.");

        boolean exit = false;

        String[] options = {"Reporter", "Rescue Coordinator", "Rescue Team Member", "Exit"};

        while (!exit) {

            displayHelper.displayMenu("MAIN MENU", options);

            int choice = inputHelper.readChoice("Select an option: ", 1, 4);

            switch (choice) {

                case 1:
                    reporterUI.displayReporterMenu();
                    break;

                case 2:
                    coordinatorUI.displayCoordinatorMenu();
                    break;

                case 3:
                    rescueTeamMemberUI.displayRescueTeamMemberMenu();
                    break;

                case 4:
                    exit = true;
                    displayHelper.displayMessage("Thank you for using the Urban Wildlife Rescue Coordination System.");
                    break;

                default:
                    break;
            }
        }
    }
}
