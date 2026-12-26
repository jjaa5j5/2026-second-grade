package GentleProtocol.backend.service;

import java.util.EnumMap;
import java.util.Map;

public class MannerScore {

    // 5가지 매너 평가 요소
    public enum Category {
        TALKING,
        CARE,
        DINING,
        TIME,
        CHARM
    }

    // 기본 시작 점수 (0점 시작 시 모든 정답을 맞춰도 평균 80점 도달 불가 문제 해결)
    private static final int INITIAL_SCORE = 50;

    // 각 평가 요소의 점수
    private final EnumMap<Category, Integer> scores;

    // 초기 점수
    public MannerScore() {
        scores = new EnumMap<>(Category.class);
        reset();
    }

    // 선택지에 따라 점수 변경
    public void changeScore(Category category, int amount) {
        if (category == null) {
            throw new IllegalArgumentException("평가 요소를 지정해야 합니다.");
        }

        int currentScore = scores.get(category);
        int newScore = currentScore + amount;

        // 점수는 0~100 사이로 제한
        newScore = Math.max(0, Math.min(100, newScore));

        scores.put(category, newScore);
    }

    // 특정 평가 요소의 점수 확인
    public int getScore(Category category) {
        return scores.get(category);
    }

    // 전체 평가 요소의 점수 확인
    public Map<Category, Integer> getAllScores() {
        return new EnumMap<>(scores);
    }

    // 5가지 점수의 합계
    public int getTotalScore() {
        int total = 0;
        for (Category category : Category.values()) {
            total += scores.get(category);
        }
        return total;
    }

    // 종합 매너 점수: 5가지 요소의 평균
    public int getAverageScore() {
        return Math.round(getTotalScore() / 5.0f);
    }

    // 종합 랭크 계산
    public String getRank() {
        int average = getAverageScore();

        if (average >= 90) {
            return "S";
        } else if (average >= 80) {
            return "A";
        } else if (average >= 60) {
            return "B";
        } else if (average >= 40) {
            return "C";
        } else {
            return "D";
        }
    }

    // DAY 5 고백 성공 여부
    public boolean isConfessionSuccessful() {
        return getAverageScore() >= 80;
    }

    // 새 게임 시작 시 점수 초기화
    public void reset() {
        for (Category category : Category.values()) {
            scores.put(category, INITIAL_SCORE);
        }
    }
}