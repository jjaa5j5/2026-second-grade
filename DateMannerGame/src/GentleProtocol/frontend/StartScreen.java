package GentleProtocol.frontend;

import java.awt.*;
import java.awt.image.BufferedImage;
import java.io.File;
import java.util.function.BiConsumer;
import javax.imageio.ImageIO;
import javax.swing.*;

public class StartScreen extends JPanel {

    private BufferedImage backgroundImage;

    public StartScreen(BiConsumer<String, String> onStart) {

        setLayout(new BorderLayout());

        // 1. 겨울 배경 이미지 불러오기
        try {
            backgroundImage = ImageIO.read(
                new File("images/start_Winter.png")
            );
        } catch (Exception e) {
            System.out.println("이미지 로딩 실패: " + e.getMessage());
        }

        // 2. 오른쪽 영역
        JPanel rightPanel = new JPanel(new BorderLayout());
        rightPanel.setOpaque(false);
        rightPanel.setBorder(
            BorderFactory.createEmptyBorder(60, 20, 40, 30)
        );

        // 3. 게임 제목
        JPanel titlePanel = new JPanel();
        titlePanel.setOpaque(false);
        titlePanel.setLayout(
            new BoxLayout(titlePanel, BoxLayout.Y_AXIS)
        );

        JLabel title = new JLabel("Christmas D-5");
        title.setFont(new Font("Serif", Font.BOLD, 48));
        title.setForeground(Color.WHITE);
        title.setAlignmentX(Component.CENTER_ALIGNMENT);

        JLabel subtitle = new JLabel("너에게 닿기까지");
        subtitle.setFont(
            new Font("맑은 고딕", Font.BOLD, 24)
        );
        subtitle.setForeground(Color.WHITE);
        subtitle.setAlignmentX(Component.CENTER_ALIGNMENT);

        titlePanel.add(title);
        titlePanel.add(Box.createVerticalStrut(10));
        titlePanel.add(subtitle);

        // 4. 성과 이름 입력칸
        JTextField lastNameField = new JTextField();
        JTextField firstNameField = new JTextField();

        lastNameField.setPreferredSize(new Dimension(60, 35));
        firstNameField.setPreferredSize(new Dimension(120, 35));

        lastNameField.setHorizontalAlignment(
            JTextField.CENTER
        );
        firstNameField.setHorizontalAlignment(
            JTextField.CENTER
        );

        Font inputFont = new Font(
            "맑은 고딕", Font.PLAIN, 17
        );

        lastNameField.setFont(inputFont);
        firstNameField.setFont(inputFont);

        JLabel lastLabel = new JLabel("성");
        JLabel firstLabel = new JLabel("이름");

        lastLabel.setFont(inputFont);
        firstLabel.setFont(inputFont);

        lastLabel.setForeground(Color.BLACK);
        firstLabel.setForeground(Color.BLACK);

        JPanel namePanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER, 10, 10)
        );
        namePanel.setOpaque(false);

        namePanel.add(lastLabel);
        namePanel.add(lastNameField);
        namePanel.add(firstLabel);
        namePanel.add(firstNameField);

        // 5. 게임 시작 버튼
        JButton startButton = new JButton("게임 시작");

        startButton.setFont(
            new Font("맑은 고딕", Font.BOLD, 18)
        );
        startButton.setForeground(Color.WHITE);
        startButton.setBackground(new Color(175, 55, 80));
        startButton.setFocusPainted(false);
        startButton.setPreferredSize(
            new Dimension(200, 45)
        );

        startButton.addActionListener(e -> {

            String lastName = lastNameField.getText().trim();
            String firstName = firstNameField.getText().trim();

            if (lastName.isEmpty() || firstName.isEmpty()) {
                JOptionPane.showMessageDialog(
                    this,
                    "성과 이름을 모두 입력해주세요!"
                );
                return;
            }

            // Main.java에 성과 이름 전달
            onStart.accept(lastName, firstName);
        });

        JPanel buttonPanel = new JPanel(
            new FlowLayout(FlowLayout.CENTER)
        );
        buttonPanel.setOpaque(false);
        buttonPanel.add(startButton);

        // 6. 이름 입력 영역
        JPanel inputPanel = new JPanel();
        inputPanel.setOpaque(false);
        inputPanel.setLayout(
            new BoxLayout(inputPanel, BoxLayout.Y_AXIS)
        );

        inputPanel.add(namePanel);
        inputPanel.add(buttonPanel);

        // 7. 오른쪽에 제목과 입력 영역 배치
        rightPanel.add(titlePanel, BorderLayout.NORTH);
        rightPanel.add(inputPanel, BorderLayout.SOUTH);

        // 8. 화면 왼쪽은 캐릭터, 오른쪽은 UI
        JPanel layoutPanel = new JPanel(new GridLayout(1, 2));
        layoutPanel.setOpaque(false);

        JPanel emptyPanel = new JPanel();
        emptyPanel.setOpaque(false);

        layoutPanel.add(emptyPanel);
        layoutPanel.add(rightPanel);

        add(layoutPanel, BorderLayout.CENTER);
    }

    // 9. 시작 화면 배경 그리기
    @Override
    protected void paintComponent(Graphics g) {
        super.paintComponent(g);

        Graphics2D g2 = (Graphics2D) g.create();

        if (backgroundImage != null) {
            g2.drawImage(
                backgroundImage,
                0,
                0,
                getWidth(),
                getHeight(),
                null
            );
        } else {
            g2.setColor(new Color(235, 225, 240));
            g2.fillRect(
                0, 0, getWidth(), getHeight()
            );
        }

        g2.dispose();
    }
}
