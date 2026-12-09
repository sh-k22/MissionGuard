import java.io.Console;
import java.io.IOException;
import java.nio.charset.Charset;
import java.util.List;
import java.util.NoSuchElementException;
import java.util.Scanner;

public class Main {
    public static void main(String[] args) {
        System.out.println("====================================");
        System.out.println("           MISSION GUARD");
        System.out.println("     UAV Mission Management System");
        System.out.println("====================================");
        MissionManager manager = new MissionManager();
        try {
            if (manager.loadMissions()) {
                System.out.println("임무 " + manager.getMissions().size() + "개를 불러왔습니다.");
            }
        } catch (IOException e) {
            System.err.println("missions.csv 읽기 실패로 종료합니다: " + e.getMessage());
            return;
        }
        Console console = System.console();
        Charset inputCharset = console == null ? Charset.defaultCharset() : console.charset();
        try (Scanner scanner = new Scanner(System.in, inputCharset)) {
            while (true) {
                printMenu();
                try {
                    switch (readLine(scanner, "메뉴 선택").strip()) {
                        case "1" -> enterMission(scanner, manager, false);
                        case "2" -> printMissions(manager);
                        case "3" -> enterMission(scanner, manager, true);
                        case "4" -> {
                            String id = readLine(scanner, "삭제할 임무 ID");
                            System.out.println(manager.deleteMission(id) ? "임무를 삭제했습니다." : "존재하지 않는 임무 ID입니다.");
                        }
                        case "5" -> simulateMission(scanner, manager);
                        case "0" -> {
                            System.out.println("프로그램을 종료합니다.");
                            return;
                        }
                        default -> System.out.println("올바른 메뉴 번호를 선택해 주세요.");
                    }
                } catch (IOException e) {
                    System.err.println("missions.csv 저장 실패. 변경 사항을 적용하지 않았습니다: " + e.getMessage());
                } catch (IllegalArgumentException e) {
                    // 잘못된 입력은 안내한 뒤 메뉴로 돌아간다.
                    System.out.println(e.getMessage());
                }
            }
        } catch (NoSuchElementException e) {
            System.out.println("입력이 끝나 프로그램을 종료합니다.");
        }
    }

    // 메뉴 출력
    private static void printMenu() {
        System.out.println();
        System.out.println("[1] 임무 등록");
        System.out.println("[2] 임무 조회");
        System.out.println("[3] 임무 수정");
        System.out.println("[4] 임무 삭제");
        System.out.println("[5] 임무 시뮬레이션");
        System.out.println("[0] 프로그램 종료");
    }

    // 문자열 입력
    private static String readLine(Scanner scanner, String prompt) {
        System.out.print(prompt + " >> ");
        return scanner.nextLine();
    }

    // 문자열 입력 후 정수로 변환
    private static int readNumber(Scanner scanner, String prompt) {
        String input = readLine(scanner, prompt);
        try {
            return Integer.parseInt(input.strip());
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException(prompt + " 항목에는 정수를 입력해 주세요.");
        }
    }

    // 임무 등록 및 수정에 필요한 정보 입력
    private static void enterMission(Scanner scanner, MissionManager manager, boolean editing) throws IOException {
        String id = readLine(scanner, editing ? "수정할 임무 ID" : "임무 ID");
        Mission existing = manager.findMissionById(id);
        if (editing && existing == null) {
            System.out.println("존재하지 않는 임무 ID입니다.");
            return;
        }
        if (!editing && existing != null) {
            System.out.println("이미 등록된 임무 ID입니다.");
            return;
        }
        String name = readLine(scanner, "임무명");
        String destination = readLine(scanner, "목적지");
        int battery = readNumber(scanner, "초기 배터리");
        int steps = readNumber(scanner, "전체 임무 단계 수");
        if (editing) {
            manager.updateMission(id, name, destination, battery, steps);
            System.out.println("임무를 수정했습니다.");
        } else {
            manager.addMission(new Mission(id, name, destination, battery, steps));
            System.out.println("임무를 등록했습니다.");
        }
    }

    // 시뮬레이션할 임무 검색 및 실행
    private static void simulateMission(Scanner scanner, MissionManager manager) {
        Mission mission = manager.findMissionById(readLine(scanner, "임무 ID"));
        if (mission == null) {
            System.out.println("존재하지 않는 임무 ID입니다.");
            return;
        }
        int faultStep = readNumber(scanner, "통신 장애 발생 단계 (0~" + mission.getTotalSteps() + ", 0: 없음)");
        new MissionSimulator().simulate(mission, faultStep);
    }

    // 전체 임무 목록 출력
    private static void printMissions(MissionManager manager) {
        List<Mission> missions = manager.getMissions();
        if (missions.isEmpty()) {
            System.out.println("등록된 임무가 없습니다.");
        } else {
            for (Mission mission : missions) {
                System.out.println(mission);
            }
        }
    }
}
