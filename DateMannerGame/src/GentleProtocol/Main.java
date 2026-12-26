package GentleProtocol;


import GentleProtocol.backend.service.GameManager;
import GentleProtocol.frontend.GamePopup;
import GentleProtocol.frontend.GameScreen;
import GentleProtocol.frontend.ResultScreen;
import GentleProtocol.frontend.StartScreen;
import GentleProtocol.frontend.day.DayScreen;
import GentleProtocol.frontend.day.PrologueScreen;

import java.awt.Dimension;
import javax.swing.JFrame;
import javax.swing.JPanel;
import javax.swing.SwingUtilities;

public class Main extends JFrame {

    private String lastName = "";
    private String firstName = "";

    private final GameManager manager;

    public Main() {
        manager = new GameManager();

        setTitle("크리스마스까지 D-5");
        setSize(1280, 720);
        setMinimumSize(new Dimension(960, 540));
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLocationRelativeTo(null);

        showStartScreen();

        setVisible(true);
    }

    private void showStartScreen() {
        StartScreen startScreen = new StartScreen(
            (last, first) -> {
                lastName = last;
                firstName = first;

                manager.startNewGame(getPlayerName());
                showPrologueScreen();
            }
        );

        changeScreen(startScreen);
        setTitle("크리스마스까지 D-5");
    }

    private String getPlayerName() {
        return lastName + firstName;
    }

    private void showPrologueScreen() {
        PrologueScreen prologueScreen = new PrologueScreen(
            getPlayerName(),
            () -> startDay(1)
        );

        changeScreen(prologueScreen);
    }

    private void startDay(int day) {
        if (day > 4) {
            showDay5Screen();
            return;
        }

        int dDay = 5 - day;
        String subtitle = "크리스마스까지 D-" + dDay;

        GamePopup.showDayStart(
            this,
            "DAY " + day,
            subtitle,
            () -> {
                manager.moveToDay(day);

                DayScreen dayScreen = new DayScreen(
                    day,
                    getPlayerName(),
                    manager,
                    () -> showResultScreen(day, () -> startDay(day + 1))
                );

                changeScreen(dayScreen);
                setTitle(subtitle);
            }
        );
    }

    private void showDay5Screen() {
        GamePopup.showDayStart(
            this,
            "DAY 5",
            "크리스마스 D-DAY",
            () -> {
                manager.moveToDay(5);

                DayScreen day5Screen = new DayScreen(
                    5,
                    getPlayerName(),
                    manager,
                    () -> {
                        manager.completeGame();
                        showResultScreen(5, () -> showFinalScreen());
                    }
                );

                changeScreen(day5Screen);
                setTitle("크리스마스 D-DAY");
            }
        );
    }

    private void showResultScreen(int day, Runnable onContinue) {
        ResultScreen resultScreen = new ResultScreen(manager, day, onContinue);
        changeScreen(resultScreen);
        setTitle("DAY " + day + " · 매너 평가");
    }

    private void showFinalScreen() {
        manager.resetGame();
        lastName = "";
        firstName = "";
        showStartScreen();
    }

    private void changeScreen(JPanel screen) {
        if (getContentPane() instanceof GameScreen) {
            GameScreen oldScreen = (GameScreen) getContentPane();
            oldScreen.stopFastForward();
        }

        setContentPane(screen);
        revalidate();
        repaint();
        screen.requestFocusInWindow();
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(() -> new Main());
    }
}