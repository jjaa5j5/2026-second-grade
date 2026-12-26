
package GentleProtocol.frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

public class ClawMachineGame extends JDialog {

    private final Consumer<Boolean> onFinished;
    private final GamePanel gamePanel;
    private final Timer timer;

    private static final int WIDTH = 760;
    private static final int HEIGHT = 500;

    private static final int MIN_X = 100;
    private static final int MAX_X = 660;
    private static final int CLAW_STEP = 20;

    private static final int TOY_X = 470;
    private static final int TOY_Y = 325;

    private int clawX = 260;
    private int clawY = 130;

    private int attempts = 3;

    private boolean movingDown = false;
    private boolean movingUp = false;
    private boolean carryingToy = false;
    private boolean success = false;
    private boolean finished = false;
    private boolean callbackSent = false;

    private String message = "방향키로 이동하고 SPACE로 집게를 내리세요!";

    public ClawMachineGame(
            Window owner,
            Consumer<Boolean> onFinished) {

        super(
            owner,
            "크리스마스 인형뽑기",
            ModalityType.APPLICATION_MODAL
        );

        this.onFinished = onFinished;

        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(
            new Dimension(WIDTH, HEIGHT)
        );

        setContentPane(gamePanel);

        setDefaultCloseOperation(
            JDialog.DO_NOTHING_ON_CLOSE
        );

        setupKeys();

        timer = new Timer(16, e -> updateGame());

        addWindowListener(new WindowAdapter() {

            @Override
            public void windowOpened(WindowEvent e) {
                timer.start();
                gamePanel.requestFocusInWindow();
            }

            @Override
            public void windowClosing(WindowEvent e) {
                requestExit();
            }
        });

        pack();
        setResizable(false);
        setLocationRelativeTo(owner);
    }

    private void setupKeys() {

        InputMap input = gamePanel.getInputMap(
            JComponent.WHEN_IN_FOCUSED_WINDOW
        );

        ActionMap actions = gamePanel.getActionMap();

        input.put(
            KeyStroke.getKeyStroke("LEFT"),
            "left"
        );

        input.put(
            KeyStroke.getKeyStroke("RIGHT"),
            "right"
        );

        input.put(
            KeyStroke.getKeyStroke("SPACE"),
            "drop"
        );

        input.put(
            KeyStroke.getKeyStroke("ESCAPE"),
            "exit"
        );

        actions.put("left", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveClaw(-CLAW_STEP);
            }
        });

        actions.put("right", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                moveClaw(CLAW_STEP);
            }
        });

        actions.put("drop", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                dropClaw();
            }
        });

        actions.put("exit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                requestExit();
            }
        });
    }

    private void moveClaw(int amount) {

        if (finished || movingDown || movingUp) {
            return;
        }

        clawX += amount;

        if (clawX < MIN_X) {
            clawX = MIN_X;
        }

        if (clawX > MAX_X) {
            clawX = MAX_X;
        }

        gamePanel.repaint();
    }

    private void dropClaw() {

        if (finished || movingDown || movingUp
                || attempts <= 0) {
            return;
        }

        attempts--;

        movingDown = true;

        message = "집게가 내려갑니다!";

        gamePanel.repaint();
    }

    private void updateGame() {

        if (finished) {
            return;
        }

        if (movingDown) {

            clawY += 6;

            if (clawY >= 290) {

                clawY = 290;
                movingDown = false;
                movingUp = true;

                // 인형 중심에 충분히 가까우면 성공
                carryingToy =
                    Math.abs(clawX - TOY_X) <= 35;

                message = carryingToy
                    ? "성공! 인형을 잡았어요!"
                    : "아쉽게 인형을 놓쳤어요!";
            }
        }

        else if (movingUp) {

            clawY -= 6;

            if (clawY <= 130) {

                clawY = 130;
                movingUp = false;

                if (carryingToy) {

                    success = true;
                    finishGame();

                } else if (attempts == 0) {

                    finishGame();

                } else {

                    message =
                        "다시 도전하세요! 남은 기회: "
                        + attempts + "번";
                }
            }
        }

        gamePanel.repaint();
    }

    private void finishGame() {

        if (finished) {
            return;
        }

        finished = true;
        timer.stop();

        String resultMessage = success
            ? "인형뽑기 성공!\n서연이에게 토끼 인형을 선물합니다."
            : "인형뽑기 실패!\n아쉽지만 서연이는 즐거워합니다.";

        SwingUtilities.invokeLater(() -> {

            JOptionPane.showMessageDialog(
                this,
                resultMessage,
                "인형뽑기 결과",
                JOptionPane.INFORMATION_MESSAGE
            );

            closeGame(success);
        });
    }

    private void requestExit() {

        if (finished) {
            return;
        }

        int answer = JOptionPane.showConfirmDialog(
            this,
            "인형뽑기를 종료할까요?\n"
            + "종료하면 실패로 처리됩니다.",
            "게임 종료",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {

            finished = true;
            timer.stop();

            closeGame(false);
        }
    }

    private void closeGame(boolean result) {

        if (callbackSent) {
            return;
        }

        callbackSent = true;
        timer.stop();
        dispose();

        if (onFinished != null) {
            onFinished.accept(result);
        }
    }

    // =====================================
    // 게임 화면 그리기
    // =====================================

    private class GamePanel extends JPanel {

        public GamePanel() {
            setFocusable(true);
            setBackground(new Color(35, 27, 58));
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g =
                (Graphics2D) graphics.create();

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            GradientPaint background = new GradientPaint(
                0, 0, new Color(40, 30, 70),
                0, HEIGHT, new Color(92, 49, 84)
            );

            g.setPaint(background);
            g.fillRect(0, 0, WIDTH, HEIGHT);

            // 제목
            g.setColor(new Color(255, 221, 180));
            g.setFont(new Font(
                "맑은 고딕", Font.BOLD, 28
            ));

            drawCentered(
                g,
                "CHRISTMAS CLAW MACHINE",
                WIDTH / 2,
                42
            );

            // 남은 횟수
            g.setColor(Color.WHITE);
            g.setFont(new Font(
                "맑은 고딕", Font.BOLD, 18
            ));

            g.drawString(
                "남은 기회: " + attempts + "번",
                35, 80
            );

            // 인형뽑기 기계 유리
            g.setColor(new Color(220, 185, 220));
            g.setStroke(new BasicStroke(5));

            g.drawRoundRect(
                70, 100, 620, 300, 18, 18
            );

            g.setColor(new Color(46, 62, 94));
            g.fillRoundRect(
                77, 107, 606, 286, 12, 12
            );

            // 기계 바닥
            g.setColor(new Color(210, 126, 163));
            g.fillRect(78, 362, 604, 30);

            // 장식용 인형
            drawBear(g, 180, 320, new Color(250, 190, 210));
            drawBear(g, 330, 320, new Color(190, 210, 250));
            drawBear(g, 590, 320, new Color(245, 218, 173));

            // 목표 토끼 인형
            if (!carryingToy && !success) {
                drawRabbit(g, TOY_X, TOY_Y);
            }

            // 집게 레일
            g.setColor(new Color(205, 210, 225));
            g.setStroke(new BasicStroke(5));

            g.drawLine(95, 125, 665, 125);

            // 집게 줄
            g.setColor(new Color(235, 224, 184));
            g.setStroke(new BasicStroke(4));

            g.drawLine(
                clawX, 125,
                clawX, clawY
            );

            // 집게
            drawClaw(g, clawX, clawY);

            // 집게가 인형을 잡은 경우
            if (carryingToy) {
                drawRabbit(g, clawX, clawY + 48);
            }

            // 하단 안내
            g.setColor(Color.WHITE);
            g.setFont(new Font(
                "맑은 고딕", Font.BOLD, 17
            ));

            drawCentered(
                g, message, WIDTH / 2, 435
            );

            g.setFont(new Font(
                "맑은 고딕", Font.PLAIN, 15
            ));

            drawCentered(
                g,
                "← → : 집게 이동     SPACE : 집게 내리기     ESC : 종료",
                WIDTH / 2,
                470
            );

            g.dispose();
        }

        private void drawClaw(
                Graphics2D g, int x, int y) {

            g.setColor(new Color(215, 220, 230));
            g.setStroke(new BasicStroke(5));

            g.fillRoundRect(
                x - 18, y - 8, 36, 20, 8, 8
            );

            g.drawLine(x - 15, y + 8, x - 30, y + 35);
            g.drawLine(x + 15, y + 8, x + 30, y + 35);

            g.drawLine(x - 30, y + 35, x - 17, y + 44);
            g.drawLine(x + 30, y + 35, x + 17, y + 44);
        }

        private void drawBear(
                Graphics2D g,
                int x, int y,
                Color color) {

            g.setColor(color);

            g.fillOval(x - 28, y - 35, 56, 56);
            g.fillOval(x - 30, y - 42, 22, 22);
            g.fillOval(x + 8, y - 42, 22, 22);

            g.setColor(new Color(50, 43, 55));
            g.fillOval(x - 12, y - 15, 5, 5);
            g.fillOval(x + 7, y - 15, 5, 5);

            g.fillOval(x - 3, y - 5, 6, 5);
        }

        private void drawRabbit(
                Graphics2D g, int x, int y) {

            g.setColor(new Color(255, 246, 239));

            // 긴 귀
            g.fillOval(x - 23, y - 66, 18, 55);
            g.fillOval(x + 5, y - 66, 18, 55);

            // 얼굴
            g.fillOval(x - 32, y - 35, 64, 58);

            // 몸통
            g.fillOval(x - 26, y + 12, 52, 36);

            // 눈
            g.setColor(new Color(60, 48, 55));
            g.fillOval(x - 13, y - 13, 6, 7);
            g.fillOval(x + 7, y - 13, 6, 7);

            // 코
            g.setColor(new Color(238, 155, 174));
            g.fillOval(x - 4, y - 3, 8, 6);

            // 리본
            g.setColor(new Color(245, 156, 188));
            g.fillOval(x - 20, y + 16, 20, 14);
            g.fillOval(x, y + 16, 20, 14);
            g.fillOval(x - 5, y + 19, 10, 10);
        }

        private void drawCentered(
                Graphics2D g,
                String text,
                int centerX,
                int y) {

            FontMetrics fm = g.getFontMetrics();

            g.drawString(
                text,
                centerX - fm.stringWidth(text) / 2,
                y
            );
        }
    }
}
