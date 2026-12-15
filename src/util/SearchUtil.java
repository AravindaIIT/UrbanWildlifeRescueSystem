package util;

import model.RescueTeam;
import java.util.List;

public class SearchUtil {

    public static RescueTeam binarySearchRescueTeamById(
            List<RescueTeam> rescueTeams,
            String teamId) {

        int left = 0;
        int right = rescueTeams.size() - 1;

        String searchId = teamId.trim();

        while (left <= right) {
            int middle = left + (right - left) / 2;

            String middleId = rescueTeams.get(middle).getTeamId();

            int comparison = middleId.compareToIgnoreCase(searchId);

            if (comparison == 0) {
                return rescueTeams.get(middle);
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
