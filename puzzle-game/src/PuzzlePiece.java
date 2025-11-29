import javax.swing.*;
import java.awt.*;

public class PuzzlePiece extends JLabel {
    public int correctIndex;
    public int currentIndex;

    public PuzzlePiece(ImageIcon icon, int correctIndex, int currentIndex) {
        super(icon);
        this.correctIndex = correctIndex;
        this.currentIndex = currentIndex;
        setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
        setOpaque(true);
        setBackground(Color.BLACK);
    }
}
