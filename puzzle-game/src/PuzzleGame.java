import javax.imageio.ImageIO;
import javax.swing.*;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.awt.image.BufferedImage;
import java.io.File;
import java.net.URL;

public class PuzzleGame extends JFrame implements PuzzlePanel.PuzzleListener {

    private PuzzlePanel puzzlePanel;
    private BufferedImage currentImage;

    private JComboBox<String> difficultyBox;
    private JLabel timeLabel;
    private JLabel infoLabel;

    private final String[] builtInImages = {
            "puzzleTheBocchi.jpg",
            "puzzleTheAmamiya_Mao.jpg",
            "puzzleTheAnon.png"
    };
    private int imageIndex = 0;

    private Timer timer;
    private int remainingSeconds = 0;
    private boolean gameRunning = false;

    public PuzzleGame() {
        setTitle("拼图游戏 myPuzzle");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setLayout(new BorderLayout(5, 5));

        currentImage = loadBuiltInImage(builtInImages[imageIndex]);
        if (currentImage == null) {
            JOptionPane.showMessageDialog(this,
                    "未找到内置图片，请将图片放在程序同级目录下的 resources 文件夹中！");
            System.exit(0);
        }

        JPanel controlPanel = buildControlPanel();
        add(controlPanel, BorderLayout.NORTH);

        puzzlePanel = new PuzzlePanel(currentImage, getSelectedGrid(), this);
        add(puzzlePanel, BorderLayout.CENTER);

        JPanel bottomPanel = new JPanel(new BorderLayout());
        bottomPanel.setBorder(BorderFactory.createEmptyBorder(5, 10, 5, 10));
        bottomPanel.setBackground(new Color(245, 245, 245));

        infoLabel = new JLabel("选择难度和图片，点击“开始挑战”开始游戏。");
        bottomPanel.add(infoLabel, BorderLayout.WEST);

        timeLabel = new JLabel("剩余时间：0 s", SwingConstants.RIGHT);
        bottomPanel.add(timeLabel, BorderLayout.EAST);

        add(bottomPanel, BorderLayout.SOUTH);

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private JPanel buildControlPanel() {
        JPanel panel = new JPanel(new FlowLayout(FlowLayout.LEFT, 10, 5));

        panel.add(new JLabel("难度："));
        difficultyBox = new JComboBox<>(new String[]{"3×3", "4×4", "5×5"});
        panel.add(difficultyBox);

        JButton prevImgBtn = new JButton("上一张");
        JButton nextImgBtn = new JButton("下一张");
        JButton chooseImgBtn = new JButton("选择图片");
        JButton startBtn = new JButton("开始挑战");

        prevImgBtn.addActionListener(this::onPrevImage);
        nextImgBtn.addActionListener(this::onNextImage);
        chooseImgBtn.addActionListener(this::onChooseImage);
        startBtn.addActionListener(this::onStartGame);

        panel.add(prevImgBtn);
        panel.add(nextImgBtn);
        panel.add(chooseImgBtn);
        panel.add(startBtn);

        return panel;
    }

    private int getSelectedGrid() {
        String sel = (String) difficultyBox.getSelectedItem();
        if (sel == null) return 3;
        if (sel.startsWith("3")) return 3;
        if (sel.startsWith("4")) return 4;
        if (sel.startsWith("5")) return 5;
        return 3;
    }

    private int getTimeLimitByGrid(int grid) {
        return switch (grid) {
            case 3 -> 120;
            case 4 -> 180;
            case 5 -> 240;
            default -> 120;
        };
    }

    private void onStartGame(ActionEvent e) {
        startNewGameWithImage(currentImage);
    }

    private void onPrevImage(ActionEvent e) {
        if (!confirmRestartIfRunning()) {
            return;
        }
        imageIndex = (imageIndex - 1 + builtInImages.length) % builtInImages.length;
        BufferedImage img = loadBuiltInImage(builtInImages[imageIndex]);
        if (img == null) {
            JOptionPane.showMessageDialog(this, "载入图片失败。");
            return;
        }
        startNewGameWithImage(img);
    }

    private void onNextImage(ActionEvent e) {
        if (!confirmRestartIfRunning()) {
            return;
        }
        imageIndex = (imageIndex + 1) % builtInImages.length;
        BufferedImage img = loadBuiltInImage(builtInImages[imageIndex]);
        if (img == null) {
            JOptionPane.showMessageDialog(this, "载入图片失败。");
            return;
        }
        startNewGameWithImage(img);
    }

    private void onChooseImage(ActionEvent e) {
        if (!confirmRestartIfRunning()) {
            return;
        }
        JFileChooser chooser = new JFileChooser();
        chooser.setDialogTitle("选择一张图片作为拼图");
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            BufferedImage img = loadAbsoluteImage(file.getAbsolutePath());
            if (img != null) {
                startNewGameWithImage(img);
            } else {
                JOptionPane.showMessageDialog(this, "加载图片失败。");
            }
        }
    }

    private boolean confirmRestartIfRunning() {
        if (!gameRunning) {
            return true;
        }
        int opt = JOptionPane.showConfirmDialog(
                this,
                "当前游戏尚未结束，切换图片将重新开始，是否继续？",
                "确认切换图片",
                JOptionPane.YES_NO_OPTION
        );
        return opt == JOptionPane.YES_OPTION;
    }

    private void startNewGameWithImage(BufferedImage img) {
        if (img == null) return;
        currentImage = img;
        int grid = getSelectedGrid();

        puzzlePanel.resetWithImage(currentImage, grid);
        startTimerForGrid(grid);

        gameRunning = true;
        infoLabel.setText("挑战中：请在限定时间内完成拼图。");
    }

    private void startTimerForGrid(int grid) {
        if (timer != null) {
            timer.stop();
        }
        remainingSeconds = getTimeLimitByGrid(grid);
        timeLabel.setText("剩余时间：" + remainingSeconds + " s");

        timer = new Timer(1000, e -> {
            remainingSeconds--;
            timeLabel.setText("剩余时间：" + remainingSeconds + " s");
            if (remainingSeconds <= 0) {
                timer.stop();
                gameRunning = false;
                infoLabel.setText("挑战失败：时间用尽。");
                JOptionPane.showMessageDialog(this, "时间到，挑战失败！");
            }
        });
        timer.start();
    }

    private BufferedImage loadBuiltInImage(String name) {
        try {
                        File file1 = new File("resources", name);
            if (file1.exists()) {
                return ImageIO.read(file1);
            }

            File file2 = new File(name);
            if (file2.exists()) {
                return ImageIO.read(file2);
            }

            URL url = getClass().getResource("/" + name);
            if (url != null) {
                return ImageIO.read(url);
            }

            return null;
        } catch (Exception e) {
            return null;
        }
    }

    private BufferedImage loadAbsoluteImage(String path) {
        try {
            return ImageIO.read(new File(path));
        } catch (Exception e) {
            return null;
        }
    }

    @Override
    public void onSolved() {
        if (timer != null) {
            timer.stop();
        }
        gameRunning = false;
        infoLabel.setText("挑战成功！");
        JOptionPane.showMessageDialog(this, "恭喜，你在限定时间内完成了拼图！");
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(PuzzleGame::new);
    }
}
