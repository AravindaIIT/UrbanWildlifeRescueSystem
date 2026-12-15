package util;

import model.RescueTeam;

import java.util.List;

public class SearchUtil {

    public static RescueTeam binarySearchRescueTeamById(List<RescueTeam> rescueTeams, String teamId) {

        if (rescueTeams == null) {
            throw new IllegalArgumentException("Rescue team list cannot be null.");
        }

        if (teamId == null || teamId.isBlank()) {
            return null;
        }

        int left = 0;
        int right = rescueTeams.size() - 1;

        String searchId = teamId.trim();

        while (left <= right) {

            int middle = left + (right - left) / 2;

            RescueTeam middleTeam = rescueTeams.get(middle);

            if (middleTeam == null) {
                throw new IllegalArgumentException("Rescue team list cannot contain null entries.");
            }

            String middleId = middleTeam.getTeamId();

            int comparison = middleId.compareToIgnoreCase(searchId);

            if (comparison == 0) {
                return middleTeam;
            }

            if (comparison < 0) {
                left = middle + 1;
            } else {
                right = middle - 1;
            }
        }

        return null;
    }
}
