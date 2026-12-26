package GentleProtocol.frontend.day;

import GentleProtocol.backend.service.DayStory;
import GentleProtocol.backend.service.GameManager;
import GentleProtocol.backend.service.MannerScore;
import GentleProtocol.frontend.ClawMachineGame;
import GentleProtocol.frontend.ShootingGame;

import javax.swing.SwingUtilities;
import java.awt.Window;

public class DayScreen extends BaseDayScreen {

    private final int dayNumber;
    private boolean miniGamePlayed = false;
    private boolean miniGameSuccess = false;
    private boolean endingInserted = false;

    public DayScreen(
        int dayNumber,
        String playerName,
        GameManager manager,
        Runnable onDayFinished
    ) {
        this(dayNumber, createConfig(dayNumber), playerName, manager, onDayFinished);
    }

    private DayScreen(
        int dayNumber,
        DayConfig config,
        String playerName,
        GameManager manager,
        Runnable onDayFinished
    ) {
        super(
            config.dayTitle,
            config.closingNarration,
            new DayStory(
                dayNumber,
                config.categories,
                config.correctScores,
                config.wrongScores
            ),
            playerName,
            manager,
            onDayFinished
        );
        this.dayNumber = dayNumber;
    }

    @Override
    protected void onBeforeNextEvent(int finishedEventNumber, Runnable proceed) {
        if (dayNumber == 3 && finishedEventNumber == 3 && !miniGamePlayed) {
            miniGamePlayed = true;
            stopFastForward();
            hideChoices();

            Window owner = SwingUtilities.getWindowAncestor(this);
            ShootingGame shootingGame = new ShootingGame(owner, success -> {
                this.miniGameSuccess = success;
                story.insertMiniGameResult("S3_6_", success ? "_S" : "_F");
                proceed.run();
            });
            shootingGame.setVisible(true);
            return;
        }

        if (dayNumber == 4 && finishedEventNumber == 4 && !miniGamePlayed) {
            miniGamePlayed = true;
            stopFastForward();
            hideChoices();

            Window owner = SwingUtilities.getWindowAncestor(this);
            ClawMachineGame clawGame = new ClawMachineGame(owner, success -> {
                this.miniGameSuccess = success;
                story.insertMiniGameResult("S4_6_", success ? "_S" : "_F");
                proceed.run();
            });
            clawGame.setVisible(true);
            return;
        }

        if (dayNumber == 5 && finishedEventNumber == 1 && !endingInserted) {
            endingInserted = true;
            boolean isHappy = (manager != null && manager.isConfessionSuccessful());
            story.insertEndingBranch(isHappy ? "S5_1_27_1_" : "S5_1_27_2_");
            proceed.run();
            return;
        }

        proceed.run();
    }

    public boolean isMiniGameSuccess() {
        return miniGameSuccess;
    }

    private static class DayConfig {
        final String dayTitle;
        final String closingNarration;
        final MannerScore.Category[] categories;
        final int[] correctScores;
        final int[] wrongScores;

        DayConfig(String dayTitle, String closingNarration,
                  MannerScore.Category[] categories, int[] correctScores, int[] wrongScores) {
            this.dayTitle = dayTitle;
            this.closingNarration = closingNarration;
            this.categories = categories;
            this.correctScores = correctScores;
            this.wrongScores = wrongScores;
        }
    }

    private static DayConfig createConfig(int day) {
        switch (day) {
            case 1:
                return new DayConfig(
                    "DAY 1 · D-4",
                    "서연이와의 첫 번째 데이트가 끝났다. 크리스마스까지 이제 3일 남았다.",
                    new MannerScore.Category[]{
                        MannerScore.Category.TIME,
                        MannerScore.Category.TALKING,
                        MannerScore.Category.CHARM,
                        MannerScore.Category.DINING,
                        MannerScore.Category.TALKING,
                        MannerScore.Category.TIME
                    },
                    new int[]{15, 20, 15, 20, 15, 15},
                    new int[]{-5, -10, -5, -10, -5, -5}
                );

            case 2:
                return new DayConfig(
                    "DAY 2 · D-3",
                    "서연이와의 두 번째 데이트가 끝났다. 크리스마스까지 이제 이틀 남았다.",
                    new MannerScore.Category[]{
                        MannerScore.Category.CARE,
                        MannerScore.Category.DINING,
                        MannerScore.Category.CHARM,
                        MannerScore.Category.TALKING,
                        MannerScore.Category.DINING
                    },
                    new int[]{20, 20, 20, 20, 20},
                    new int[]{-10, -10, -10, -10, -10}
                );

            case 3:
                return new DayConfig(
                    "DAY 3 · D-2",
                    "서연이와의 놀이공원 데이트가 끝났다. 내일은 크리스마스이브다.",
                    new MannerScore.Category[]{
                        MannerScore.Category.CARE, MannerScore.Category.TALKING, MannerScore.Category.DINING,
                        MannerScore.Category.CARE, MannerScore.Category.TIME, MannerScore.Category.TALKING
                    },
                    new int[]{20, 15, 20, 20, 15, 15},
                    new int[]{-10, -5, -10, -10, -5, -5}
                );

            case 4:
                return new DayConfig(
                    "DAY 4 · D-1",
                    "서연이와의 크리스마스이브 데이트가 끝났다. 내일은 드디어 크리스마스다.",
                    new MannerScore.Category[]{
                        MannerScore.Category.TALKING, MannerScore.Category.CARE, MannerScore.Category.DINING,
                        MannerScore.Category.TIME, MannerScore.Category.CHARM
                    },
                    new int[]{15, 20, 20, 15, 20},
                    new int[]{-5, -10, -10, -5, -10}
                );

            case 5:
                return new DayConfig(
                    "DAY 5 · D-DAY",
                    "D-DAY",
                    new MannerScore.Category[0],
                    new int[0],
                    new int[0]
                );

            default:
                throw new IllegalArgumentException("지원하지 않는 DAY 번호: " + day);
        }
    }
}