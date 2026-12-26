package GentleProtocol.backend.service;

import GentleProtocol.backend.repository.StoryLoader;
import GentleProtocol.backend.repository.StoryLoader.*;
import java.util.*;

public class DayStory {

    private final int dayNumber;
    private final DayData data;

    private int eventIndex = 0;
    private int dialogueIndex = 0;
    private final Queue<Scene> branchQueue = new LinkedList<>();
    private Scene currentBranch = null;

    private final MannerScore.Category[] categories;
    private final int[] correctScores;
    private final int[] wrongScores;

    public DayStory(int dayNumber, MannerScore.Category[] categories,
                    int[] correctScores, int[] wrongScores) {
        this.dayNumber = dayNumber;
        this.data = StoryLoader.load(dayNumber);
        this.categories = categories;
        this.correctScores = correctScores;
        this.wrongScores = wrongScores;
    }

    private Scene current() {
        return currentBranch != null ? currentBranch : data.events.get(eventIndex).get(dialogueIndex);
    }

    public String getSpeaker() { return current().speaker; }
    public String getDialogue() { return current().dialogue; }
    public String getBackground() { return current().bg; }

    public void selectChoice(int choiceIdx, int selectedNum) {
        branchQueue.clear();
        currentBranch = null;
        String nextId = data.choices.get(choiceIdx).nextScenes.get(selectedNum - 1);
        Scene cursor = data.allScenes.get(nextId);
        while (cursor != null && cursor.isBranch) {
            branchQueue.add(cursor);
            cursor = data.allScenes.get(cursor.nextId);
        }
    }

    public boolean nextDialogue() {
        if (!branchQueue.isEmpty()) {
            currentBranch = branchQueue.poll();
            return true;
        }
        if (currentBranch != null) {
            currentBranch = null;
            return false;
        }
        if (dialogueIndex < data.events.get(eventIndex).size() - 1) {
            dialogueIndex++;
            return true;
        }
        return false;
    }

    public boolean nextEvent() {
        currentBranch = null;
        branchQueue.clear();
        if (eventIndex < data.events.size() - 1) {
            eventIndex++;
            dialogueIndex = 0;
            return true;
        }
        return false;
    }

    public int getCurrentEventNumber() {
        List<Scene> currentList = data.events.get(eventIndex);
        if (currentList.isEmpty()) {
            return eventIndex + 1;
        }
        String[] tokens = currentList.get(0).id.split("_");
        return Integer.parseInt(tokens[1]);
    }

    public void insertMiniGameResult(String eventPrefix, String suffix) {
        List<Scene> bonus = new ArrayList<>();
        for (Scene s : data.allScenes.values()) {
            if (s.id.startsWith(eventPrefix) && s.id.endsWith(suffix)) {
                bonus.add(s);
            }
        }
        if (!bonus.isEmpty()) {
            data.events.add(eventIndex + 1, bonus);
        }
    }

    public void insertEndingBranch(String prefix) {
        List<Scene> endingScenes = new ArrayList<>();
        for (Scene s : data.allScenes.values()) {
            if (s.id.startsWith(prefix)) {
                endingScenes.add(s);
            }
        }
        if (!endingScenes.isEmpty()) {
            data.events.add(eventIndex + 1, endingScenes);
        }
    }

    public boolean hasNextDialogue() {
        if (!branchQueue.isEmpty()) return true;
        if (currentBranch != null) return false;
        return dialogueIndex < data.events.get(eventIndex).size() - 1;
    }

    public boolean hasNextEvent() { return eventIndex < data.events.size() - 1; }
    public boolean isLastDialogue() { return !hasNextDialogue(); }
    public boolean hasChoices() { return currentBranch == null && getCurrentChoiceIndex() != -1; }
    public boolean hasMiniGame() { return dayNumber == 3 || dayNumber == 4; }
    public boolean shouldStopFastForward() { return isLastDialogue() && hasChoices(); }

    public int getEventIndex() { return eventIndex; }
    public int getDialogueIndex() { return dialogueIndex; }
    public int getDayNumber() { return dayNumber; }
    public int getEventCount() { return data.events.size(); }
    public int getChoiceCount() { return data.choices.size(); }
    public int getSceneId() { return dayNumber * 100 + eventIndex + 1; }

    public int getCurrentChoiceIndex() { return data.choiceEventIndexes.indexOf(eventIndex); }
    public String[] getChoices(int idx) { return data.choices.get(idx).options.toArray(new String[0]); }
    public boolean isCorrect(int idx, int num) { return num == data.choices.get(idx).correctNum; }
    public int getCorrectAnswer(int idx) { return data.choices.get(idx).correctNum; }
    public String getExplanation(int idx) { return data.choices.get(idx).explanation; }
    public MannerScore.Category getCategory(int idx) { return categories[idx]; }

    public int getScoreChange(int idx, int num) {
        return isCorrect(idx, num) ? correctScores[idx] : wrongScores[idx];
    }

    public void applyMannerScore(GameManager manager, int idx, int num) {
        manager.changeMannerScore(getCategory(idx), getScoreChange(idx, num));
    }

    public void resetStory() {
        eventIndex = 0;
        dialogueIndex = 0;
        currentBranch = null;
        branchQueue.clear();
    }

    public void setPosition(int eventIdx, int dialogueIdx) {
        this.eventIndex = eventIdx;
        this.dialogueIndex = dialogueIdx;
        this.currentBranch = null;
        this.branchQueue.clear();
    }

    public void registerScenes(GameManager manager) {
        for (int e = 0; e < data.events.size(); e++) {
            List<Scene> list = data.events.get(e);
            for (int d = 0; d < list.size(); d++) {
                Scene s = list.get(d);
                int id = dayNumber * 10000 + (e + 1) * 100 + d;
                GameManager.DatingScene ds = new GameManager.DatingScene(id, dayNumber, s.bg, s.speaker, s.dialogue);

                if (d == list.size() - 1) {
                    int cIdx = data.choiceEventIndexes.indexOf(e);
                    if (cIdx != -1) {
                        Choice c = data.choices.get(cIdx);
                        List<GameManager.DatingScene> branchList = new ArrayList<>();

                        for (int o = 0; o < c.options.size(); o++) {
                            int num = o + 1;
                            branchList.clear();

                            Scene cursor = data.allScenes.get(c.nextScenes.get(o));
                            int branchSeq = 1;
                            while (cursor != null && cursor.isBranch) {
                                int branchId = id * 100 + num * 10 + branchSeq++;
                                branchList.add(new GameManager.DatingScene(
                                    branchId, dayNumber, cursor.bg, cursor.speaker, cursor.dialogue
                                ));
                                cursor = data.allScenes.get(cursor.nextId);
                            }

                            ds.addChoice(
                                c.options.get(o),
                                isCorrect(cIdx, num),
                                c.explanation,
                                categories[cIdx],
                                getScoreChange(cIdx, num),
                                branchList
                            );
                        }
                    }
                }
                manager.addScene(ds);
            }
        }
    }
}