package GentleProtocol.frontend.day;

import GentleProtocol.backend.service.DayStory;
import GentleProtocol.backend.service.GameManager;
import GentleProtocol.backend.service.MannerScore;
import GentleProtocol.frontend.GamePopup;
import GentleProtocol.frontend.GameScreen;

public abstract class BaseDayScreen extends GameScreen {

    protected final DayStory story;
    protected final GameManager manager;
    protected final String playerName;
    protected final Runnable onDayFinished;
    private final String closingNarration;

    private boolean choiceShown = false;
    private boolean branchPlaying = false;
    private boolean dayFinished = false;
    private boolean dayCompleted = false;

    protected BaseDayScreen(
        String dayTitle,
        String closingNarration,
        DayStory story,
        String playerName,
        GameManager manager,
        Runnable onDayFinished
    ) {
        this.story = story;
        this.playerName = playerName;
        this.manager = manager;
        this.onDayFinished = onDayFinished;
        this.closingNarration = closingNarration;

        setDay(dayTitle);
        showCurrentEvent();

        setNextAction(this::nextStory);
        setDaySkipAction(this::finishDayImmediately);
    }

    protected void showCurrentEvent() {
        choiceShown = false;
        branchPlaying = false;

        setBackgroundImage(story.getBackground());
        showDialogue();
    }

    protected void showDialogue() {
        String speaker = story.getSpeaker();
        if ("주인공".equals(speaker)) {
            speaker = playerName;
        }
        setDialogue(speaker, story.getDialogue());
    }

    private void nextStory() {
        if (choiceShown || dayFinished) {
            return;
        }

        if (story.nextDialogue()) {
            setBackgroundImage(story.getBackground());
            showDialogue();
            return;
        }

        if (branchPlaying) {
            branchPlaying = false;
            triggerAfterEvent();
            return;
        }

        int choiceIndex = story.getCurrentChoiceIndex();
        if (choiceIndex >= 0) {
            showEventChoices(choiceIndex);
        } else {
            triggerAfterEvent();
        }
    }

    private void triggerAfterEvent() {
        int finishedEventNum = story.getCurrentEventNumber();
        onBeforeNextEvent(finishedEventNum, this::moveToNextEvent);
    }

    protected void onBeforeNextEvent(int finishedEventNumber, Runnable proceed) {
        proceed.run();
    }

    protected void moveToNextEvent() {
        if (dayFinished) {
            return;
        }

        choiceShown = false;
        branchPlaying = false;
        hideChoices();

        if (story.nextEvent()) {
            showCurrentEvent();
        } else {
            finishDay();
        }
    }

    private void showEventChoices(int choiceIndex) {
        stopFastForward();
        choiceShown = true;

        showChoices(
            story.getChoices(choiceIndex),
            selectedNumber -> {
                if (dayFinished || !choiceShown) {
                    return;
                }

                choiceShown = false;
                hideChoices();

                boolean correct = story.isCorrect(choiceIndex, selectedNumber);
                MannerScore.Category category = story.getCategory(choiceIndex);

                int actualChange = 0;
                if (manager != null) {
                    int beforeScore = manager.getMannerScore(category);
                    story.applyMannerScore(manager, choiceIndex, selectedNumber);
                    actualChange = manager.getMannerScore(category) - beforeScore;

                    manager.addChoiceRecord(
                        story.getSceneId(),
                        story.getChoices(choiceIndex)[selectedNumber - 1],
                        category,
                        actualChange
                    );
                }

                GamePopup.showAffection(
                    this,
                    correct,
                    0,
                    story.getExplanation(choiceIndex)
                );

                story.selectChoice(choiceIndex, selectedNumber);

                if (story.nextDialogue()) {
                    branchPlaying = true;
                    setBackgroundImage(story.getBackground());
                    showDialogue();
                } else {
                    triggerAfterEvent();
                }
            }
        );
    }

    private void finishDay() {
        if (dayFinished) {
            return;
        }

        dayFinished = true;
        stopFastForward();
        hideChoices();

        if (closingNarration != null && !closingNarration.isEmpty()) {
            setDialogue("나레이션", closingNarration);
            setNextAction(this::completeDay);
        } else {
            completeDay();
        }
    }

    private void finishDayImmediately() {
        if (dayFinished || dayCompleted) {
            return;
        }

        dayFinished = true;
        stopFastForward();
        hideChoices();
        completeDay();
    }

    private void completeDay() {
        if (dayCompleted) {
            return;
        }

        dayCompleted = true;
        stopFastForward();
        setDaySkipEnabled(false);

        if (onDayFinished != null) {
            onDayFinished.run();
        }
    }

    public int getTotalMannerScore() {
        return manager == null ? 0 : manager.getTotalMannerScore();
    }

    public int getAverageMannerScore() {
        return manager == null ? 0 : manager.getAverageMannerScore();
    }

    public String getMannerRank() {
        return manager == null ? "D" : manager.getMannerRank();
    }
}