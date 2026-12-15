package util;

import model.RescueTeam;

import java.util.List;

public class SortUtil {

    // Sorts teams - quick sort
    public static void quickSortRescueTeams(List<RescueTeam> rescueTeams) {

        if (rescueTeams == null) {
            throw new IllegalArgumentException("Rescue team list cannot be null.");
        }

        if (rescueTeams.size() <= 1) {
            return;
        }

        for (RescueTeam team : rescueTeams) {

            if (team == null) {
                throw new IllegalArgumentException("Rescue team list cannot contain null entries.");
            }

            if (team.getTeamId() == null) {
                throw new IllegalArgumentException("Rescue team ID cannot be null.");
            }
        }

        quickSort(rescueTeams, 0, rescueTeams.size() - 1);
    }

    private static void quickSort(List<RescueTeam> rescueTeams, int low, int high) {

        if (low < high) {

            int pivotIndex = partition(rescueTeams, low, high);

            quickSort(rescueTeams, low, pivotIndex - 1);
            quickSort(rescueTeams, pivotIndex + 1, high);
        }
    }

    //declare pivot point
    private static int partition(List<RescueTeam> rescueTeams, int low, int high) {

        String pivot = rescueTeams.get(high).getTeamId();

        int i = low - 1;

        for (int j = low; j < high; j++) {

            String currentId = rescueTeams.get(j).getTeamId();

            if (currentId.compareToIgnoreCase(pivot) <= 0) {

                i++;

                RescueTeam temporary = rescueTeams.get(i);

                rescueTeams.set(i, rescueTeams.get(j));
                rescueTeams.set(j, temporary);
            }
        }

        RescueTeam temporary = rescueTeams.get(i + 1);

        rescueTeams.set(i + 1, rescueTeams.get(high));
        rescueTeams.set(high, temporary);

        return i + 1;
    }
}
