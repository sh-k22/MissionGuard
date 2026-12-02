import java.util.ArrayList;
import java.util.List;

public class MissionManager {
    // 등록 순서를 유지하며 프로그램 실행 중의 임무를 관리한다.
    private final ArrayList<Mission> missions = new ArrayList<>();

    public boolean addMission(Mission mission) {
        if (mission == null) {
            throw new IllegalArgumentException("등록할 임무가 필요합니다.");
        }
        if (findMissionById(mission.getId()) != null) {
            return false;
        }
        return missions.add(mission);
    }

    // 조회 결과를 통해 내부 목록에 임무를 추가하거나 삭제할 수 없도록 한다.
    public List<Mission> getMissions() {
        return List.copyOf(missions);
    }

    public Mission findMissionById(String id) {
        String key = Mission.validateText(id, "임무 ID");
        for (Mission mission : missions) {
            if (mission.getId().equals(key)) {
                return mission;
            }
        }
        return null;
    }

    public boolean updateMission(String id, String name, String destination, int battery, int steps) {
        Mission mission = findMissionById(id);
        if (mission == null) {
            return false;
        }
        mission.updateDetails(name, destination, battery, steps);
        return true;
    }

    public boolean deleteMission(String id) {
        Mission mission = findMissionById(id);
        return mission != null && missions.remove(mission);
    }
}
