import data.CSVFileManager;
import parser.Parser;
import service.IncidentManager;
import service.RescueTeamManager;
import service.IncidentPriorityCalculator;
import service.TeamMatchingService;
import ui.ConsoleUI;
import util.ReportGenerator;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {

            CSVFileManager csvFileManager = new CSVFileManager();
            Parser parser = new Parser();

            //create services
            IncidentManager incidentManager = new IncidentManager(csvFileManager, parser);

            RescueTeamManager rescueTeamManager = new RescueTeamManager(csvFileManager, parser);

            IncidentPriorityCalculator priorityCalculator = new IncidentPriorityCalculator();

            TeamMatchingService teamMatchingService = new TeamMatchingService();

            //crate utilities
            ReportGenerator reportGenerator = new ReportGenerator();

            //file management
            rescueTeamManager.loadTeams();
            incidentManager.loadIncidents();

            // Create the console user interface
            ConsoleUI consoleUI = new ConsoleUI(
                    incidentManager,
                    rescueTeamManager,
                    priorityCalculator,
                    teamMatchingService,
                    reportGenerator
            );

            //Start
            consoleUI.start();

        } catch (IOException e) {
            System.out.println("Error accessing system data files.");
            System.out.println("Details: " + e.getMessage());

        } catch (Exception e) {
            System.out.println("An unexpected error occurred while starting the system.");
            System.out.println("Details: " + e.getMessage());

            e.printStackTrace();
        }
    }
}
