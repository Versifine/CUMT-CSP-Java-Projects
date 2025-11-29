import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseAdapter;
import java.awt.event.MouseEvent;
import java.awt.image.BufferedImage;
import java.util.ArrayList;
import java.util.Collections;

public class PuzzlePanel extends JPanel {

    public interface PuzzleListener {
        void onSolved();
    }

    private int gridSize;
    private int pieceWidth;
    private int pieceHeight;
    private final ArrayList<PuzzlePiece> pieces = new ArrayList<>();
    private final PuzzleListener listener;

    private PuzzlePiece dragSource = null;

    private static final int PANEL_SIZE = 450;

    public PuzzlePanel(BufferedImage originalImage, int gridSize, PuzzleListener listener) {
        this.gridSize = gridSize;
        this.listener = listener;
        setLayout(new GridLayout(gridSize, gridSize, 0, 0));
        setPreferredSize(new Dimension(PANEL_SIZE, PANEL_SIZE));

        BufferedImage scaled = scaleToSquare(originalImage, PANEL_SIZE);
        cutImage(scaled);
        shuffle();
        redraw();
    }

    public void resetWithImage(BufferedImage img, int gridSize) {
        this.gridSize = gridSize;
        pieces.clear();
        removeAll();
        setLayout(new GridLayout(gridSize, gridSize, 0, 0));
        BufferedImage scaled = scaleToSquare(img, PANEL_SIZE);
        cutImage(scaled);
        shuffle();
        redraw();
    }

    public void shuffle() {
        Collections.shuffle(pieces);
        for (int i = 0; i < pieces.size(); i++) {
            pieces.get(i).currentIndex = i;
        }
    }

    private BufferedImage scaleToSquare(BufferedImage src, int size) {
        BufferedImage dst = new BufferedImage(size, size, BufferedImage.TYPE_INT_RGB);
        Graphics2D g2 = dst.createGraphics();
        g2.setRenderingHint(RenderingHints.KEY_INTERPOLATION, RenderingHints.VALUE_INTERPOLATION_BILINEAR);
        g2.drawImage(src, 0, 0, size, size, null);
        g2.dispose();
        return dst;
    }

    private void cutImage(BufferedImage image) {
        pieces.clear();
        pieceWidth = image.getWidth() / gridSize;
        pieceHeight = image.getHeight() / gridSize;

        int index = 0;
        for (int y = 0; y < gridSize; y++) {
            for (int x = 0; x < gridSize; x++) {
                BufferedImage sub = image.getSubimage(
                        x * pieceWidth,
                        y * pieceHeight,
                        pieceWidth,
                        pieceHeight
                );
                ImageIcon icon = new ImageIcon(sub);
                PuzzlePiece piece = new PuzzlePiece(icon, index, index);

                piece.addMouseListener(new MouseAdapter() {
                    @Override
                    public void mousePressed(MouseEvent e) {
                        dragSource = piece;
                        piece.setBorder(BorderFactory.createLineBorder(Color.RED, 2));
                    }

                    @Override
                    public void mouseReleased(MouseEvent e) {
                        if (dragSource == null) return;

                        Point panelPoint = SwingUtilities.convertPoint(
                                piece,
                                e.getPoint(),
                                PuzzlePanel.this
                        );
                        Component targetComp = PuzzlePanel.this.getComponentAt(panelPoint);
                        if (targetComp instanceof PuzzlePiece targetPiece) {
                            swapPieces(dragSource, targetPiece);
                            redraw();
                            if (checkWin()) {
                                if (listener != null) {
                                    listener.onSolved();
                                }
                                JOptionPane.showMessageDialog(PuzzlePanel.this, "拼图完成！");
                            }
                        }
                        dragSource.setBorder(BorderFactory.createLineBorder(Color.BLACK, 1));
                        dragSource = null;
                    }
                });

                pieces.add(piece);
                index++;
            }
        }
    }

    private void redraw() {
        removeAll();
        for (PuzzlePiece p : pieces) {
            add(p);
        }
        revalidate();
        repaint();
    }

    private void swapPieces(PuzzlePiece a, PuzzlePiece b) {
        if (a == b) return;
        int idxA = a.currentIndex;
        int idxB = b.currentIndex;

        a.currentIndex = idxB;
        b.currentIndex = idxA;

        Collections.swap(pieces, idxA, idxB);
    }

    private boolean checkWin() {
        for (PuzzlePiece p : pieces) {
            if (p.currentIndex != p.correctIndex) {
                return false;
            }
        }
        return true;
    }
}
