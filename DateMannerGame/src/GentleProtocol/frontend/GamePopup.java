
package GentleProtocol.frontend;

import java.awt.*;
import javax.swing.*;
import javax.swing.border.EmptyBorder;

public class GamePopup {

    // ========================================
    // 공통 디자인
    // ========================================

    private static final Color GOLD =
            new Color(202, 170, 111);

    private static final Color DARK =
            new Color(24, 25, 42);

    private static final Color WHITE =
            new Color(245, 243, 240);

    private static final Color BLUE =
            new Color(91, 132, 190);

    private static final Font TITLE_FONT =
            new Font("맑은 고딕", Font.BOLD, 27);

    private static final Font BODY_FONT =
            new Font("맑은 고딕", Font.PLAIN, 16);

    // ========================================
    // 1. 공통 팝업 배경
    // ========================================

    private static JPanel createPanel() {

        JPanel panel = new JPanel() {

            @Override
            protected void paintComponent(Graphics g) {

                super.paintComponent(g);

                Graphics2D g2 =
                        (Graphics2D) g.create();

                g2.setRenderingHint(
                    RenderingHints.KEY_ANTIALIASING,
                    RenderingHints.VALUE_ANTIALIAS_ON
                );

                int w = getWidth();
                int h = getHeight();

                g2.setColor(DARK);

                g2.fillRoundRect(
                    0, 0,
                    w - 1, h - 1,
                    18, 18
                );

                g2.setColor(GOLD);
                g2.setStroke(new BasicStroke(2f));

                g2.drawRoundRect(
                    2, 2,
                    w - 5, h - 5,
                    18, 18
                );

                g2.setColor(
                    new Color(202, 170, 111, 100)
                );

                g2.setStroke(new BasicStroke(1f));

                g2.drawRoundRect(
                    9, 9,
                    w - 19, h - 19,
                    12, 12
                );

                g2.dispose();
            }
        };

        panel.setOpaque(false);
        panel.setLayout(new BorderLayout());

        panel.setBorder(
            new EmptyBorder(28, 35, 28, 35)
        );

        return panel;
    }

    // ========================================
    // 2. 공통 버튼
    // ========================================

    private static JButton createButton(String text) {

        JButton button = new JButton(text);

        button.setFont(
            new Font("맑은 고딕", Font.BOLD, 15)
        );

        button.setForeground(Color.WHITE);
        button.setBackground(BLUE);

        button.setFocusPainted(false);

        button.setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(192, 215, 245)
                ),
                new EmptyBorder(10, 25, 10, 25)
            )
        );

        button.setCursor(
            Cursor.getPredefinedCursor(
                Cursor.HAND_CURSOR
            )
        );

        return button;
    }

    // ========================================
    // 3. 공통 팝업 실행
    // ========================================

    private static void showCustomDialog(
            Component parent,
            JPanel content,
            String buttonText,
            Runnable onClose) {

        Window owner =
                parent == null
                    ? null
                    : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
            owner,
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);

        dialog.setDefaultCloseOperation(
            WindowConstants.DO_NOTHING_ON_CLOSE
        );

        JPanel root = createPanel();

        root.add(
            content,
            BorderLayout.CENTER
        );

        JButton closeButton =
                createButton(buttonText);

        JPanel buttonPanel = new JPanel(
            new FlowLayout(
                FlowLayout.CENTER, 0, 0
            )
        );

        buttonPanel.setOpaque(false);

        buttonPanel.setBorder(
            new EmptyBorder(20, 0, 0, 0)
        );

        buttonPanel.add(closeButton);

        root.add(
            buttonPanel,
            BorderLayout.SOUTH
        );

        closeButton.addActionListener(e -> {
            dialog.dispose();
        });

        dialog.setContentPane(root);
        dialog.pack();

        dialog.setMinimumSize(
            new Dimension(420, 220)
        );

        dialog.setLocationRelativeTo(parent);

        dialog.getRootPane().setDefaultButton(
            closeButton
        );

        dialog.setVisible(true);

        if (onClose != null) {
            onClose.run();
        }
    }

    // ========================================
    // 4. 선택 결과 팝업
    // 점수는 표시하지 않음
    // ========================================

    public static void showAffection(
            Component parent,
            boolean correct,
            int affection,
            String explanation) {

        // affection은 기존 코드와의 호환성을
        // 위해 유지하며 화면에는 표시하지 않음.

        JPanel content = new JPanel(
            new BorderLayout(0, 18)
        );

        content.setOpaque(false);

        JLabel resultLabel = new JLabel(
            correct
                ? "좋은 선택이야!"
                : "아쉬운 선택이야!",
            SwingConstants.CENTER
        );

        resultLabel.setFont(TITLE_FONT);

        resultLabel.setForeground(
            correct
                ? new Color(162, 220, 180)
                : new Color(245, 175, 160)
        );

        content.add(
            resultLabel,
            BorderLayout.NORTH
        );

        JTextArea explanationArea =
                new JTextArea(
                    "데이트 매너 해설\n\n"
                    + (explanation == null
                        ? ""
                        : explanation)
                );

        explanationArea.setEditable(false);
        explanationArea.setFocusable(false);

        explanationArea.setLineWrap(true);
        explanationArea.setWrapStyleWord(true);

        explanationArea.setOpaque(true);
explanationArea.setBackground(DARK);
explanationArea.setForeground(WHITE);
explanationArea.setFont(BODY_FONT);

        
JScrollPane scrollPane = new JScrollPane(explanationArea);
scrollPane.getViewport().setBackground(DARK);
scrollPane.setPreferredSize(
    new Dimension(470, 150)
);

scrollPane.setVerticalScrollBarPolicy(
    JScrollPane.VERTICAL_SCROLLBAR_AS_NEEDED
);

scrollPane.setHorizontalScrollBarPolicy(
    JScrollPane.HORIZONTAL_SCROLLBAR_NEVER
);

scrollPane.getVerticalScrollBar().setUnitIncrement(16);

content.add(
    scrollPane,
    BorderLayout.CENTER
);

SwingUtilities.invokeLater(() -> {
    scrollPane.getViewport().setViewPosition(
        new Point(0, 0)
    );
});


        showCustomDialog(
            parent,
            content,
            "확인",
            null
        );
    }

    // ========================================
    // 5. DAY 1 기본 시작 팝업
    // ========================================

    public static void showDayStart(
            Component parent,
            Runnable onStart) {

        showDayStart(
            parent,
            "DAY 1",
            "크리스마스까지 D-4",
            onStart
        );
    }

    // ========================================
    // 6. DAY별 시작 팝업
    // ========================================

    public static void showDayStart(
            Component parent,
            String day,
            String subtitle,
            Runnable onStart) {

        JPanel content = new JPanel();

        content.setOpaque(false);

        content.setLayout(
            new BoxLayout(
                content,
                BoxLayout.Y_AXIS
            )
        );

        JLabel decoration =
                new JLabel("✦  새로운 하루  ✦");

        decoration.setFont(
            new Font(
                "맑은 고딕",
                Font.PLAIN,
                15
            )
        );

        decoration.setForeground(GOLD);

        decoration.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        JLabel dayLabel = new JLabel(day);

        dayLabel.setFont(
            new Font(
                "맑은 고딕",
                Font.BOLD,
                39
            )
        );

        dayLabel.setForeground(WHITE);

        dayLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        JLabel subtitleLabel =
                new JLabel(subtitle);

        subtitleLabel.setFont(
            new Font(
                "맑은 고딕",
                Font.PLAIN,
                19
            )
        );

        subtitleLabel.setForeground(
            new Color(230, 208, 175)
        );

        subtitleLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        content.add(decoration);
        content.add(Box.createVerticalStrut(18));

        content.add(dayLabel);
        content.add(Box.createVerticalStrut(12));

        content.add(subtitleLabel);
        content.add(Box.createVerticalStrut(8));

        showCustomDialog(
            parent,
            content,
            "시작하기",
            onStart
        );
    }

    // ========================================
    // 7. DAY 전체 스킵 확인 팝업
    // ========================================

    public static boolean showDaySkipConfirm(
            Component parent) {

        Window owner =
                parent == null
                    ? null
                    : SwingUtilities.getWindowAncestor(parent);

        JDialog dialog = new JDialog(
            owner,
            Dialog.ModalityType.APPLICATION_MODAL
        );

        dialog.setUndecorated(true);

        dialog.setDefaultCloseOperation(
            WindowConstants.DISPOSE_ON_CLOSE
        );

        final boolean[] confirmed = {false};

        JPanel root = createPanel();

        JPanel content = new JPanel(
            new BorderLayout(0, 18)
        );

        content.setOpaque(false);

        JLabel title = new JLabel(
            "DAY 전체 스킵",
            SwingConstants.CENTER
        );

        title.setFont(TITLE_FONT);
        title.setForeground(GOLD);

        content.add(
            title,
            BorderLayout.NORTH
        );

        JTextArea message = new JTextArea(
            "현재 DAY의 남은 대사와 선택지를 건너뛰고\n"
            + "다음 DAY로 이동할까요?\n\n"
            + "건너뛴 선택지는 평가에 반영되지 않습니다."
        );

        message.setFont(BODY_FONT);
        message.setForeground(WHITE);

        message.setOpaque(false);
        message.setEditable(false);
        message.setFocusable(false);

        message.setLineWrap(true);
        message.setWrapStyleWord(true);

        message.setPreferredSize(
            new Dimension(370, 100)
        );

        content.add(
            message,
            BorderLayout.CENTER
        );

        root.add(
            content,
            BorderLayout.CENTER
        );

        JPanel buttons = new JPanel(
            new FlowLayout(
                FlowLayout.CENTER, 12, 0
            )
        );

        buttons.setOpaque(false);

        JButton confirm =
                createButton("건너뛰기");

        JButton cancel =
                createButton("취소");

        cancel.setBackground(
            new Color(75, 80, 102)
        );

        confirm.addActionListener(e -> {
            confirmed[0] = true;
            dialog.dispose();
        });

        cancel.addActionListener(e -> {
            dialog.dispose();
        });

        buttons.add(confirm);
        buttons.add(cancel);

        buttons.setBorder(
            new EmptyBorder(12, 0, 0, 0)
        );

        root.add(
            buttons,
            BorderLayout.SOUTH
        );

        dialog.setContentPane(root);
        dialog.pack();

        dialog.setLocationRelativeTo(parent);

        dialog.getRootPane().setDefaultButton(
            cancel
        );

        dialog.setVisible(true);

        return confirmed[0];
    }

    // ========================================
    // 8. 미니게임 결과 팝업
    // DAY 3 사격 / DAY 4 인형뽑기
    // ========================================

    public static void showMiniGameResult(
            Component parent,
            String gameName,
            boolean success) {

        boolean shooting =
                "shooting".equalsIgnoreCase(gameName);

        String title;
        String description;
        String reaction;

        if (shooting) {

            title = success
                ? "사격 성공!"
                : "아쉽게도 실패했어!";

            description = success
                ? "곰인형을 획득했어!"
                : "이번에는 곰인형을 얻지 못했어.";

            reaction = success
                ? "서연이에게 줄 특별한 선물이 생겼어."
                : "괜찮아! 데이트는 아직 끝나지 않았어.";

        } else {

            title = success
                ? "인형뽑기 성공!"
                : "아쉽게도 실패했어!";

            description = success
                ? "귀여운 토끼 인형을 획득했어!"
                : "이번에는 토끼 인형을 뽑지 못했어.";

            reaction = success
                ? "서연이가 좋아할 것 같아!"
                : "다음에는 꼭 성공할 수 있을 거야!";
        }

        JPanel content = new JPanel();

        content.setOpaque(false);

        content.setLayout(
            new BoxLayout(
                content,
                BoxLayout.Y_AXIS
            )
        );

        JLabel categoryLabel =
                new JLabel("MINI GAME RESULT");

        categoryLabel.setFont(
            new Font(
                "맑은 고딕",
                Font.BOLD,
                13
            )
        );

        categoryLabel.setForeground(GOLD);

        categoryLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        JLabel titleLabel =
                new JLabel(title);

        titleLabel.setFont(TITLE_FONT);

        titleLabel.setForeground(
            success
                ? new Color(162, 220, 180)
                : new Color(245, 190, 165)
        );

        titleLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        JLabel descriptionLabel =
                new JLabel(description);

        descriptionLabel.setFont(BODY_FONT);
        descriptionLabel.setForeground(WHITE);

        descriptionLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        JLabel reactionLabel =
                new JLabel(reaction);

        reactionLabel.setFont(
            new Font(
                "맑은 고딕",
                Font.PLAIN,
                14
            )
        );

        reactionLabel.setForeground(
            new Color(230, 208, 175)
        );

        reactionLabel.setAlignmentX(
            Component.CENTER_ALIGNMENT
        );

        content.add(categoryLabel);

        content.add(
            Box.createVerticalStrut(18)
        );

        content.add(titleLabel);

        content.add(
            Box.createVerticalStrut(16)
        );

        content.add(descriptionLabel);

        content.add(
            Box.createVerticalStrut(12)
        );

        content.add(reactionLabel);

        showCustomDialog(
            parent,
            content,
            "데이트 계속하기",
            null
        );
    }
}
