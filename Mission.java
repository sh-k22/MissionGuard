import java.util.regex.Pattern;

public class Mission {
    private static final Pattern CSV_SEPARATOR = Pattern.compile(",|\\R");
    // 등록 정보만 보관한다. ID는 등록 후 바뀌지 않는다.
    private final String id; // 임무 고유 ID
    private String name; // 임무 이름
    private String destination; // 임무 목적지
    private int initialBattery; // 초기 배터리 잔량
    private int totalSteps; // 전체 임무 단계 수

    // 생성자
    public Mission(String id, String name, String destination, int initialBattery, int totalSteps) {
        this.id = validateText(id, "임무 ID");
        updateDetails(name, destination, initialBattery, totalSteps);
    }

    // 줄바꿈이 앞뒤 공백과 함께 제거되지 않도록 원문에서 먼저 검사
    static String validateText(String value, String field) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(field + " 항목을 입력해 주세요.");
        }
        if (CSV_SEPARATOR.matcher(value).find()) {
            throw new IllegalArgumentException(field + " 항목에는 쉼표와 줄바꿈을 사용할 수 없습니다.");
        }
        return value.strip();
    }

    // 배터리가 0~100 사이인지 검사
    private static int validateBattery(int battery) {
        if (battery < 0 || battery > 100) {
            throw new IllegalArgumentException("초기 배터리는 0~100 사이여야 합니다.");
        }
        return battery;
    }

    // 임무 단계 수가 1이상인지 검사
    private static int validateSteps(int steps) {
        if (steps < 1) {
            throw new IllegalArgumentException("전체 임무 단계 수는 1 이상이어야 합니다.");
        }
        return steps;
    }

    // 모든 입력값을 검증한 후 임무 정보 수정
    void updateDetails(String name, String destination, int initialBattery, int totalSteps) {
        String validName = validateText(name, "임무명");
        String validDestination = validateText(destination, "목적지");
        validateBattery(initialBattery);
        validateSteps(totalSteps);

        this.name = validName;
        this.destination = validDestination;
        this.initialBattery = initialBattery;
        this.totalSteps = totalSteps;
    }

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = validateText(name, "임무명");
    }

    public String getDestination() {
        return destination;
    }

    public void setDestination(String destination) {
        this.destination = validateText(destination, "목적지");
    }

    public int getInitialBattery() {
        return initialBattery;
    }

    public void setInitialBattery(int initialBattery) {
        this.initialBattery = validateBattery(initialBattery);
    }

    public int getTotalSteps() {
        return totalSteps;
    }

    public void setTotalSteps(int totalSteps) {
        this.totalSteps = validateSteps(totalSteps);
    }

    // 임무 객체를 읽기 쉬운 문자열로 변환
    @Override
    public String toString() {
        return "ID: " + id + " | 임무명: " + name + " | 목적지: " + destination
                + " | 초기 배터리: " + initialBattery + "% | 전체 단계: " + totalSteps;
    }
}
