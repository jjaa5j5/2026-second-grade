
package GentleProtocol.frontend;

import GentleProtocol.backend.service.GameManager;
import GentleProtocol.backend.service.MannerScore;
import GentleProtocol.frontend.EndingFeedbackPanel;

import javax.swing.*;
import java.awt.*;
import java.awt.geom.Path2D;
import java.io.File;

public class ResultScreen extends JPanel {

    private final GameManager manager;
    private final int day;
    private final Runnable onContinue;

    private Image backgroundImage;
    private JButton continueButton;
    // 최종 피드백
    private EndingFeedbackPanel feedbackPanel;

    private static final int IMAGE_WIDTH = 1648;
    private static final int IMAGE_HEIGHT = 928;

    private final MannerScore.Category[] categories = {
        MannerScore.Category.TALKING,
        MannerScore.Category.CARE,
        MannerScore.Category.DINING,
        MannerScore.Category.TIME,
        MannerScore.Category.CHARM
    };

    private final String[] categoryNames = {
        "대화 및 진솔성",
        "배려 및 센스",
        "식사 및 교차 지불",
        "시간 및 경계 존중",
        "매력 및 애정 표현"
    };

    private final Color goldColor = new Color(255, 219, 145);
    private final Color whiteColor = new Color(255, 250, 238);

    public ResultScreen(
        GameManager manager,
        int day,
        Runnable onContinue
    ) {
        this.manager = manager;
        this.day = day;
        this.onContinue = onContinue;

        setLayout(null);
        setBackground(new Color(18, 24, 43));

        loadBackgroundImage();
        createContinueButton();

        // 일별 피드백
        java.util.List<String> feedbackLines =
            java.util.Arrays.asList(
                "DAY " + day
                    + "에 함께 보낸 시간을 돌아볼까?",
                "오늘 내가 이야기할 때 끝까지 들어줬으면 좋겠다고 느꼈어.",
                "서로의 마음을 조금 더 이해할 수 있으면 좋겠어."
            );

        feedbackPanel = new EndingFeedbackPanel(
            feedbackLines,
            onContinue
        );

        add(feedbackPanel);

        continueButton.setVisible(false);

        updateButtonPosition();
        //

        addComponentListener(new java.awt.event.ComponentAdapter() {
            @Override
            public void componentResized(java.awt.event.ComponentEvent e) {
                updateButtonPosition();
            }
        });
    }

    private void loadBackgroundImage() {
        File file = new File("images/Day_ending.png");

        if (file.exists()) {
            backgroundImage = new ImageIcon(
                file.getAbsolutePath()
            ).getImage();
        } else {
            System.out.println(
                "평가 화면 이미지가 없습니다: "
                + file.getAbsolutePath()
            );
        }
    }

    private void createContinueButton() {
        continueButton = new JButton(
            day == 5 ? "결과 확인 완료" : "다음 DAY"
        );

        continueButton.setFont(
            new Font("맑은 고딕", Font.BOLD, 17)
        );
        continueButton.setForeground(new Color(38, 32, 42));
        continueButton.setBackground(new Color(245, 202, 113));
        continueButton.setFocusPainted(false);
        continueButton.setBorderPainted(false);

        continueButton.setCursor(
            Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)
        );

        continueButton.addActionListener(e -> {
            if (onContinue != null) {
                onContinue.run();
            }
        });

        add(continueButton);
        updateButtonPosition();
    }

    @Override
    protected void paintComponent(Graphics graphics) {
        super.paintComponent(graphics);

        Graphics2D g = (Graphics2D) graphics.create();

        g.setRenderingHint(
            RenderingHints.KEY_ANTIALIASING,
            RenderingHints.VALUE_ANTIALIAS_ON
        );

        g.setRenderingHint(
            RenderingHints.KEY_TEXT_ANTIALIASING,
            RenderingHints.VALUE_TEXT_ANTIALIAS_ON
        );

        if (backgroundImage != null) {
            g.drawImage(
                backgroundImage,
                0, 0,
                getWidth(), getHeight(),
                this
            );
        }

        double scaleX = getWidth() / (double) IMAGE_WIDTH;
        double scaleY = getHeight() / (double) IMAGE_HEIGHT;

        g.scale(scaleX, scaleY);

        drawDayTitle(g);
        drawRadarScore(g);
        drawRank(g);
        drawScoreBars(g);

        g.dispose();
    }

    // DAY 제목
    private void drawDayTitle(Graphics2D g) {
        g.setFont(new Font("맑은 고딕", Font.BOLD, 29));
        g.setColor(goldColor);

        drawCenteredText(
            g,
            "DAY " + day + " · 데이트 매너 평가",
            350,
            75
        );
    }

    // 오각형 레이더 점수 그래프
    // 영어 영역 이름은 배경 이미지에 이미 포함되어 있음
    private void drawRadarScore(Graphics2D g) {
        double centerX = 345;
        double centerY = 373;
        double radius = 191;

        Path2D scorePolygon = new Path2D.Double();

        for (int i = 0; i < 5; i++) {
            int score = manager.getMannerScore(categories[i]);
            double ratio = Math.max(0, Math.min(100, score)) / 100.0;

            double angle = -Math.PI / 2
                + i * 2 * Math.PI / 5;

            double x = centerX
                + radius * ratio * Math.cos(angle);

            double y = centerY
                + radius * ratio * Math.sin(angle);

            if (i == 0) {
                scorePolygon.moveTo(x, y);
            } else {
                scorePolygon.lineTo(x, y);
            }
        }

        scorePolygon.closePath();

        g.setColor(new Color(255, 219, 145, 75));
        g.fill(scorePolygon);

        g.setColor(goldColor);
        g.setStroke(new BasicStroke(3f));
        g.draw(scorePolygon);

        for (int i = 0; i < 5; i++) {
            int score = manager.getMannerScore(categories[i]);
            double ratio = Math.max(0, Math.min(100, score)) / 100.0;

            double angle = -Math.PI / 2
                + i * 2 * Math.PI / 5;

            int x = (int) (
                centerX + radius * ratio * Math.cos(angle)
            );

            int y = (int) (
                centerY + radius * ratio * Math.sin(angle)
            );

            g.setColor(whiteColor);
            g.fillOval(x - 5, y - 5, 10, 10);
        }
    }

    // 종합 랭크
    private void drawRank(Graphics2D g) {
        String rank = manager.getMannerRank();

        int rankCenterX = 760;
        int rankCenterY = 282;

        g.setFont(new Font("맑은 고딕", Font.BOLD, 110));
        g.setColor(goldColor);

        FontMetrics metrics = g.getFontMetrics();

        int textWidth = metrics.stringWidth(rank);
        int textHeight = metrics.getAscent();

        g.drawString(
            rank,
            rankCenterX - textWidth / 2,
            rankCenterY + textHeight / 3
        );
    }

    // 5개 평가 점수 막대
    private void drawScoreBars(Graphics2D g) {
        int barX = 585;
        int barWidth = 277;
        int barHeight = 24;

        // 다섯 막대 모두 일정한 간격
        int startY = 435;
        int barGap = 37;

        for (int i = 0; i < 5; i++) {
            int barY = startY + i * barGap;

            int score = manager.getMannerScore(categories[i]);
            score = Math.max(0, Math.min(100, score));

            int innerWidth = barWidth - 8;
            int filledWidth = innerWidth * score / 100;

            // 점수 채우기
            g.setColor(new Color(245, 202, 113, 180));

            if (filledWidth > 0) {
                g.fillRoundRect(
                    barX + 4,
                    barY + 4,
                    filledWidth,
                    barHeight - 8,
                    10,
                    10
                );
            }

            // 점수 텍스트
            g.setFont(
                new Font("맑은 고딕", Font.BOLD, 13)
            );

            g.setColor(whiteColor);

            String text = categoryNames[i]
                + "  " + score + "점";

            FontMetrics fm = g.getFontMetrics();

            int textY = barY
                + (barHeight - fm.getHeight()) / 2
                + fm.getAscent();

            drawCenteredText(
                g,
                text,
                barX + barWidth / 2,
                textY
            );
        }
    }

    private void drawCenteredText(
        Graphics2D g,
        String text,
        int centerX,
        int baselineY
    ) {
        FontMetrics metrics = g.getFontMetrics();

        int textWidth = metrics.stringWidth(text);

        g.drawString(
            text,
            centerX - textWidth / 2,
            baselineY
        );
    }

    // 다음 DAY 버튼
    private void updateButtonPosition() {

        // 말풍선 배치
        if (feedbackPanel != null) {

            int margin = Math.max(
                18,
                getWidth() / 30
            );

            int panelY = (int) (
                getHeight() * 0.68
            );

            int panelWidth =
                getWidth() - margin * 2;

            int panelHeight =
                getHeight() - panelY - 16;

            feedbackPanel.setBounds(
                margin,
                panelY,
                Math.max(1, panelWidth),
                Math.max(1, panelHeight)
            );

            feedbackPanel.revalidate();
            feedbackPanel.repaint();
        }

        // 기존 버튼
        if (continueButton == null) {
            return;
        }

        int x = (int) (
            650 * getWidth() / (double) IMAGE_WIDTH
        );

        int y = (int) (
            780 * getHeight() / (double) IMAGE_HEIGHT
        );

        int width = (int) (
            220 * getWidth() / (double) IMAGE_WIDTH
        );

        int height = (int) (
            45 * getHeight() / (double) IMAGE_HEIGHT
        );

        continueButton.setBounds(
            x,
            y,
            Math.max(width, 120),
            Math.max(height, 35)
        );
    }
}
