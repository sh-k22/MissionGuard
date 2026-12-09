import java.io.BufferedReader;
import java.io.BufferedWriter;
import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.AtomicMoveNotSupportedException;
import java.nio.file.Files;
import java.nio.file.NoSuchFileException;
import java.nio.file.Path;
import java.nio.file.StandardCopyOption;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;

public class MissionManager {
    private static final Path CSV_FILE = Path.of("missions.csv");
    private static final String HEADER = "id,name,destination,initialBattery,totalSteps";
    // 등록 순서를 유지하며 프로그램 실행 중의 임무를 관리한다.
    private final ArrayList<Mission> missions = new ArrayList<>();

    // CSV 파일에서 임무 불러오기
    // 파일이 없으면 false, 헤더만 있는 정상 파일을 포함해 읽기에 성공하면 true.
    public boolean loadMissions() throws IOException {
        ArrayList<Mission> loaded = new ArrayList<>();
        HashSet<String> ids = new HashSet<>();
        try (BufferedReader reader = Files.newBufferedReader(CSV_FILE, StandardCharsets.UTF_8)) {
            if (!HEADER.equals(reader.readLine())) {
                throw new IOException("1행의 CSV 헤더가 올바르지 않습니다.");
            }
            int lineNumber = 1;
            String line;
            while ((line = reader.readLine()) != null) {
                lineNumber++;
                String[] fields = line.split(",", -1);
                if (fields.length != 5) {
                    throw new IOException(lineNumber + "행의 필드 수가 5개여야 합니다.");
                }
                try {
                    Mission mission = new Mission(fields[0], fields[1], fields[2],
                            Integer.parseInt(fields[3]), Integer.parseInt(fields[4]));
                    if (!ids.add(mission.getId())) {
                        throw new IOException(lineNumber + "행의 임무 ID가 중복됩니다: " + mission.getId());
                    }
                    loaded.add(mission);
                } catch (NumberFormatException e) {
                    throw new IOException(lineNumber + "행의 배터리와 단계 수는 정수여야 합니다.", e);
                } catch (IllegalArgumentException e) {
                    throw new IOException(lineNumber + "행: " + e.getMessage(), e);
                }
            }
        } catch (NoSuchFileException e) {
            missions.clear();
            return false;
        } catch (java.nio.charset.CharacterCodingException e) {
            throw new IOException("파일에 올바르지 않은 UTF-8 문자가 있습니다.", e);
        }
        // 마지막 행까지 읽고 파일을 닫은 후 기존 목록을 교체한다.
        missions.clear();
        missions.addAll(loaded);
        return true;
    }

    // CSV 파일에 임무 저장
    // 같은 디렉터리에 완성된 임시 파일을 만든 뒤 원자적으로 교체.
    private void saveMissions(List<Mission> updated) throws IOException {
        Path temp = Files.createTempFile(CSV_FILE.toAbsolutePath().getParent(), "missions-", ".tmp");
        try {
            try (BufferedWriter writer = Files.newBufferedWriter(temp, StandardCharsets.UTF_8)) {
                writer.write(HEADER);
                writer.newLine();
                for (Mission mission : updated) {
                    writer.write(String.join(",", mission.getId(), mission.getName(), mission.getDestination(),
                            Integer.toString(mission.getInitialBattery()), Integer.toString(mission.getTotalSteps())));
                    writer.newLine();
                }
            }
            Files.move(temp, CSV_FILE, StandardCopyOption.ATOMIC_MOVE, StandardCopyOption.REPLACE_EXISTING);
        } catch (IOException e) {
            try {
                Files.deleteIfExists(temp);
            } catch (IOException cleanupError) {
                e.addSuppressed(cleanupError);
            }
            if (e instanceof AtomicMoveNotSupportedException) {
                throw new IOException("이 파일 시스템은 안전한 파일 교체를 지원하지 않습니다.", e);
            }
            throw e;
        }
    }

    // 새로운 임무 등록
    public boolean addMission(Mission mission) throws IOException {
        if (mission == null) {
            throw new IllegalArgumentException("등록할 임무가 필요합니다.");
        }
        if (findMissionById(mission.getId()) != null) {
            return false;
        }
        ArrayList<Mission> updated = new ArrayList<>(missions);
        updated.add(mission);
        saveMissions(updated);
        return missions.add(mission);
    }

    // 전체 임무 목록 반환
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

    // 기존 임무 수정
    public boolean updateMission(String id, String name, String destination, int battery, int steps)
            throws IOException {
        Mission mission = findMissionById(id);
        if (mission == null) {
            return false;
        }
        // 얕은 복사본은 원본 객체를 공유하므로 저장할 목록에만 새 Mission을 넣는다.
        ArrayList<Mission> updated = new ArrayList<>(missions);
        updated.set(updated.indexOf(mission), new Mission(mission.getId(), name, destination, battery, steps));
        saveMissions(updated);
        mission.updateDetails(name, destination, battery, steps);
        return true;
    }

    // 기존 임무 삭제
    public boolean deleteMission(String id) throws IOException {
        Mission mission = findMissionById(id);
        if (mission == null) {
            return false;
        }
        ArrayList<Mission> updated = new ArrayList<>(missions);
        updated.remove(mission);
        saveMissions(updated);
        return missions.remove(mission);
    }
}
