import javax.swing.*;
import javax.swing.event.DocumentEvent;
import javax.swing.event.DocumentListener;
import javax.swing.text.StyledDocument;
import javax.swing.undo.CannotRedoException;
import javax.swing.undo.CannotUndoException;
import javax.swing.undo.UndoManager;
import java.awt.*;
import java.io.*;

public class DocumentInternalFrame extends JInternalFrame {

    private final JTextPane textPane;
    private File currentFile;
    private boolean modified = false;
    private boolean isNewFile = true;

    private static int untitledCount = 1;

    private final UndoManager undoManager = new UndoManager();

    public DocumentInternalFrame() {
        this(null);
    }

    public DocumentInternalFrame(File file) {
        super("", true, true, true, true);
        textPane = new JTextPane();
        setLayout(new BorderLayout());
        add(new JScrollPane(textPane), BorderLayout.CENTER);

        textPane.getDocument().addUndoableEditListener(undoManager);

        if (file != null) {
            loadFromFile(file);
            isNewFile = false;
        } else {
            setTitle("未命名" + (untitledCount++));
            isNewFile = true;
        }

        textPane.getDocument().addDocumentListener(new DocumentListener() {
            @Override public void insertUpdate(DocumentEvent e) { setModified(true); }
            @Override public void removeUpdate(DocumentEvent e) { setModified(true); }
            @Override public void changedUpdate(DocumentEvent e) { setModified(true); }
        });

        setSize(400, 300);
        setVisible(true);
    }

    public JTextPane getTextPane() {
        return textPane;
    }

    public StyledDocument getStyledDocument() {
        return textPane.getStyledDocument();
    }

    public File getCurrentFile() {
        return currentFile;
    }

    public boolean isModified() {
        return modified;
    }

    public void setModified(boolean m) {
        modified = m;
        updateTitle();
    }

    public void setCurrentFile(File file) {
        currentFile = file;
        if (file != null) {
            isNewFile = false;
        }
        updateTitle();
    }

    private void updateTitle() {
        String base;
        if (currentFile != null) {
            base = currentFile.getName();
        } else {
            base = getTitle();
            if (base == null || base.isEmpty()) {
                base = "未命名";
            }
        }
        if (modified) {
            setTitle("* " + base);
        } else {
            setTitle(base);
        }
    }

        public void loadFromFile(File file) {
        try (BufferedReader reader = new BufferedReader(new InputStreamReader(
                new FileInputStream(file), "UTF-8"))) {
            textPane.setText("");
            String line;
            StringBuilder sb = new StringBuilder();
            while ((line = reader.readLine()) != null) {
                sb.append(line).append(System.lineSeparator());
            }
            textPane.setText(sb.toString());
            currentFile = file;
            modified = false;
            isNewFile = false;
            undoManager.discardAllEdits();
            updateTitle();
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "打开文件失败: " + e.getMessage());
        }
    }

        public boolean save() {
        if (currentFile == null) {
            return false;
        }
        return saveAs(currentFile);
    }

        public boolean saveAs(File file) {
        try (BufferedWriter writer = new BufferedWriter(new OutputStreamWriter(
                new FileOutputStream(file), "UTF-8"))) {
            writer.write(textPane.getText());
            setCurrentFile(file);
            modified = false;
            undoManager.discardAllEdits();
            updateTitle();
            return true;
        } catch (IOException e) {
            JOptionPane.showMessageDialog(this, "保存文件失败: " + e.getMessage());
            return false;
        }
    }

    public boolean promptToSaveIfNeeded(Component parent) {
        if (!modified) return true;
        int result = JOptionPane.showConfirmDialog(parent,
                "文档已修改，是否保存？",
                "提示",
                JOptionPane.YES_NO_CANCEL_OPTION);
        if (result == JOptionPane.CANCEL_OPTION) return false;
        if (result == JOptionPane.YES_OPTION) {
            if (currentFile == null) {
                JFileChooser chooser = new JFileChooser();
                int opt = chooser.showSaveDialog(parent);
                if (opt == JFileChooser.APPROVE_OPTION) {
                    return saveAs(chooser.getSelectedFile());
                } else {
                    return false;
                }
            } else {
                return save();
            }
        }
        return true;
    }

        public void undo() {
        try {
            if (undoManager.canUndo()) {
                undoManager.undo();
            }
        } catch (CannotUndoException ignored) {}
    }

    public void redo() {
        try {
            if (undoManager.canRedo()) {
                undoManager.redo();
            }
        } catch (CannotRedoException ignored) {}
    }

    public boolean canUndo() {
        return undoManager.canUndo();
    }

    public boolean canRedo() {
        return undoManager.canRedo();
    }

    public boolean isNewFile() {
        return isNewFile;
    }
}
