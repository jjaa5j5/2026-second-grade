
package GentleProtocol.frontend;

import java.awt.*;
import java.awt.event.ActionListener;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.function.IntConsumer;
import GentleProtocol.frontend.GamePopup;
import javax.imageio.ImageIO;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class GameScreen extends JPanel {

    // =====================================
    // 디자인 색상
    // =====================================

    private static final Color GOLD =
            new Color(202, 170, 111);

    private static final Color PINK =
            new Color(166, 104, 127);

    private static final Color DARK =
            new Color(19, 20, 34, 225);

    // =====================================
    // 배경 이미지
    // =====================================

    private BufferedImage backgroundImage;

    // =====================================
    // 상단 UI
    // =====================================

    private final JLabel dayLabel;

    private final JButton fastForwardButton;
    private final JButton daySkipButton;

    // =====================================
    // 하단 대화창
    // =====================================

    private final JLabel nameLabel;
    private final JTextArea dialogueArea;

    private final JButton nextButton;

    // =====================================
    // 선택지
    // =====================================

    private final JPanel choicePanel;

    // =====================================
    // 진행 제어
    // =====================================

    private final Timer fastForwardTimer;

    private Runnable daySkipAction;

    private boolean fastForwarding = false;
    private boolean choicesVisible = false;

    // 점수는 내부에서만 저장
    // 화면에는 표시하지 않음
    private int affection = 0;
    private int mannerScore = 0;

    // =====================================
    // 생성자
    // =====================================

    public GameScreen() {

        setLayout(new BorderLayout());
        setOpaque(true);

        // =====================================
        // 상단 패널
        // =====================================

        JPanel topPanel =
                new JPanel(new BorderLayout());

        topPanel.setOpaque(false);

        topPanel.setBorder(
            new EmptyBorder(18, 28, 8, 28)
        );

        // DAY 표시
        dayLabel = new JLabel("DAY 1 · D-4");

        dayLabel.setFont(
            new Font("맑은 고딕", Font.BOLD, 25)
        );

        dayLabel.setForeground(Color.WHITE);

        topPanel.add(
            dayLabel,
            BorderLayout.WEST
        );

        // =====================================
        // 빨리감기 / DAY 스킵
        // =====================================

        JPanel controlPanel =
                new JPanel(
                    new FlowLayout(
                        FlowLayout.RIGHT, 8, 0
                    )
                );

        controlPanel.setOpaque(false);

fastForwardButton =
        new JButton(new ControlIcon(false));

daySkipButton =
        new JButton(new ControlIcon(true));

        configureSmallButton(
            fastForwardButton
        );

        configureSmallButton(
            daySkipButton
        );

        fastForwardButton.setToolTipText(
            "빨리감기"
        );

        daySkipButton.setToolTipText(
            "DAY 전체 스킵"
        );

        controlPanel.add(
            fastForwardButton
        );

        controlPanel.add(
            daySkipButton
        );

        topPanel.add(
            controlPanel,
            BorderLayout.EAST
        );

        add(
            topPanel,
            BorderLayout.NORTH
        );

        // =====================================
        // 중앙 선택지 영역
        // =====================================

        JPanel centerPanel =
                new JPanel(new BorderLayout());

        centerPanel.setOpaque(false);

        JPanel choiceWrapper =
                new JPanel(new BorderLayout());

        choiceWrapper.setOpaque(false);

        choiceWrapper.setBorder(
            new EmptyBorder(0, 25, 18, 25)
        );

        choicePanel = new JPanel();

        choicePanel.setLayout(
            new BoxLayout(
                choicePanel,
                BoxLayout.Y_AXIS
            )
        );

        choicePanel.setOpaque(false);

        choiceWrapper.add(
            choicePanel,
            BorderLayout.EAST
        );

        centerPanel.add(
            choiceWrapper,
            BorderLayout.SOUTH
        );

        add(
            centerPanel,
            BorderLayout.CENTER
        );

        // =====================================
        // 하단 대화창
        // =====================================

        JPanel bottomWrapper =
                new JPanel(new BorderLayout());

        bottomWrapper.setOpaque(false);

        bottomWrapper.setBorder(
            new EmptyBorder(0, 65, 24, 65)
        );

        JPanel dialoguePanel =
                new JPanel(new BorderLayout(15, 0)) {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int width = getWidth();
                int height = getHeight();

                // 그림자
                g2.setColor(
                    new Color(0, 0, 0, 85)
                );

                g2.fillRoundRect(
                    5, 5,
                    width - 10,
                    height - 10,
                    14, 14
                );

                // 반투명 검은 배경
                g2.setColor(DARK);

                g2.fillRoundRect(
                    1, 1,
                    width - 7,
                    height - 7,
                    12, 12
                );

                // 금색 테두리
                g2.setColor(GOLD);

                g2.setStroke(
                    new BasicStroke(1.6f)
                );

                g2.drawRoundRect(
                    2, 2,
                    width - 9,
                    height - 9,
                    12, 12
                );

                // 안쪽 장식 테두리
                g2.setColor(
                    new Color(202, 170, 111, 90)
                );

                g2.setStroke(
                    new BasicStroke(0.7f)
                );

                g2.drawRoundRect(
                    8, 8,
                    width - 21,
                    height - 21,
                    8, 8
                );

                // 별 장식
                g2.setColor(
                    new Color(244, 212, 154)
                );

                g2.setFont(
                    new Font(
                        "Serif",
                        Font.PLAIN,
                        22
                    )
                );

                g2.drawString(
                    "✦",
                    width - 38,
                    height - 15
                );

                g2.dispose();
            }
        };

        dialoguePanel.setOpaque(false);

        dialoguePanel.setBorder(
            new EmptyBorder(22, 30, 20, 20)
        );

        dialoguePanel.setPreferredSize(
            new Dimension(0, 145)
        );

        // =====================================
        // 캐릭터 이름표
        // =====================================

        nameLabel =
                new JLabel(
                    "한서연",
                    SwingConstants.CENTER
                );

        nameLabel.setFont(
            new Font(
                "맑은 고딕",
                Font.BOLD,
                15
            )
        );

        nameLabel.setForeground(
            Color.WHITE
        );

        JPanel nameBadge =
                new JPanel(new BorderLayout()) {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                g2.setColor(PINK);

                g2.fillRoundRect(
                    0, 0,
                    getWidth(),
                    getHeight(),
                    24, 24
                );

                g2.setColor(
                    new Color(245, 200, 215)
                );

                g2.setStroke(
                    new BasicStroke(1)
                );

                g2.drawRoundRect(
                    1, 1,
                    getWidth() - 3,
                    getHeight() - 3,
                    24, 24
                );

                g2.dispose();
            }
        };

        nameBadge.setOpaque(false);

        nameBadge.setBorder(
            new EmptyBorder(4, 14, 4, 14)
        );

        nameBadge.add(
            nameLabel,
            BorderLayout.CENTER
        );

        JPanel nameWrapper =
                new JPanel(
                    new FlowLayout(
                        FlowLayout.LEFT, 0, 0
                    )
                );

        nameWrapper.setOpaque(false);

        nameWrapper.add(nameBadge);

        // =====================================
        // 대사 텍스트
        // =====================================

        dialogueArea = new JTextArea();

        dialogueArea.setFont(
            new Font(
                "맑은 고딕",
                Font.BOLD,
                18
            )
        );

        dialogueArea.setForeground(
            Color.WHITE
        );

        dialogueArea.setOpaque(false);
        dialogueArea.setEditable(false);

        dialogueArea.setLineWrap(true);
        dialogueArea.setWrapStyleWord(true);

        dialogueArea.setFocusable(false);

        dialogueArea.setBorder(
            new EmptyBorder(8, 2, 0, 0)
        );

        // =====================================
        // 대사 영역
        // =====================================

        JPanel textPanel =
                new JPanel(
                    new BorderLayout(0, 3)
                );

        textPanel.setOpaque(false);

        textPanel.add(
            nameWrapper,
            BorderLayout.NORTH
        );

        textPanel.add(
            dialogueArea,
            BorderLayout.CENTER
        );

        dialoguePanel.add(
            textPanel,
            BorderLayout.CENTER
        );

        // =====================================
        // NEXT 버튼
        // =====================================

        nextButton =
                new JButton("NEXT ❯") {

            @Override
            protected void paintComponent(Graphics g) {

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int w = getWidth();
                int h = getHeight();

                if (isEnabled()) {

                    GradientPaint gradient =
                            new GradientPaint(
                                0, 0,
                                new Color(
                                    140, 181, 230
                                ),
                                w, h,
                                new Color(
                                    65, 111, 178
                                )
                            );

                    g2.setPaint(gradient);

                } else {

                    g2.setColor(
                        new Color(
                            95, 100, 120
                        )
                    );
                }

                Polygon arrow =
                        new Polygon();

                arrow.addPoint(0, 5);
                arrow.addPoint(w - 22, 5);
                arrow.addPoint(w - 3, h / 2);
                arrow.addPoint(w - 22, h - 5);
                arrow.addPoint(0, h - 5);

                g2.fillPolygon(arrow);

                g2.setColor(
                    new Color(
                        218, 234, 255
                    )
                );

                g2.setStroke(
                    new BasicStroke(1.5f)
                );

                g2.drawPolygon(arrow);

                g2.setColor(
                    isEnabled()
                        ? Color.WHITE
                        : new Color(210, 210, 220)
                );

                g2.setFont(
                    new Font(
                        "맑은 고딕",
                        Font.BOLD,
                        15
                    )
                );

                FontMetrics fm =
                        g2.getFontMetrics();

                String text = "NEXT";

                int textX =
                        (w - fm.stringWidth(text)) / 2 - 5;

                int textY =
                        (h + fm.getAscent()
                           - fm.getDescent()) / 2;

                g2.drawString(
                    text,
                    textX,
                    textY
                );

                g2.dispose();
            }
        };

        nextButton.setPreferredSize(
            new Dimension(105, 53)
        );

        nextButton.setContentAreaFilled(false);
        nextButton.setBorderPainted(false);
        nextButton.setFocusPainted(false);
        nextButton.setOpaque(false);

        nextButton.setCursor(
            new Cursor(Cursor.HAND_CURSOR)
        );

        JPanel nextWrapper =
                new JPanel(
                    new GridBagLayout()
                );

        nextWrapper.setOpaque(false);

        nextWrapper.add(nextButton);

        dialoguePanel.add(
            nextWrapper,
            BorderLayout.EAST
        );

        bottomWrapper.add(
            dialoguePanel,
            BorderLayout.CENTER
        );

        add(
            bottomWrapper,
            BorderLayout.SOUTH
        );

        // =====================================
        // 빨리감기 타이머
        // =====================================

        fastForwardTimer =
                new Timer(120, e -> {

            if (!fastForwarding
                    || choicesVisible) {

                stopFastForward();
                return;
            }

            if (nextButton.isEnabled()) {
                nextButton.doClick();
            }
        });

        fastForwardButton.addActionListener(
            e -> toggleFastForward()
        );

        // =====================================
        // DAY 전체 스킵
        // =====================================

        daySkipButton.addActionListener(e -> {
            stopFastForward();

            if (GamePopup.showDaySkipConfirm(this)
                    && daySkipAction != null) {
                daySkipAction.run();
            }
        });

        setDialogue("", "");

    } // GameScreen() 생성자 종료

    // =====================================
    // 작은 버튼 디자인
    // =====================================


    private void configureSmallButton(
            JButton button) {

        button.setFont(
            new Font(
                "맑은 고딕",
                Font.BOLD,
                14
            )
        );

        button.setPreferredSize(
    new Dimension(44, 32)
);

        button.setMargin(
            new Insets(1, 3, 1, 3)
        );

        button.setFocusPainted(false);

        button.setBackground(
            new Color(75, 88, 112)
        );

        button.setForeground(Color.WHITE);

        button.setBorder(
            BorderFactory.createLineBorder(
                new Color(130, 135, 160)
            )
        );
    }

    // =====================================
    // 배경 이미지 설정
    // =====================================

    public void setBackgroundImage(
            String imagePath) {

        try {

            backgroundImage =
                    ImageIO.read(
                        new File(imagePath)
                    );

        } catch (Exception e) {

            backgroundImage = null;

            System.out.println(
                "배경 이미지 오류: "
                + imagePath
                + " / "
                + e.getMessage()
            );
        }

        repaint();
    }

    // =====================================
    // DAY 표시
    // =====================================

    public void setDay(String day) {

        dayLabel.setText(day);
    }

    // =====================================
    // 대사 표시
    // =====================================
    
    public void setDialogue(
            String speaker,
            String dialogue) {

        boolean isNarration = (speaker == null || speaker.trim().isEmpty() || "나레이션".equals(speaker.trim()));

        if (isNarration) {
            nameLabel.setText("");
            nameLabel.getParent().setVisible(false);
        } else {
            nameLabel.setText(speaker);
            nameLabel.getParent().setVisible(true);
        }

        dialogueArea.setText(
            dialogue == null ? "" : dialogue
        );

        dialogueArea.setCaretPosition(0);

        revalidate();
        repaint();
    }

    // =====================================
    // 기존 DAY 1, 2 호환 메서드
    // 점수는 화면에 표시하지 않음
    // =====================================

    public void setAffection(int affection) {

        this.affection = affection;
    }

    // =====================================
    // DAY 3, 4 매너 점수 호환 메서드
    // 점수는 화면에 표시하지 않음
    // =====================================

    public void setMannerScore(
            int score,
            int maxScore) {

        this.mannerScore = score;
    }

    // =====================================
    // NEXT 버튼 동작
    // =====================================

    public void setNextAction(
            Runnable action) {

        for (ActionListener listener
                : nextButton.getActionListeners()) {

            nextButton.removeActionListener(
                listener
            );
        }

        nextButton.addActionListener(e -> {

            if (action != null) {
                action.run();
            }
        });
    }

    // =====================================
    // 선택지 표시
    // =====================================

    public void showChoices(
            String[] choices,
            IntConsumer onSelect) {

        stopFastForward();

        choicesVisible = true;

        choicePanel.removeAll();

        for (int i = 0; i < choices.length; i++) {

            final int selectedNumber =
                    i + 1;

            JButton button =
                    new JButton(
                        selectedNumber
                        + ". "
                        + choices[i]
                    );

            button.setFont(
                new Font(
                    "맑은 고딕",
                    Font.BOLD,
                    15
                )
            );

            button.setForeground(
                Color.WHITE
            );

            button.setBackground(
                new Color(39, 37, 61)
            );

            button.setOpaque(true);
            button.setFocusPainted(false);

            button.setCursor(
                new Cursor(
                    Cursor.HAND_CURSOR
                )
            );

            button.setBorder(
                BorderFactory.createCompoundBorder(
                    BorderFactory.createLineBorder(
                        GOLD, 1
                    ),
                    new EmptyBorder(
                        10, 15, 10, 15
                    )
                )
            );

            button.setAlignmentX(
                Component.RIGHT_ALIGNMENT
            );

            button.setMaximumSize(
                new Dimension(600, 50)
            );

            button.setPreferredSize(
                new Dimension(550, 45)
            );

            button.addActionListener(e -> {

                hideChoices();

                if (onSelect != null) {

                    onSelect.accept(
                        selectedNumber
                    );
                }
            });

            choicePanel.add(button);

            choicePanel.add(
                Box.createVerticalStrut(8)
            );
        }

        nextButton.setEnabled(false);

        choicePanel.revalidate();
        choicePanel.repaint();

        revalidate();
        repaint();
    }

    // =====================================
    // 선택지 숨기기
    // =====================================

    public void hideChoices() {

        choicesVisible = false;

        choicePanel.removeAll();

        nextButton.setEnabled(true);

        choicePanel.revalidate();
        choicePanel.repaint();

        revalidate();
        repaint();
    }

    // =====================================
    // 빨리감기 시작
    // =====================================

    public void startFastForward() {

        if (choicesVisible) {
            return;
        }

        fastForwarding = true;

        fastForwardButton.setBackground(
            new Color(220, 100, 145)
        );

        fastForwardTimer.start();
    }

    // =====================================
    // 빨리감기 중지
    // =====================================

    public void stopFastForward() {

        fastForwarding = false;

        fastForwardTimer.stop();

        fastForwardButton.setBackground(
            new Color(75, 88, 112)
        );
    }

    // =====================================
    // 빨리감기 전환
    // =====================================

    public void toggleFastForward() {

        if (fastForwarding) {

            stopFastForward();

        } else {

            startFastForward();
        }
    }

    public boolean isFastForwarding() {

        return fastForwarding;
    }

    // =====================================
    // DAY 스킵 동작 등록
    // =====================================

    public void setDaySkipAction(
            Runnable action) {

        daySkipAction = action;
    }

    public void setDaySkipEnabled(
            boolean enabled) {

        daySkipButton.setEnabled(enabled);
    }

    // =====================================
    // 미니게임 시작 시
    // =====================================

    public void pauseForMiniGame() {

        stopFastForward();

        nextButton.setEnabled(false);
    }

    // =====================================
    // 미니게임 종료 시
    // =====================================

    public void resumeAfterMiniGame() {

        if (!choicesVisible) {

            nextButton.setEnabled(true);
        }
    }

    // =====================================
    // 화면 종료 시 타이머 정리
    // =====================================

    @Override
    public void removeNotify() {

        stopFastForward();

        super.removeNotify();
    }

    // =====================================
    // 배경 그리기
    // 이미지 비율 유지
    // =====================================

    @Override
    protected void paintComponent(
            Graphics g) {

        super.paintComponent(g);

        Graphics2D g2 =
                (Graphics2D) g.create();

        int panelWidth =
                getWidth();

        int panelHeight =
                getHeight();

        // 기본 배경
        g2.setColor(
            new Color(24, 28, 45)
        );

        g2.fillRect(
            0, 0,
            panelWidth,
            panelHeight
        );

        if (backgroundImage != null) {

            int imageWidth =
                    backgroundImage.getWidth();

            int imageHeight =
                    backgroundImage.getHeight();

            // 이미지 비율 유지
            double scale =
                    Math.max(
                        (double) panelWidth
                            / imageWidth,
                        (double) panelHeight
                            / imageHeight
                    );

            int drawWidth =
                    (int) Math.round(
                        imageWidth * scale
                    );

            int drawHeight =
                    (int) Math.round(
                        imageHeight * scale
                    );

            int drawX =
                    (panelWidth - drawWidth) / 2;

            int drawY =
                    (panelHeight - drawHeight) / 2;

            g2.setRenderingHint(
                RenderingHints.KEY_INTERPOLATION,
                RenderingHints.VALUE_INTERPOLATION_BILINEAR
            );

            g2.drawImage(
                backgroundImage,
                drawX,
                drawY,
                drawWidth,
                drawHeight,
                null
            );
        }

        g2.dispose();
    }

    // =====================================
    // 상단 버튼 아이콘
    // 이모지 대신 직접 그리기
    // =====================================

    private static class ControlIcon implements Icon {

        private final boolean skip;

        public ControlIcon(boolean skip) {
            this.skip = skip;
        }

        @Override
        public int getIconWidth() {
            return 24;
        }

        @Override
        public int getIconHeight() {
            return 18;
        }

        @Override
        public void paintIcon(
                Component c,
                Graphics g,
                int x,
                int y) {

            Graphics2D g2 =
                    (Graphics2D) g.create();

            g2.setRenderingHint(
                RenderingHints.KEY_ANTIALIASING,
                RenderingHints.VALUE_ANTIALIAS_ON
            );

            g2.setColor(
                c.isEnabled()
                    ? Color.WHITE
                    : new Color(155, 155, 165)
            );

            // 첫 번째 삼각형
            Polygon first = new Polygon();

            first.addPoint(x + 2, y + 3);
            first.addPoint(x + 2, y + 15);
            first.addPoint(x + 11, y + 9);

            g2.fillPolygon(first);

            // 두 번째 삼각형
            Polygon second = new Polygon();

            second.addPoint(x + 11, y + 3);
            second.addPoint(x + 11, y + 15);
            second.addPoint(x + 20, y + 9);

            g2.fillPolygon(second);

            // DAY 스킵 버튼은 마지막에 세로선 추가
            if (skip) {
                g2.fillRoundRect(
                    x + 21,
                    y + 3,
                    3,
                    12,
                    2,
                    2
                );
            }

            g2.dispose();
        }
    }

}
