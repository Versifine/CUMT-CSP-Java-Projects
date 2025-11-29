import javax.swing.*;
import javax.swing.text.SimpleAttributeSet;
import javax.swing.text.StyleConstants;
import java.awt.*;
import java.awt.event.ActionEvent;
import java.io.File;

public class SimpleMDIEditor extends JFrame {

    private final JDesktopPane desktopPane = new JDesktopPane();

    public SimpleMDIEditor() {
        setTitle("多文档文本编辑器 SimpleMDIExample");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(900, 600);
        setLocationRelativeTo(null);

        setLayout(new BorderLayout());
        add(desktopPane, BorderLayout.CENTER);

        setJMenuBar(createMenuBar());

        setVisible(true);
    }

    private JMenuBar createMenuBar() {
        JMenuBar bar = new JMenuBar();

                JMenu fileMenu = new JMenu("文件");
        fileMenu.add(new JMenuItem(new AbstractAction("新建") {
            @Override public void actionPerformed(ActionEvent e) {
                createNewDocument();
            }
        }));
        fileMenu.add(new JMenuItem(new AbstractAction("打开...") {
            @Override public void actionPerformed(ActionEvent e) {
                openDocument();
            }
        }));
        fileMenu.add(new JMenuItem(new AbstractAction("保存") {
            @Override public void actionPerformed(ActionEvent e) {
                saveDocument();
            }
        }));
        fileMenu.add(new JMenuItem(new AbstractAction("另存为...") {
            @Override public void actionPerformed(ActionEvent e) {
                saveDocumentAs();
            }
        }));
        fileMenu.addSeparator();
        fileMenu.add(new JMenuItem(new AbstractAction("退出") {
            @Override public void actionPerformed(ActionEvent e) {
                exitApplication();
            }
        }));

                JMenu editMenu = new JMenu("编辑");
        editMenu.add(new JMenuItem(new AbstractAction("撤销") {
            @Override public void actionPerformed(ActionEvent e) {
                DocumentInternalFrame f = getCurrentFrame();
                if (f != null) f.undo();
            }
        }));
        editMenu.add(new JMenuItem(new AbstractAction("重做") {
            @Override public void actionPerformed(ActionEvent e) {
                DocumentInternalFrame f = getCurrentFrame();
                if (f != null) f.redo();
            }
        }));
        editMenu.addSeparator();
                editMenu.add(new JMenuItem(new AbstractAction("剪切") {
            @Override public void actionPerformed(ActionEvent e) {
                DocumentInternalFrame f = getCurrentFrame();
                if (f != null) f.getTextPane().cut();
            }
        }));
        editMenu.add(new JMenuItem(new AbstractAction("复制") {
            @Override public void actionPerformed(ActionEvent e) {
                DocumentInternalFrame f = getCurrentFrame();
                if (f != null) f.getTextPane().copy();
            }
        }));
        editMenu.add(new JMenuItem(new AbstractAction("粘贴") {
            @Override public void actionPerformed(ActionEvent e) {
                DocumentInternalFrame f = getCurrentFrame();
                if (f != null) f.getTextPane().paste();
            }
        }));
        editMenu.add(new JMenuItem(new AbstractAction("全选") {
            @Override public void actionPerformed(ActionEvent e) {
                DocumentInternalFrame f = getCurrentFrame();
                if (f != null) f.getTextPane().selectAll();
            }
        }));
        editMenu.addSeparator();
                editMenu.add(new JMenuItem(new AbstractAction("查找...") {
            @Override public void actionPerformed(ActionEvent e) {
                showFindDialog();
            }
        }));
        editMenu.add(new JMenuItem(new AbstractAction("替换...") {
            @Override public void actionPerformed(ActionEvent e) {
                showReplaceDialog();
            }
        }));

                JMenu formatMenu = new JMenu("格式");

        formatMenu.add(new JMenuItem(new AbstractAction("粗体") {
            @Override public void actionPerformed(ActionEvent e) {
                applyTextStyle(TextStyle.BOLD);
            }
        }));
        formatMenu.add(new JMenuItem(new AbstractAction("斜体") {
            @Override public void actionPerformed(ActionEvent e) {
                applyTextStyle(TextStyle.ITALIC);
            }
        }));
        formatMenu.add(new JMenuItem(new AbstractAction("下划线") {
            @Override public void actionPerformed(ActionEvent e) {
                applyTextStyle(TextStyle.UNDERLINE);
            }
        }));
        formatMenu.addSeparator();
                formatMenu.add(new JMenuItem(new AbstractAction("左对齐") {
            @Override public void actionPerformed(ActionEvent e) {
                applyAlignment(StyleConstants.ALIGN_LEFT);
            }
        }));
        formatMenu.add(new JMenuItem(new AbstractAction("居中") {
            @Override public void actionPerformed(ActionEvent e) {
                applyAlignment(StyleConstants.ALIGN_CENTER);
            }
        }));
        formatMenu.add(new JMenuItem(new AbstractAction("右对齐") {
            @Override public void actionPerformed(ActionEvent e) {
                applyAlignment(StyleConstants.ALIGN_RIGHT);
            }
        }));

                JMenu windowMenu = new JMenu("窗口");
        windowMenu.add(new JMenuItem(new AbstractAction("层叠") {
            @Override public void actionPerformed(ActionEvent e) {
                cascadeWindows();
            }
        }));
        windowMenu.add(new JMenuItem(new AbstractAction("水平平铺") {
            @Override public void actionPerformed(ActionEvent e) {
                tileWindowsHorizontally();
            }
        }));
        windowMenu.add(new JMenuItem(new AbstractAction("垂直平铺") {
            @Override public void actionPerformed(ActionEvent e) {
                tileWindowsVertically();
            }
        }));

        bar.add(fileMenu);
        bar.add(editMenu);
        bar.add(formatMenu);
        bar.add(windowMenu);

        return bar;
    }

    private enum TextStyle { BOLD, ITALIC, UNDERLINE }

    private void applyTextStyle(TextStyle style) {
        DocumentInternalFrame frame = getCurrentFrame();
        if (frame == null) return;

        var textPane = frame.getTextPane();
        int start = textPane.getSelectionStart();
        int end = textPane.getSelectionEnd();
        if (start == end) return;

        SimpleAttributeSet attr = new SimpleAttributeSet();
        switch (style) {
            case BOLD -> StyleConstants.setBold(attr, true);
            case ITALIC -> StyleConstants.setItalic(attr, true);
            case UNDERLINE -> StyleConstants.setUnderline(attr, true);
        }
        frame.getStyledDocument().setCharacterAttributes(start, end - start, attr, false);
    }

        private void applyAlignment(int alignment) {
        DocumentInternalFrame frame = getCurrentFrame();
        if (frame == null) return;

        var textPane = frame.getTextPane();
        int start = textPane.getSelectionStart();
        int end = textPane.getSelectionEnd();
        if (start == end) {
            start = textPane.getCaretPosition();
            end = start;
        }

        SimpleAttributeSet attr = new SimpleAttributeSet();
        StyleConstants.setAlignment(attr, alignment);
        frame.getStyledDocument().setParagraphAttributes(start, end - start, attr, false);
    }

        private void createNewDocument() {
        DocumentInternalFrame frame = new DocumentInternalFrame();
        desktopPane.add(frame);
        try {
            frame.setSelected(true);
        } catch (Exception ignored) {}
    }

        private void openDocument() {
        JFileChooser chooser = new JFileChooser();
        int result = chooser.showOpenDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            File file = chooser.getSelectedFile();
            DocumentInternalFrame frame = new DocumentInternalFrame(file);
            desktopPane.add(frame);
            try {
                frame.setSelected(true);
            } catch (Exception ignored) {}
        }
    }

        private void saveDocument() {
        DocumentInternalFrame frame = getCurrentFrame();
        if (frame == null) return;

        if (!frame.save()) {
            saveDocumentAs();
        }
    }

        private void saveDocumentAs() {
        DocumentInternalFrame frame = getCurrentFrame();
        if (frame == null) return;

        JFileChooser chooser = new JFileChooser();
        int result = chooser.showSaveDialog(this);
        if (result == JFileChooser.APPROVE_OPTION) {
            frame.saveAs(chooser.getSelectedFile());
        }
    }

        private DocumentInternalFrame getCurrentFrame() {
        JInternalFrame f = desktopPane.getSelectedFrame();
        if (f instanceof DocumentInternalFrame) {
            return (DocumentInternalFrame) f;
        }
        return null;
    }

        private void exitApplication() {
        for (JInternalFrame frame : desktopPane.getAllFrames()) {
            if (frame instanceof DocumentInternalFrame docFrame) {
                if (!docFrame.promptToSaveIfNeeded(this)) {
                    return; // 用户取消
                }
            }
        }
        dispose();
        System.exit(0);
    }

        private void cascadeWindows() {
        JInternalFrame[] frames = desktopPane.getAllFrames();
        int x = 30, y = 30;
        int offset = 30;
        for (JInternalFrame f : frames) {
            try {
                f.setIcon(false);
                f.setMaximum(false);
            } catch (Exception ignored) {}
            f.setSize(400, 300);
            f.setLocation(x, y);
            x += offset;
            y += offset;
        }
    }

        private void tileWindowsHorizontally() {
        JInternalFrame[] frames = desktopPane.getAllFrames();
        if (frames.length == 0) return;

        int count = frames.length;
        int height = desktopPane.getHeight() / count;
        int width = desktopPane.getWidth();

        int y = 0;
        for (JInternalFrame f : frames) {
            try {
                f.setIcon(false);
                f.setMaximum(false);
            } catch (Exception ignored) {}
            f.setBounds(0, y, width, height);
            y += height;
        }
    }

        private void tileWindowsVertically() {
        JInternalFrame[] frames = desktopPane.getAllFrames();
        if (frames.length == 0) return;

        int count = frames.length;
        int width = desktopPane.getWidth() / count;
        int height = desktopPane.getHeight();

        int x = 0;
        for (JInternalFrame f : frames) {
            try {
                f.setIcon(false);
                f.setMaximum(false);
            } catch (Exception ignored) {}
            f.setBounds(x, 0, width, height);
            x += width;
        }
    }

        private void showFindDialog() {
        DocumentInternalFrame frame = getCurrentFrame();
        if (frame == null) return;

        String text = JOptionPane.showInputDialog(this, "输入要查找的内容：", "查找", JOptionPane.PLAIN_MESSAGE);
        if (text == null || text.isEmpty()) return;

        var textPane = frame.getTextPane();
        String all = textPane.getText();
        int pos = all.indexOf(text, textPane.getSelectionEnd()); // 从当前选择之后查找
        if (pos == -1) {
            pos = all.indexOf(text);
        }
        if (pos >= 0) {
            textPane.requestFocus();
            textPane.select(pos, pos + text.length());
        } else {
            JOptionPane.showMessageDialog(this, "未找到指定内容。");
        }
    }

    private void showReplaceDialog() {
        DocumentInternalFrame frame = getCurrentFrame();
        if (frame == null) return;

        JPanel panel = new JPanel(new GridLayout(2, 2, 5, 5));
        JTextField findField = new JTextField();
        JTextField replaceField = new JTextField();
        panel.add(new JLabel("查找内容："));
        panel.add(findField);
        panel.add(new JLabel("替换为："));
        panel.add(replaceField);

        int result = JOptionPane.showConfirmDialog(
                this, panel, "替换",
                JOptionPane.OK_CANCEL_OPTION,
                JOptionPane.PLAIN_MESSAGE
        );
        if (result != JOptionPane.OK_OPTION) return;

        String findText = findField.getText();
        String replaceText = replaceField.getText();
        if (findText == null || findText.isEmpty()) return;

        var textPane = frame.getTextPane();
        String all = textPane.getText();
        if (!all.contains(findText)) {
            JOptionPane.showMessageDialog(this, "未找到指定内容。");
            return;
        }
        all = all.replace(findText, replaceText);
        textPane.setText(all);
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(SimpleMDIEditor::new);
    }
}
