
package GentleProtocol.frontend;

import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import java.util.function.Consumer;

public class ShootingGame extends JDialog {

    private final Consumer<Boolean> onFinished;
    private final GamePanel gamePanel;
    private final Timer timer;

    private int bullets = 5;
    private int hits = 0;

    private double targetX = 0.15;
    private double speed = 0.008;
    private int direction = 1;

    private boolean finished = false;
    private boolean callbackSent = false;

    private String message = "과녁이 중앙에 왔을 때 발사하세요!";
    private int flashFrames = 0;

    public ShootingGame(Window owner,
                        Consumer<Boolean> onFinished) {

        super(owner, "놀이공원 사격 게임",
              ModalityType.APPLICATION_MODAL);

        this.onFinished = onFinished;

        gamePanel = new GamePanel();
        gamePanel.setPreferredSize(new Dimension(760, 470));

        setContentPane(gamePanel);
        setDefaultCloseOperation(JDialog.DO_NOTHING_ON_CLOSE);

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

        input.put(KeyStroke.getKeyStroke("SPACE"), "shoot");

        actions.put("shoot", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                shoot();
            }
        });

        input.put(KeyStroke.getKeyStroke("ESCAPE"), "exit");

        actions.put("exit", new AbstractAction() {
            @Override
            public void actionPerformed(ActionEvent e) {
                requestExit();
            }
        });
    }

    private void updateGame() {

        if (finished) {
            return;
        }

        targetX += speed * direction;

        if (targetX >= 0.88) {
            targetX = 0.88;
            direction = -1;
        }

        if (targetX <= 0.12) {
            targetX = 0.12;
            direction = 1;
        }

        if (flashFrames > 0) {
            flashFrames--;
        }

        gamePanel.repaint();
    }

    private void shoot() {

        if (finished || bullets <= 0) {
            return;
        }

        bullets--;
        flashFrames = 7;

        double distance = Math.abs(targetX - 0.5);

        if (distance <= 0.065) {
            hits++;
            message = "명중! 잘했어요!";
        } else {
            message = "아쉽게 빗나갔어요!";
        }

        speed = Math.min(0.014, speed + 0.001);

        gamePanel.repaint();

        if (hits >= 3 || bullets == 0) {
            finishGame();
        }
    }

    private void finishGame() {

        if (finished) {
            return;
        }

        finished = true;
        timer.stop();

        boolean success = hits >= 3;

        message = success
            ? "성공! 곰 인형을 획득했습니다!"
            : "아쉽게 실패했습니다!";

        gamePanel.repaint();

        SwingUtilities.invokeLater(() -> {

            JOptionPane.showMessageDialog(
                this,
                message + "\n명중: " + hits + "발",
                "사격 결과",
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
            "사격 게임을 종료할까요?\n종료하면 실패로 처리됩니다.",
            "게임 종료",
            JOptionPane.YES_NO_OPTION
        );

        if (answer == JOptionPane.YES_OPTION) {
            finished = true;
            timer.stop();
            closeGame(false);
        }
    }

    private void closeGame(boolean success) {

        if (callbackSent) {
            return;
        }

        callbackSent = true;
        timer.stop();
        dispose();

        if (onFinished != null) {
            onFinished.accept(success);
        }
    }

    private class GamePanel extends JPanel {

        public GamePanel() {
            setBackground(new Color(24, 33, 53));
            setFocusable(true);
        }

        @Override
        protected void paintComponent(Graphics graphics) {

            super.paintComponent(graphics);

            Graphics2D g = (Graphics2D) graphics.create();

            g.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            int w = getWidth();
            int h = getHeight();

            GradientPaint background = new GradientPaint(
                0, 0, new Color(28, 40, 65),
                0, h, new Color(63, 39, 58)
            );

            g.setPaint(background);
            g.fillRect(0, 0, w, h);

            g.setColor(new Color(255, 222, 156));
            g.setFont(new Font("맑은 고딕", Font.BOLD, 27));

            drawCentered(g, "CARNIVAL SHOOTING", w / 2, 48);

            g.setColor(Color.WHITE);
            g.setFont(new Font("맑은 고딕", Font.BOLD, 18));

            g.drawString("남은 탄환: " + bullets + "발", 42, 95);
            g.drawString("명중: " + hits + " / 3", w - 170, 95);

            g.setColor(new Color(217, 171, 94));
            g.setStroke(new BasicStroke(5));

            g.drawRoundRect(35, 115, w - 70, 250, 20, 20);

            g.setColor(new Color(40, 55, 76));
            g.fillRoundRect(42, 122, w - 84, 236, 15, 15);

            int targetCenterX = (int) (targetX * w);
            int targetCenterY = 235;

            g.setColor(new Color(145, 150, 165));
            g.setStroke(new BasicStroke(5));

            g.drawLine(
                targetCenterX, targetCenterY + 42,
                targetCenterX, 348
            );

            drawTarget(g, targetCenterX, targetCenterY);

            int aimX = w / 2;
            int aimY = targetCenterY;

            g.setColor(new Color(255, 223, 109));
            g.setStroke(new BasicStroke(3));

            g.drawOval(aimX - 12, aimY - 12, 24, 24);

            g.drawLine(aimX - 30, aimY, aimX - 15, aimY);
            g.drawLine(aimX + 15, aimY, aimX + 30, aimY);
            g.drawLine(aimX, aimY - 30, aimX, aimY - 15);
            g.drawLine(aimX, aimY + 15, aimX, aimY + 30);

            if (flashFrames > 0) {
                g.setColor(new Color(255, 239, 156, 120));
                g.fillOval(aimX - 38, aimY - 38, 76, 76);
            }

            g.setColor(Color.WHITE);
            g.setFont(new Font("맑은 고딕", Font.BOLD, 17));

            drawCentered(g, message, w / 2, 404);

            g.setColor(new Color(204, 205, 218));
            g.setFont(new Font("맑은 고딕", Font.PLAIN, 14));

            drawCentered(
                g,
                "SPACE: 발사     ESC: 종료",
                w / 2,
                437
            );

            g.dispose();
        }

        private void drawTarget(Graphics2D g, int x, int y) {

            g.setColor(new Color(246, 231, 201));
            g.fillOval(x - 42, y - 42, 84, 84);

            g.setColor(new Color(199, 71, 85));
            g.fillOval(x - 32, y - 32, 64, 64);

            g.setColor(new Color(246, 231, 201));
            g.fillOval(x - 21, y - 21, 42, 42);

            g.setColor(new Color(199, 71, 85));
            g.fillOval(x - 10, y - 10, 20, 20);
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
