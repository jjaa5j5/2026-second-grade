package GentleProtocol.frontend;

import javax.swing.*;
import java.awt.*;
import java.util.ArrayList;
import java.util.List;

public class EndingFeedbackPanel extends JPanel {

    private final JTextArea dialogueArea;
    private final JLabel pageLabel;
    private final JButton nextButton;

    private final List<String> dialogues;
    private final Runnable onFinished;

    private int currentIndex = 0;
    private boolean finished = false;

    public EndingFeedbackPanel(
        List<String> dialogues,
        Runnable onFinished
    ) {
        this.dialogues = new ArrayList<>();

        if (dialogues != null) {
            for (String dialogue : dialogues) {
                if (dialogue != null && !dialogue.trim().isEmpty()) {
                    this.dialogues.add(dialogue);
                }
            }
        }

        if (this.dialogues.isEmpty()) {
            this.dialogues.add("아직 준비된 피드백이 없어.");
        }

        this.onFinished = onFinished;

        // 기본 구성
        setLayout(new BorderLayout(10, 10));

        setBackground(new Color(18, 24, 43));

        setBorder(
            BorderFactory.createCompoundBorder(
                BorderFactory.createLineBorder(
                    new Color(255, 219, 145),
                    2
                ),
                BorderFactory.createEmptyBorder(
                    15, 20, 15, 20
                )
            )
        );

        // 이름 표시
        JLabel nameLabel = new JLabel("한서연");

        nameLabel.setFont(
            new Font("맑은 고딕", Font.BOLD, 20)
        );

        nameLabel.setForeground(
            new Color(255, 219, 145)
        );

        pageLabel = new JLabel();
        pageLabel.setForeground(Color.WHITE);

        JPanel headerPanel = new JPanel(
            new BorderLayout()
        );

        headerPanel.setOpaque(false);

        headerPanel.add(
            nameLabel,
            BorderLayout.WEST
        );

        headerPanel.add(
            pageLabel,
            BorderLayout.EAST
        );

        add(headerPanel, BorderLayout.NORTH);

        // 대사 표시
        dialogueArea = new JTextArea();

        dialogueArea.setEditable(false);
        dialogueArea.setLineWrap(true);
        dialogueArea.setWrapStyleWord(true);

        dialogueArea.setFont(
            new Font("맑은 고딕", Font.PLAIN, 18)
        );

        dialogueArea.setForeground(Color.WHITE);
        dialogueArea.setBackground(getBackground());

        JScrollPane scrollPane = new JScrollPane(
            dialogueArea
        );

        scrollPane.setBorder(
            BorderFactory.createEmptyBorder()
        );

        add(scrollPane, BorderLayout.CENTER);

        // 다음 버튼
        nextButton = new JButton("다음");

        nextButton.setFont(
            new Font("맑은 고딕", Font.BOLD, 16)
        );

        nextButton.setBackground(
            new Color(245, 202, 113)
        );

        nextButton.setForeground(
            new Color(38, 32, 42)
        );

        nextButton.setFocusPainted(false);

        nextButton.addActionListener(
            e -> nextDialogue()
        );

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.RIGHT, 0, 0)
        );

        buttonPanel.setOpaque(false);
        buttonPanel.add(nextButton);

        add(buttonPanel, BorderLayout.SOUTH);

        showDialogue();
    }

    // 대사 갱신
    private void showDialogue() {

        dialogueArea.setText(
            dialogues.get(currentIndex)
        );

        dialogueArea.setCaretPosition(0);

        pageLabel.setText(
            (currentIndex + 1)
            + " / "
            + dialogues.size()
        );

        boolean lastDialogue =
            currentIndex == dialogues.size() - 1;

        nextButton.setText(
            lastDialogue
                ? "결과 확인 완료"
                : "다음"
        );
    }

    // 다음 대사
    private void nextDialogue() {

        if (finished) {
            return;
        }

        if (currentIndex < dialogues.size() - 1) {
            currentIndex++;
            showDialogue();
        } else {
            finished = true;
            nextButton.setEnabled(false);

            if (onFinished != null) {
                onFinished.run();
            }
        }
    }
}