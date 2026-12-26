package GentleProtocol.backend.service;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Queue;
import java.util.Set;

public class GameManager {

    // ========================================
    // 1. 기본 설정
    // ========================================

    public enum SkipMode {
        NONE,
        NORMAL,
        SKIP_DAY
    }

    public enum EndingType {
        HAPPY,
        BAD
    }

    private String playerName = "";

    // 기존 호감도 대신 매너 점수 사용
    private final MannerScore mannerScore = new MannerScore();

    private int currentSceneIndex = 0;
    private int currentDay = 0; // 프롤로그(0)부터 시작 가능하도록 0으로 초기화

    private boolean gameStarted = false;
    private boolean gameCompleted = false;

    private SkipMode skipMode = SkipMode.NONE;

    private final List<DatingScene> scenes = new ArrayList<>();

    // 선택지 선택 직후 재생될 분기 전용 대사 대기열 (예: S3_2_04_01 -> S3_2_04_02)
    private final Queue<DatingScene> activeBranchQueue = new LinkedList<>();
    private DatingScene currentBranchScene = null;

    private final List<DialogueRecord> dialogueHistory = new ArrayList<>();
    private final List<ChoiceRecord> choiceHistory = new ArrayList<>();
    private final Set<Integer> readSceneIds = new HashSet<>();
    private final Set<Integer> completedMiniGames = new HashSet<>();

    // ========================================
    // 2. 게임 시작 및 초기화
    // ========================================

    public void startNewGame(String playerName) {
        if (playerName == null || playerName.trim().isEmpty()) {
            throw new IllegalArgumentException("플레이어 이름을 입력해야 합니다.");
        }

        this.playerName = playerName.trim();

        currentSceneIndex = 0;
        currentDay = scenes.isEmpty() ? 0 : scenes.get(0).day;

        gameStarted = true;
        gameCompleted = false;

        skipMode = SkipMode.NONE;
        currentBranchScene = null;
        activeBranchQueue.clear();

        mannerScore.reset();

        clearCurrentHistory();
        readSceneIds.clear();
        completedMiniGames.clear();
    }

    public void resetGame() {
        playerName = "";

        currentSceneIndex = 0;
        currentDay = 0;

        gameStarted = false;
        gameCompleted = false;

        skipMode = SkipMode.NONE;
        currentBranchScene = null;
        activeBranchQueue.clear();

        mannerScore.reset();

        clearCurrentHistory();
        readSceneIds.clear();
        completedMiniGames.clear();
    }

    public String getPlayerName() { return playerName; }
    public boolean isGameStarted() { return gameStarted; }
    public boolean isGameFinished() { return gameCompleted; }

    // ========================================
    // 3. 매너 점수 관리
    // ========================================

    public MannerScore getMannerScore() { return mannerScore; }

    public void changeMannerScore(MannerScore.Category category, int amount) {
        mannerScore.changeScore(category, amount);
    }

    public int getMannerScore(MannerScore.Category category) {
        return mannerScore.getScore(category);
    }

    public int getTotalMannerScore() { return mannerScore.getTotalScore(); }
    public int getAverageMannerScore() { return mannerScore.getAverageScore(); }
    public String getMannerRank() { return mannerScore.getRank(); }
    public boolean isConfessionSuccessful() { return mannerScore.isConfessionSuccessful(); }

    // ========================================
    // 4. DAY 관리
    // ========================================

    public int getCurrentDay() { return currentDay; }

    public void moveToDay(int day) {
        if (day < 0) {
            throw new IllegalArgumentException("DAY는 0(프롤로그) 이상이어야 합니다.");
        }

        currentDay = day;
        currentBranchScene = null;
        activeBranchQueue.clear();

        // 해당 DAY의 첫 번째 장면으로 인덱스 동기화
        for (int i = 0; i < scenes.size(); i++) {
            if (scenes.get(i).day == day) {
                currentSceneIndex = i;
                break;
            }
        }

        stopFastForward();
        stopDaySkip();
    }

    // ========================================
    // 5. 장면 관리
    // ========================================

    public void addScene(DatingScene scene) {
        if (scene == null) {
            throw new IllegalArgumentException("장면이 null입니다.");
        }

        for (DatingScene existing : scenes) {
            if (existing.sceneId == scene.sceneId) {
                throw new IllegalArgumentException("중복된 장면 ID: " + scene.sceneId);
            }
        }

        scenes.add(scene);
    }

    public void clearScenes() {
        scenes.clear();
        currentSceneIndex = 0;
        currentBranchScene = null;
        activeBranchQueue.clear();
    }

    public DatingScene getCurrentScene() {
        if (!gameStarted) {
            return null;
        }
        // 분기 대사가 재생 중이라면 분기 대사를 우선 반환
        if (currentBranchScene != null) {
            return currentBranchScene;
        }
        if (currentSceneIndex < 0 || currentSceneIndex >= scenes.size()) {
            return null;
        }
        return scenes.get(currentSceneIndex);
    }

    public int getCurrentSceneIndex() { return currentSceneIndex; }

    public boolean hasNextScene() {
        if (!gameStarted || gameCompleted) {
            return false;
        }
        if (!activeBranchQueue.isEmpty()) {
            return true;
        }
        return currentSceneIndex < scenes.size() - 1;
    }

    public boolean moveToNextScene() {
        if (!hasNextScene()) {
            return false;
        }

        // 1. 선택지 선택 후 분기 반응 대사가 남아 있다면 먼저 순차 재생
        if (!activeBranchQueue.isEmpty()) {
            if (currentBranchScene != null) {
                readSceneIds.add(currentBranchScene.sceneId);
            }
            currentBranchScene = activeBranchQueue.poll();
            return true;
        }

        // 분기 대사 재생이 방금 끝난 상태라면 분기 모드 해제 후 다음 메인 씬으로 진행
        if (currentBranchScene != null) {
            readSceneIds.add(currentBranchScene.sceneId);
            currentBranchScene = null;
        }

        DatingScene current = getCurrentScene();

        if (current != null) {
            if (!current.choices.isEmpty() && !hasAnsweredScene(current.sceneId)) {
                stopFastForward();
                return false;
            }

            if (current.hasMiniGame && !completedMiniGames.contains(current.sceneId)) {
                stopFastForward();
                return false;
            }

            readSceneIds.add(current.sceneId);
        }

        int previousDay = current == null ? -1 : current.day;

        currentSceneIndex++;

        DatingScene next = getCurrentScene();

        if (next != null) {
            currentDay = next.day;

            if (next.day != previousDay || !next.choices.isEmpty() || next.hasMiniGame) {
                stopFastForward();
            }
        }

        return true;
    }

    public void completeGame() {
        if (!gameStarted) {
            return;
        }
        gameCompleted = true;
        stopFastForward();
    }

    // ========================================
    // 6. 선택지 처리
    // ========================================

    public ChoiceResult selectChoice(int choiceIndex) {
        DatingScene scene = getCurrentScene();

        if (scene == null) {
            throw new IllegalStateException("진행 중인 장면이 없습니다.");
        }

        if (scene.choices.isEmpty()) {
            throw new IllegalStateException("현재 장면에는 선택지가 없습니다.");
        }

        if (choiceIndex < 0 || choiceIndex >= scene.choices.size()) {
            throw new IllegalArgumentException("잘못된 선택지 번호입니다.");
        }

        if (hasAnsweredScene(scene.sceneId)) {
            throw new IllegalStateException("이미 선택한 장면입니다.");
        }

        stopFastForward();

        Choice choice = scene.choices.get(choiceIndex);

        int before = mannerScore.getScore(choice.category);
        mannerScore.changeScore(choice.category, choice.scoreChange);
        int after = mannerScore.getScore(choice.category);

        int actualChange = after - before;

        addChoiceRecord(
            scene.sceneId,
            choice.text,
            choice.category,
            actualChange
        );

        // 해당 선택지에 연결된 분기 반응 대사가 있다면 대기열에 적재
        activeBranchQueue.clear();
        currentBranchScene = null;
        if (!choice.branchScenes.isEmpty()) {
            activeBranchQueue.addAll(choice.branchScenes);
        }

        return new ChoiceResult(
            choice.correct,
            choice.category,
            actualChange,
            mannerScore.getTotalScore(),
            mannerScore.getAverageScore(),
            mannerScore.getRank(),
            choice.explanation
        );
    }

    public boolean hasAnsweredScene(int sceneId) {
        for (ChoiceRecord record : choiceHistory) {
            if (record.sceneId == sceneId) {
                return true;
            }
        }
        return false;
    }

    public void completeMiniGame(int sceneId) {
        completedMiniGames.add(sceneId);
        stopFastForward();
    }

    // ========================================
    // 7. 대화 및 선택 기록
    // ========================================

    public void addDialogueRecord(String speaker, String dialogue) {
        DatingScene scene = getCurrentScene();
        int sceneId = scene == null ? -1 : scene.sceneId;
        dialogueHistory.add(new DialogueRecord(sceneId, speaker, dialogue));
    }

    public void addChoiceRecord(int sceneId, String choiceText,
                                MannerScore.Category category, int scoreChange) {
        choiceHistory.add(new ChoiceRecord(sceneId, choiceText, category, scoreChange));
    }

    public List<DialogueRecord> getDialogueHistory() {
        return Collections.unmodifiableList(new ArrayList<>(dialogueHistory));
    }

    public List<ChoiceRecord> getChoiceHistory() {
        return Collections.unmodifiableList(new ArrayList<>(choiceHistory));
    }

    public void clearCurrentHistory() {
        dialogueHistory.clear();
        choiceHistory.clear();
    }

    // ========================================
    // 8. 일반 빨리감기
    // ========================================

    public void startFastForward() { skipMode = SkipMode.NORMAL; }

    public void stopFastForward() {
        if (skipMode == SkipMode.NORMAL) {
            skipMode = SkipMode.NONE;
        }
    }

    public void toggleFastForward() {
        if (isFastForwarding()) {
            stopFastForward();
        } else {
            startFastForward();
        }
    }

    public boolean isFastForwarding() { return skipMode == SkipMode.NORMAL; }

    public boolean canFastForward(int sceneId) {
        DatingScene scene = findScene(sceneId);
        return scene != null
            && isFastForwarding()
            && !scene.hasMiniGame
            && scene.choices.isEmpty();
    }

    public boolean shouldStopFastForward(boolean hasChoices, boolean hasMiniGame) {
        if (!isFastForwarding()) {
            return false;
        }
        if (hasChoices || hasMiniGame) {
            stopFastForward();
            return true;
        }
        return false;
    }

    public int getDialogueDelay() { return isFastForwarding() ? 50 : 1000; }

    // ========================================
    // 9. DAY 전체 스킵
    // ========================================

    public void startDaySkip() { skipMode = SkipMode.SKIP_DAY; }

    public void stopDaySkip() {
        if (skipMode == SkipMode.SKIP_DAY) {
            skipMode = SkipMode.NONE;
        }
    }

    public boolean isDaySkipping() { return skipMode == SkipMode.SKIP_DAY; }
    public SkipMode getSkipMode() { return skipMode; }

    public boolean skipCurrentDay() {
        DatingScene current = getCurrentScene();
        if (current == null) {
            return false;
        }

        currentBranchScene = null;
        activeBranchQueue.clear();

        int day = current.day;

        for (int i = currentSceneIndex + 1; i < scenes.size(); i++) {
            DatingScene next = scenes.get(i);
            if (next.day != day) {
                currentSceneIndex = i;
                currentDay = next.day;
                skipMode = SkipMode.NONE;
                return true;
            }
        }

        skipMode = SkipMode.NONE;
        return false;
    }

    private DatingScene findScene(int sceneId) {
        for (DatingScene scene : scenes) {
            if (scene.sceneId == sceneId) {
                return scene;
            }
        }
        return null;
    }

    // ========================================
    // 10. 엔딩
    // ========================================

    public EndingType determineEnding() {
        return mannerScore.isConfessionSuccessful() ? EndingType.HAPPY : EndingType.BAD;
    }

    public Ending createEnding() {
        EndingType type = determineEnding();

        if (type == EndingType.HAPPY) {
            return new Ending(
                type,
                "HAPPY ENDING",
                "서연이가 고백을 받아주었습니다. 두 사람의 연애가 시작되었습니다."
            );
        }

        return new Ending(
            type,
            "BAD ENDING",
            "서연이가 고백을 거절했습니다. 두 사람은 친구로 남게 되었습니다."
        );
    }

    // ========================================
    // 11. 장면 데이터
    // ========================================

    public static class DatingScene {
        public final int sceneId;
        public final int day;
        public final String background;
        public final String speaker;
        public final String dialogue;
        public final boolean hasMiniGame;
        public final List<Choice> choices = new ArrayList<>();

        public DatingScene(int sceneId, int day, String background,
                           String speaker, String dialogue, boolean hasMiniGame) {
            this.sceneId = sceneId;
            this.day = day;
            this.background = background;
            this.speaker = speaker;
            this.dialogue = dialogue;
            this.hasMiniGame = hasMiniGame;
        }

        public DatingScene(int sceneId, int day, String background,
                           String speaker, String dialogue) {
            this(sceneId, day, background, speaker, dialogue, false);
        }

        public void addChoice(String text, boolean correct, String explanation,
                              MannerScore.Category category, int scoreChange) {
            choices.add(new Choice(text, correct, explanation, category, scoreChange, Collections.emptyList()));
        }

        // 분기 전용 대사 리스트까지 함께 등록할 수 있는 오버로딩 메서드
        public void addChoice(String text, boolean correct, String explanation,
                              MannerScore.Category category, int scoreChange,
                              List<DatingScene> branchScenes) {
            choices.add(new Choice(text, correct, explanation, category, scoreChange, branchScenes));
        }
    }

    // ========================================
    // 12. 선택지 데이터
    // ========================================

    public static class Choice {
        public final String text;
        public final boolean correct;
        public final String explanation;
        public final MannerScore.Category category;
        public final int scoreChange;
        public final List<DatingScene> branchScenes;

        public Choice(String text, boolean correct, String explanation,
                      MannerScore.Category category, int scoreChange,
                      List<DatingScene> branchScenes) {
            this.text = text;
            this.correct = correct;
            this.explanation = explanation;
            this.category = category;
            this.scoreChange = scoreChange;
            this.branchScenes = branchScenes == null
                ? Collections.emptyList()
                : Collections.unmodifiableList(new ArrayList<>(branchScenes));
        }
    }

    // ========================================
    // 13. 선택 결과 데이터
    // ========================================

    public static class ChoiceResult {
        public final boolean correct;
        public final MannerScore.Category category;
        public final int scoreChange;
        public final int totalScore;
        public final int averageScore;
        public final String rank;
        public final String explanation;

        public ChoiceResult(boolean correct, MannerScore.Category category, int scoreChange,
                            int totalScore, int averageScore, String rank, String explanation) {
            this.correct = correct;
            this.category = category;
            this.scoreChange = scoreChange;
            this.totalScore = totalScore;
            this.averageScore = averageScore;
            this.rank = rank;
            this.explanation = explanation;
        }
    }

    // ========================================
    // 14. 대화 기록
    // ========================================

    public static class DialogueRecord {
        public final int sceneId;
        public final String speaker;
        public final String dialogue;

        public DialogueRecord(int sceneId, String speaker, String dialogue) {
            this.sceneId = sceneId;
            this.speaker = speaker;
            this.dialogue = dialogue;
        }
    }

    // ========================================
    // 15. 선택 기록
    // ========================================

    public static class ChoiceRecord {
        public final int sceneId;
        public final String choiceText;
        public final MannerScore.Category category;
        public final int scoreChange;

        public ChoiceRecord(int sceneId, String choiceText,
                            MannerScore.Category category, int scoreChange) {
            this.sceneId = sceneId;
            this.choiceText = choiceText;
            this.category = category;
            this.scoreChange = scoreChange;
        }
    }

    // ========================================
    // 16. 엔딩 데이터
    // ========================================

    public static class Ending {
        public final EndingType type;
        public final String title;
        public final String description;

        public Ending(EndingType type, String title, String description) {
            this.type = type;
            this.title = title;
            this.description = description;
        }
    }
}