import java.awt.BorderLayout;
import java.awt.Color;
import java.awt.Dimension;
import java.awt.FlowLayout;
import java.awt.Font;
import java.awt.GridLayout;
import java.awt.Toolkit;

import javax.swing.BorderFactory;
import javax.swing.JButton;
import javax.swing.JFrame;
import javax.swing.JOptionPane;
import javax.swing.JPanel;
import javax.swing.JTextField;
import javax.swing.border.MatteBorder;
import javax.swing.text.AbstractDocument;
import javax.swing.text.AttributeSet;
import javax.swing.text.BadLocationException;
import javax.swing.text.DocumentFilter;

public class SudokuUI extends JFrame {

    private static final int SIZE = 9;

    private final JTextField[][] cells = new JTextField[SIZE][SIZE];

    private int[][] board = SudokuSolver.sampleBoard();
    private final boolean[][] fixed = SudokuSolver.fixedFrom(board);

    // Empêche les boucles/effacements quand on modifie un champ "par code"
    private boolean updating = false;

    public SudokuUI() {
        super("Sudoku - Zin");

        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);

        JPanel gridPanel = new JPanel(new GridLayout(SIZE, SIZE));
        gridPanel.setBorder(BorderFactory.createEmptyBorder(10, 10, 10, 10));

        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                JTextField cell = createCell(row, col);
                cells[row][col] = cell;
                gridPanel.add(cell);
            }
        }

        JButton validateBtn = new JButton("Valider");
        validateBtn.addActionListener(e -> validateWholeGrid());

        JPanel controls = new JPanel(new FlowLayout(FlowLayout.CENTER));
        controls.add(validateBtn);

        JPanel root = new JPanel(new BorderLayout());
        root.add(gridPanel, BorderLayout.CENTER);
        root.add(controls, BorderLayout.SOUTH);

        setContentPane(root);
        loadBoardIntoUI();

        pack();
        setLocationRelativeTo(null);
        setVisible(true);
    }

    private void loadBoardIntoUI() {
        updating = true;
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                int v = board[r][c];
                JTextField tf = cells[r][c];

                if (v == 0) {
                    tf.setText("");
                    tf.setEditable(true);
                    tf.setBackground(Color.WHITE);
                } else {
                    tf.setText(String.valueOf(v));
                    tf.setEditable(false);
                    tf.setBackground(new Color(230, 230, 230));
                }
            }
        }
        updating = false;
    }

    private JTextField createCell(int row, int col) {
        JTextField tf = new JTextField();
        tf.setHorizontalAlignment(JTextField.CENTER);
        tf.setFont(new Font("SansSerif", Font.BOLD, 20));
        tf.setPreferredSize(new Dimension(45, 45));

        // Bordures un peu plus épaisses pour séparer les blocs 3x3
        int top = (row % 3 == 0) ? 2 : 1;
        int left = (col % 3 == 0) ? 2 : 1;
        int bottom = (row == 8) ? 2 : 1;
        int right = (col == 8) ? 2 : 1;
        tf.setBorder(new MatteBorder(top, left, bottom, right, Color.BLACK));

        // Filtre: autorise "" ou un seul chiffre 1..9
        ((AbstractDocument) tf.getDocument()).setDocumentFilter(new OneDigitFilter());

        // Quand l'utilisateur change le contenu, on essaie de l'appliquer au board
        tf.getDocument().addDocumentListener(new SimpleDocumentListener(() -> onCellChanged(row, col)));

        return tf;
    }

    private void onCellChanged(int row, int col) {
        if (updating) return;
        if (fixed[row][col]) return; // sécurité

        JTextField tf = cells[row][col];
        String text = tf.getText().trim();

        int previous = board[row][col];

        // effacer = remettre 0
        if (text.isEmpty()) {
            board[row][col] = 0;
            tf.setBackground(Color.WHITE);
            return;
        }

        int value = text.charAt(0) - '0';

        // Eviter l'auto-collision: on enlève temporairement la valeur précédente
        board[row][col] = 0;

        boolean ok = SudokuSolver.isValidPlacement(board, value, row, col);

        if (ok) {
            board[row][col] = value;
            tf.setBackground(Color.WHITE);
        } else {
            // revert immédiat, sans invokeLater (sinon ça efface en retard)
            board[row][col] = previous;

            updating = true;
            tf.setText(previous == 0 ? "" : String.valueOf(previous));
            updating = false;

            tf.setBackground(new Color(255, 200, 200));
            Toolkit.getDefaultToolkit().beep();
        }

        if (SudokuSolver.isSolved(board)) {
            JOptionPane.showMessageDialog(this, "GG 🎉 Sudoku résolu !");
        }
    }

    private void validateWholeGrid() {
        // reset couleurs d'abord (blanc pour jouables, gris pour fixes)
        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {
                if (fixed[r][c]) {
                    cells[r][c].setBackground(new Color(230, 230, 230));
                } else {
                    cells[r][c].setBackground(Color.WHITE);
                }
            }
        }

        boolean anyInvalid = false;

        for (int r = 0; r < SIZE; r++) {
            for (int c = 0; c < SIZE; c++) {

                String text = cells[r][c].getText().trim();
                if (text.isEmpty()) continue;

                int v = text.charAt(0) - '0';
                if (v < 1 || v > 9) {
                    cells[r][c].setBackground(new Color(255, 200, 200));
                    anyInvalid = true;
                    continue;
                }

                // Eviter l'auto-collision : on enlève temporairement la valeur
                int old = board[r][c];
                board[r][c] = 0;

                boolean ok = SudokuSolver.isValidPlacement(board, v, r, c);

                board[r][c] = old;

                if (!ok) {
                    cells[r][c].setBackground(new Color(255, 200, 200));
                    anyInvalid = true;
                }
            }
        }

        if (!anyInvalid) {
            JOptionPane.showMessageDialog(this, "✅ Tout est clean (pour l’instant)");
        } else {
            Toolkit.getDefaultToolkit().beep();
        }
    }

    // ---- Helpers ----

    private static final class OneDigitFilter extends DocumentFilter {
        @Override
        public void replace(FilterBypass fb, int offset, int length, String text, AttributeSet attrs)
                throws BadLocationException {

            String current = fb.getDocument().getText(0, fb.getDocument().getLength());
            String next = current.substring(0, offset) + (text == null ? "" : text) + current.substring(offset + length);

            // Autorise vide
            if (next.isEmpty()) {
                super.replace(fb, offset, length, text, attrs);
                return;
            }

            // Autorise un seul char 1..9
            if (next.length() == 1) {
                char ch = next.charAt(0);
                if (ch >= '1' && ch <= '9') {
                    super.replace(fb, offset, length, text, attrs);
                }
            }
            // sinon: ignore
        }

        @Override
        public void insertString(FilterBypass fb, int offset, String string, AttributeSet attr)
                throws BadLocationException {
            replace(fb, offset, 0, string, attr);
        }
    }

    @FunctionalInterface
    private interface DocCallback {
        void run();
    }

    private static final class SimpleDocumentListener implements javax.swing.event.DocumentListener {
        private final DocCallback cb;

        SimpleDocumentListener(DocCallback cb) {
            this.cb = cb;
        }

        @Override public void insertUpdate(javax.swing.event.DocumentEvent e) { cb.run(); }
        @Override public void removeUpdate(javax.swing.event.DocumentEvent e) { cb.run(); }
        @Override public void changedUpdate(javax.swing.event.DocumentEvent e) { cb.run(); }
    }
}
