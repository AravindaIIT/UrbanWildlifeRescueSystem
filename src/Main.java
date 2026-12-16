import data.CSVFileManager;
import parser.Parser;
import service.IncidentManager;
import service.RescueTeamManager;
import ui.ConsoleUI;
import util.ReportGenerator;

import java.io.IOException;

public class Main {

    public static void main(String[] args) {

        try {

            CSVFileManager csvFileManager = new CSVFileManager();
            Parser parser = new Parser();

            //create services
            RescueTeamManager rescueTeamManager = new RescueTeamManager(csvFileManager, parser);

            IncidentManager incidentManager = new IncidentManager(csvFileManager, parser, rescueTeamManager);

            //crate utilities
            ReportGenerator reportGenerator = new ReportGenerator();

            //file management
            rescueTeamManager.loadTeams();
            incidentManager.loadIncidents();

            // Create the console user interface
            ConsoleUI consoleUI = new ConsoleUI(parser, incidentManager, rescueTeamManager, reportGenerator);

            //Start
            consoleUI.start();

        } catch (IOException e) {

            System.out.println("Error accessing system data files.");
            System.out.println("Details: " + e.getMessage());

        } catch (IllegalArgumentException e) {

            System.out.println("Invalid system data detected during startup.");
            System.out.println("Details: " + e.getMessage());

        } catch (Exception e) {

            System.out.println("An unexpected error occurred while starting the system.");
            System.out.println("Details: " + e.getMessage());
        }
    }
}
