import java.util.Locale;
import java.util.StringJoiner;

public class MissionSimulator {
    // 시뮬레이션에서 사용하는 단계당 소모량(%p)과 부족 기준(%)
    private static final int BATTERY_COST_PER_STEP = 10;
    private static final int LOW_BATTERY_THRESHOLD = 20;

    public void simulate(Mission mission, int communicationFaultStep) {
        if (mission == null) {
            throw new IllegalArgumentException("시뮬레이션할 임무가 필요합니다.");
        }
        int totalSteps = mission.getTotalSteps();
        if (communicationFaultStep < 0 || communicationFaultStep > totalSteps) {
            throw new IllegalArgumentException("통신 장애 발생 단계는 0~" + totalSteps + " 사이여야 합니다.");
        }

        // 실행 변수 초기화
        MissionState state = MissionState.READY;
        int battery = mission.getInitialBattery();
        int steps = 0;
        StringJoiner causes = new StringJoiner(", ");
        System.out.println("\n========== 임무 시뮬레이션 ==========");
        System.out.println(mission);
        if (battery <= LOW_BATTERY_THRESHOLD) {
            causes.add("초기 배터리 부족");
            System.out.println("[WARNING] 초기 배터리 부족으로 임무를 시작할 수 없습니다.");
        } else {
            state = transition(state, MissionState.RUNNING);
        }

        // 단계별 진행
        while (state == MissionState.RUNNING) {
            // 장애가 발생한 단계도 수행 단계에 포함하므로 먼저 단계와 배터리를 갱신한다.
            steps++;
            battery = Math.max(0, battery - BATTERY_COST_PER_STEP);
            System.out.printf("[STEP %d/%d] 배터리: %d%%%n", steps, totalSteps, battery);

            // 장애 판단(배터리 부족과 통신 장애를 각각 확인)
            if (battery <= LOW_BATTERY_THRESHOLD) {
                causes.add("배터리 부족");
            }
            if (steps == communicationFaultStep) {
                causes.add("통신 장애");
            }

            // 상태 전환
            // 마지막 단계에서도 두 장애를 모두 확인한 뒤 완료 여부를 결정한다.
            if (causes.length() > 0) {
                System.out.println("[WARNING] " + causes);
                state = transition(state, MissionState.RETURNING);
                System.out.println("[ACTION] 모의 귀환 수행");
                state = transition(state, MissionState.ABORTED);
            } else if (steps == totalSteps) {
                state = transition(state, MissionState.COMPLETED);
            }
        }

        System.out.println("\n========== 시뮬레이션 결과 ==========");
        System.out.println("임무 ID: " + mission.getId());
        System.out.println("최종 상태: " + state);
        System.out.println("수행 단계: " + steps + "/" + totalSteps);
        System.out.printf(Locale.ROOT, "진행률(수행 단계 비율): %.1f%%%n", 100.0 * steps / totalSteps);
        System.out.println("잔여 배터리: " + battery + "%");
        switch (state) {
            case READY -> System.out.println("시작 거부 원인: " + causes);
            case ABORTED -> System.out.println("중단 원인: " + causes);
            case COMPLETED -> System.out.println("임무를 정상 완료했습니다.");
        }
    }

    private MissionState transition(MissionState current, MissionState next) {
        System.out.println("[STATE] " + current + " -> " + next);
        return next;
    }
}
