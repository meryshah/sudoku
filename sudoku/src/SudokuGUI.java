import javax.swing.*;
import javax.swing.border.*;
import javax.swing.event.*;
import java.awt.*;
import java.awt.event.*;
import java.util.*;

public class SudokuGUI {
    private static final int SIZE = 9;
    private JFrame frame;
    private JTextField[][] cells = new JTextField[SIZE][SIZE];
    private JLabel timerLabel;
    private javax.swing.Timer timer;
    private int seconds = 0;
    private boolean gameFinished = false;
    private JTextField selectedCell = null;  // خانه انتخاب شده

    private int[][] board = new int[SIZE][SIZE];
    private int[][] solution = new int[SIZE][SIZE];

    public SudokuGUI() {
        // تولید جدول جدید
        generateNewPuzzle();

        frame = new JFrame("Sudoku 9x9");
        frame.setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        frame.setSize(600, 600);
        frame.setLayout(new BorderLayout());

        JPanel boardPanel = new JPanel(new GridLayout(SIZE, SIZE));
        Font font = new Font("SansSerif", Font.BOLD, 20);

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                JTextField tf = new JTextField();
                final JTextField cell = tf;

                tf.setHorizontalAlignment(JTextField.CENTER);
                tf.setFont(font);

                if (board[i][j] != 0) {
                    tf.setText(String.valueOf(board[i][j]));
                    tf.setEditable(false);
                    tf.setBackground(Color.LIGHT_GRAY);
                } else {
                    // اضافه کردن listener برای خانه‌های خالی
                    final int row = i;
                    final int col = j;

                    // برای انتخاب خانه با کلیک
                    cell.addFocusListener(new FocusAdapter() {
                        @Override
                        public void focusGained(FocusEvent e) {
                            selectedCell = cell;
                        }
                    });

                    cell.getDocument().addDocumentListener(new DocumentListener() {
                        @Override
                        public void insertUpdate(DocumentEvent e) {
                            checkCell(row, col);
                        }
                        @Override
                        public void removeUpdate(DocumentEvent e) {
                            checkCell(row, col);
                        }
                        @Override
                        public void changedUpdate(DocumentEvent e) {
                            checkCell(row, col);
                        }
                    });



                }

                int top = (i % 3 == 0) ? 3 : 1;
                int left = (j % 3 == 0) ? 3 : 1;
                int bottom = (i == SIZE - 1) ? 3 : 1;
                int right = (j == SIZE - 1) ? 3 : 1;
                tf.setBorder(new MatteBorder(top, left, bottom, right, Color.BLACK));

                cells[i][j] = tf;
                boardPanel.add(tf);
            }
        }

        // پانل بالای تایمر و دکمه راهنما
        JPanel topPanel = new JPanel();
        timerLabel = new JLabel("Time: 0s");
        JButton hintButton = new JButton("Hint");

        hintButton.addActionListener(new ActionListener() {
            @Override
            public void actionPerformed(ActionEvent e) {
                giveHint();
            }
        });

        topPanel.add(timerLabel);
        topPanel.add(hintButton);

        frame.add(topPanel, BorderLayout.NORTH);
        frame.add(boardPanel, BorderLayout.CENTER);

        // تایمر هر 1 ثانیه
        timer = new javax.swing.Timer(1000, new ActionListener() {
            public void actionPerformed(ActionEvent e) {
                seconds++;
                timerLabel.setText("Time: " + seconds + "s");
            }
        });
        timer.start();

        frame.setVisible(true);
    }

    // تولید پازل جدید
    private void generateNewPuzzle() {
        // ساخت جدول کامل
        solution = new int[SIZE][SIZE];
        fillBoard(solution);

        // کپی کردن به board
        board = new int[SIZE][SIZE];
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                board[i][j] = solution[i][j];
            }
        }

        // حذف تعدادی خانه به صورت رندوم
        Random random = new Random();
        int cellsToRemove = 40 + random.nextInt(11); // بین 40 تا 50 خانه خالی

        while (cellsToRemove > 0) {
            int row = random.nextInt(SIZE);
            int col = random.nextInt(SIZE);

            if (board[row][col] != 0) {
                board[row][col] = 0;
                cellsToRemove--;
            }
        }
    }

    // پر کردن جدول به صورت کامل
    private boolean fillBoard(int[][] grid) {
        for (int row = 0; row < SIZE; row++) {
            for (int col = 0; col < SIZE; col++) {
                if (grid[row][col] == 0) {
                    // لیست اعداد 1 تا 9 به صورت رندوم
                    ArrayList<Integer> numbers = new ArrayList<>();
                    for (int i = 1; i <= 9; i++) {
                        numbers.add(i);
                    }
                    Collections.shuffle(numbers);

                    for (int num : numbers) {
                        if (isValid(grid, row, col, num)) {
                            grid[row][col] = num;

                            if (fillBoard(grid)) {
                                return true;
                            }

                            grid[row][col] = 0;
                        }
                    }
                    return false;
                }
            }
        }
        return true;
    }

    // بررسی معتبر بودن عدد در موقعیت مشخص
    private boolean isValid(int[][] grid, int row, int col, int num) {
        // بررسی سطر
        for (int i = 0; i < SIZE; i++) {
            if (grid[row][i] == num) {
                return false;
            }
        }

        // بررسی ستون
        for (int i = 0; i < SIZE; i++) {
            if (grid[i][col] == num) {
                return false;
            }
        }

        // بررسی مربع 3x3
        int startRow = row - row % 3;
        int startCol = col - col % 3;
        for (int i = 0; i < 3; i++) {
            for (int j = 0; j < 3; j++) {
                if (grid[startRow + i][startCol + j] == num) {
                    return false;
                }
            }
        }

        return true;
    }

    // بررسی صحت عدد وارد شده
    private void checkCell(final int row, final int col) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                String text = cells[row][col].getText().trim();

                if (text.isEmpty()) {
                    // اگر خالی شد، رنگ را برگردان به حالت عادی
                    cells[row][col].setBackground(Color.WHITE);
                    return;
                }

                try {
                    int value = Integer.parseInt(text);

                    if (value == solution[row][col]) {
                        // عدد درست است - سبز
                        cells[row][col].setBackground(new Color(144, 238, 144)); // سبز روشن

                        // بررسی اتمام بازی
                        checkGameCompletion();
                    } else {
                        // عدد غلط است - قرمز
                        cells[row][col].setBackground(new Color(255, 182, 193)); // قرمز روشن
                    }
                } catch (NumberFormatException e) {
                    // اگر عدد نیست، قرمز
                    cells[row][col].setBackground(new Color(255, 182, 193));
                }
            }
        });
    }

    // بررسی اتمام بازی
    private void checkGameCompletion() {
        if (gameFinished) return;

        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                String text = cells[i][j].getText().trim();

                // اگر خانه خالی بود یا عدد غلط بود
                if (text.isEmpty()) {
                    return;
                }

                try {
                    int value = Integer.parseInt(text);
                    if (value != solution[i][j]) {
                        return;
                    }
                } catch (NumberFormatException e) {
                    return;
                }
            }
        }

        // اگر به اینجا رسیدیم، یعنی بازی تمام شده
        gameFinished = true;
        timer.stop();
        showCongratulationsMessage();
    }

    // نمایش پیام تبریک
    private void showCongratulationsMessage() {
        int minutes = seconds / 60;
        int secs = seconds % 60;
        String timeStr = (minutes > 0) ?
                String.format("%d minutes  %d seconds", minutes, secs) :
                String.format("%d minutes", secs);

        String message = String.format(
                " Congratulations! you win! \n\n" +
                        "your time: %s\n\n" +
                        "do you want to start a new game?",
                timeStr
        );

        int option = JOptionPane.showConfirmDialog(
                frame,
                message,
                "Game Over",
                JOptionPane.YES_NO_OPTION,
                JOptionPane.INFORMATION_MESSAGE
        );

        if (option == JOptionPane.YES_OPTION) {
            // شروع بازی جدید
            frame.dispose();
            new SudokuGUI();
        } else {
            // بستن بازی
            System.exit(0);
        }
    }

    // دادن راهنما: خانه انتخاب شده را پر می‌کنیم
    private void giveHint() {
        if (selectedCell == null) {
            JOptionPane.showMessageDialog(frame,
                    "please select an empty cell!",
                    "warn",
                    JOptionPane.WARNING_MESSAGE);
            return;
        }

        // پیدا کردن موقعیت خانه انتخاب شده
        for (int i = 0; i < SIZE; i++) {
            for (int j = 0; j < SIZE; j++) {
                if (cells[i][j] == selectedCell) {
                    if (selectedCell.getText().isEmpty() ||
                            !selectedCell.getBackground().equals(new Color(144, 238, 144))) {
                        selectedCell.setText(String.valueOf(solution[i][j]));
                        selectedCell.setForeground(Color.BLUE); // عدد راهنما آبی
                        selectedCell.setBackground(new Color(144, 238, 144)); // سبز
                        return;
                    } else {
                        JOptionPane.showMessageDialog(frame,
                                "این خانه قبلاً به درستی پر شده است!",
                                "اطلاعات",
                                JOptionPane.INFORMATION_MESSAGE);
                        return;
                    }
                }
            }
        }
    }

    public static void main(String[] args) {
        SwingUtilities.invokeLater(new Runnable() {
            @Override
            public void run() {
                new SudokuGUI();
            }
        });
    }
}