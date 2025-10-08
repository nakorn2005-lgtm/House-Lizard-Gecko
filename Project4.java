    package project4;

    import java.awt.*;
    import java.awt.event.*;
    import javax.swing.*;
    import java.util.ArrayList;
    import java.util.List;
    import static javax.swing.WindowConstants.EXIT_ON_CLOSE;

    //--------------------BACKGROUND----------------------//   
    class BGPanel extends JPanel {

        private final Image bg = new ImageIcon(Project4.class.getResource("/project4/image/background.png")).getImage();

        BGPanel() {
            setLayout(new BorderLayout());
        }

        @Override
        protected void paintComponent(Graphics g) {
            super.paintComponent(g);
            g.drawImage(bg, 0, 0, getWidth(), getHeight(), this);
        }

    }

    public class Project4 extends JFrame implements ActionListener {
    //--------------------FRAME----------------------//

        JRadioButton singlyButton;
        JRadioButton doublyButton;
        JRadioButton enqueueButton;
        JRadioButton dequeueButton;
        JRadioButton frontBT;
        JRadioButton rearBT;

        JTextField textField;
        JButton button;

        JButton historyBT;
        JLabel qSize;

        JLabel empty;
        CardLayout centerCards;
        JPanel centerWrapper;
        NodeCanvas nodeCanvas;

        //--------------QUEUE----------------//
        //SINGLY
        static class NodeSingly {

            String data;
            NodeSingly next;

            NodeSingly(String value) {
                data = value;
            }
        }
        private NodeSingly rearSingly = null;
        private int sizeSingly = 0;

        //DOUBLY
        static class NodeDoubly {

            String data;
            NodeDoubly next, prev;

            NodeDoubly(String value) {
                data = value;
            }
        }
        private NodeDoubly rearDoubly = null;
        private int sizeDoubly = 0;
        private int counter = 0;

        //HISTORY
        enum Mode {
            SINGLY, DOUBLY
        }

        static class HistoryItem {

            final String left, right;
            final boolean note;

            HistoryItem(String left, String right, boolean note) {
                this.left = left;
                this.right = right;
                this.note = note;
            }
        }

        final java.util.List<HistoryItem> history = new ArrayList<>();

        void addHistory(String left, String right) {
            history.add(new HistoryItem(left, right, false));
        }

        void addNodeNote(String note) {
            history.add(new HistoryItem(note, "", true));
        }

        Project4() {

            setTitle("House Lizard & Gecko");
            setSize(1200, 700);
            setLocation(200, 100);
            setResizable(true);
            setDefaultCloseOperation(EXIT_ON_CLOSE);

            BGPanel root = new BGPanel();
            setContentPane(root);

            //ICON
            ImageIcon icon = new ImageIcon(Project4.class.getResource("/project4/image/mariologo.png"));
            setIconImage(icon.getImage());

            //HEADING
            ImageIcon hlgtext = new ImageIcon(Project4.class.getResource("/project4/image/hlgtext.png"));
            Image resizedhlg = hlgtext.getImage().getScaledInstance(1000, 150, Image.SCALE_SMOOTH);
            JLabel headingLabel = new JLabel(new ImageIcon(resizedhlg));
            headingLabel.setOpaque(false);

            //SIZE + HISTORY
            qSize = new JLabel("Queue Size: 0");
            qSize.setFont(new Font("SansSerif", Font.PLAIN, 16));
            historyBT = new JButton("History");
            historyBT.addActionListener(this);

            JPanel topbar = new JPanel(new BorderLayout());
            topbar.setOpaque(false);
            topbar.add(qSize, BorderLayout.WEST);
            topbar.add(historyBT, BorderLayout.EAST);

            //RADIO
            Font rf = new Font("SansSerif", Font.PLAIN, 20);
            singlyButton = new JRadioButton("Singly Circular Queue");
            singlyButton.setOpaque(false);
            singlyButton.setFont(rf);
            doublyButton = new JRadioButton("Doubly Circular Queue");
            doublyButton.setOpaque(false);
            doublyButton.setFont(rf);
            ButtonGroup typeGroup = new ButtonGroup();
            typeGroup.add(singlyButton);
            typeGroup.add(doublyButton);
            singlyButton.setSelected(true);

            ActionListener typeListener = e -> refreshView();
            singlyButton.addActionListener(typeListener);
            doublyButton.addActionListener(typeListener);

            enqueueButton = new JRadioButton("Enqueue");
            enqueueButton.setOpaque(false);
            enqueueButton.setFont(rf);
            dequeueButton = new JRadioButton("Dequeue");
            dequeueButton.setOpaque(false);
            dequeueButton.setFont(rf);
            ButtonGroup opGroup = new ButtonGroup();
            opGroup.add(enqueueButton);
            opGroup.add(dequeueButton);
            enqueueButton.setSelected(true);

            frontBT = new JRadioButton("Front");
            frontBT.setOpaque(false);
            frontBT.setFont(rf);
            rearBT = new JRadioButton("Rear");
            rearBT.setOpaque(false);
            rearBT.setFont(rf);
            ButtonGroup sideGroup = new ButtonGroup();
            sideGroup.add(frontBT);
            sideGroup.add(rearBT);
            rearBT.setSelected(true);
            frontBT.setEnabled(false);
            rearBT.setEnabled(false);

            frontBT.addActionListener(typeListener);
            rearBT.addActionListener(typeListener);

            JPanel radioPanel = new JPanel(new GridBagLayout());
            radioPanel.setOpaque(false);
            radioPanel.setBorder(BorderFactory.createEmptyBorder(0, 0, 10, 0));
            GridBagConstraints r = new GridBagConstraints();
            r.insets = new Insets(5, 20, 5, 40);
            r.anchor = GridBagConstraints.CENTER;

            r.gridx = 0;
            r.gridy = 0;
            radioPanel.add(singlyButton, r);
            r.gridx = 0;
            r.gridy = 1;
            radioPanel.add(doublyButton, r);
            r.gridx = 1;
            r.gridy = 0;
            radioPanel.add(enqueueButton, r);
            r.gridx = 1;
            r.gridy = 1;
            radioPanel.add(dequeueButton, r);
            r.gridx = 2;
            r.gridy = 0;
            radioPanel.add(frontBT, r);
            r.gridx = 2;
            r.gridy = 1;
            radioPanel.add(rearBT, r);

            JPanel topStack = new JPanel();
            topStack.setOpaque(false);
            topStack.setLayout(new BoxLayout(topStack, BoxLayout.Y_AXIS));
            headingLabel.setAlignmentX(Component.CENTER_ALIGNMENT);
            radioPanel.setAlignmentX(Component.CENTER_ALIGNMENT);
            topStack.add(topbar);
            topStack.add(headingLabel);
            topStack.add(Box.createVerticalStrut(8));
            topStack.add(radioPanel);
            root.add(topStack, BorderLayout.NORTH);

            //NODE
            centerCards = new CardLayout();
            centerWrapper = new JPanel(centerCards);
            centerWrapper.setOpaque(false);

            JPanel emptyView = new JPanel(new BorderLayout());
            emptyView.setOpaque(false);
            empty = new JLabel("Empty");
            empty.setFont(new Font("SansSerif", Font.PLAIN, 22));
            empty.setHorizontalAlignment(SwingConstants.CENTER);
            emptyView.add(empty, BorderLayout.CENTER);

            nodeCanvas = new NodeCanvas();
            nodeCanvas.setOpaque(false);

            centerWrapper.add(emptyView, "EMPTY");
            centerWrapper.add(nodeCanvas, "CANVAS");
            centerCards.show(centerWrapper, "EMPTY");
            root.add(centerWrapper, BorderLayout.CENTER);

            //BOTTOM
            JPanel bottom = new JPanel();
            bottom.setOpaque(false);
            bottom.setLayout(new BoxLayout(bottom, BoxLayout.Y_AXIS));

            textField = new JTextField(15);
            textField.setPreferredSize(new Dimension(250, 50));
            textField.setAlignmentX(Component.CENTER_ALIGNMENT);
            textField.setFont(new Font("SansSerif", Font.PLAIN, 20));
            bottom.add(textField);

            bottom.add(Box.createRigidArea(new Dimension(0, 20)));

            button = new JButton("Submit");
            button.setPreferredSize(new Dimension(150, 55));
            button.setMaximumSize(new Dimension(150, 55));
            button.setAlignmentX(Component.LEFT_ALIGNMENT);
            button.addActionListener(this);

            JPanel buttonRow = new JPanel();
            buttonRow.setOpaque(false);
            buttonRow.setLayout(new BoxLayout(buttonRow, BoxLayout.X_AXIS));

            buttonRow.add(button);
            bottom.add(buttonRow);

            JPanel wrapper = new JPanel(new GridBagLayout());
            wrapper.setOpaque(false);
            wrapper.add(bottom, new GridBagConstraints());
            wrapper.setBorder(BorderFactory.createEmptyBorder(0, 0, 50, 0));
            root.add(wrapper, BorderLayout.SOUTH);

            setVisible(true);
        }

    //--------------------ACTIONS----------------------//
        private boolean isDoubly() {
            return doublyButton.isSelected();
        }

        private boolean isEnqueue() {
            return enqueueButton.isSelected();
        }

        private boolean isDequeue() {
            return dequeueButton.isSelected();
        }

        Mode currentMode = Mode.SINGLY;

        private void refreshView() {
            if (queueSize() == 0) {
                centerCards.show(centerWrapper, "EMPTY");
            } else {
                centerCards.show(centerWrapper, "CANVAS");
            }
            qSize.setText("Queue Size: " + queueSize());

            boolean enableSide = isDoubly();
            frontBT.setEnabled(enableSide);
            rearBT.setEnabled(enableSide);

            Mode newMode = isDoubly() ? Mode.DOUBLY : Mode.SINGLY;
            if (newMode != currentMode) {
                currentMode = newMode;
                addNodeNote(newMode == Mode.DOUBLY ? "Doubly Circular Queue!!" : "Singly Circular Queue!!");
            }

            nodeCanvas.revalidate();
            nodeCanvas.repaint();
        }

        //QUEUE OPS
        void enqueueCurrent(String val) {
            if (isDoubly()) {
                if (frontBT.isSelected()) {
                    enqueueDoublyFront(val);
                    addHistory("Enqueue (Front)", val);
                } else {
                    enqueueDoublyRear(val);
                    addHistory("Enqueue (Rear)", val);
                }
            } else {
                enqueueSingly(val);
                addHistory("Enqueue (Front)", val);
            }
        }

        String dequeueCurrent() {
            String out;
            if (isDoubly()) {
                if (frontBT.isSelected()) {
                    out = dequeueDoublyFront();
                    addHistory("Dequeue (Front)", out == null ? "" : out);
                } else {
                    out = dequeueDoublyRear();
                    addHistory("Dequeue (Rear)", out == null ? "" : out);
                }
            } else {
                out = dequeueSingly();
                addHistory("Dequeue (Front)", out == null ? "" : out);
            }
            return out;
        }

        int queueSize() {
            return isDoubly() ? sizeDoubly : sizeSingly;
        }

        List<String> snapshot() {
            return isDoubly() ? snapshotDoubly() : snapshotSingly();
        }

        //SINGLY
        void enqueueSingly(String val) {
            NodeSingly n = new NodeSingly(val);
            if (rearSingly == null) {
                n.next = n;
                rearSingly = n;
            } else {
                n.next = rearSingly.next;
                rearSingly.next = n;
                rearSingly = n;
            }
            sizeSingly++;
        }

        String dequeueSingly() {
            if (rearSingly == null) {
                return null;
            }
            NodeSingly front = rearSingly.next;
            String v = front.data;
            if (front == rearSingly) {
                rearSingly = null;
            } else {
                rearSingly.next = front.next;
            }
            sizeSingly = Math.max(0, sizeSingly - 1);
            return v;
        }

        List<String> snapshotSingly() {
            List<String> out = new ArrayList<>();
            if (rearSingly == null || sizeSingly == 0) {
                return out;
            }
            NodeSingly p = rearSingly.next;
            for (int i = 0; i < sizeSingly && p != null; i++) {
                out.add(p.data);
                p = p.next;
            }
            return out;
        }

        //DOUBLY
        void enqueueDoublyFront(String val) {
            NodeDoubly n = new NodeDoubly(val);
            if (rearDoubly == null) {
                n.next = n.prev = n;
                rearDoubly = n;
            } else {
                NodeDoubly front = rearDoubly.next;
                n.next = front;
                n.prev = rearDoubly;
                front.prev = n;
                rearDoubly.next = n;
            }
            sizeDoubly++;
        }

        void enqueueDoublyRear(String val) {
            NodeDoubly n = new NodeDoubly(val);
            if (rearDoubly == null) {
                n.next = n.prev = n;
                rearDoubly = n;
            } else {
                NodeDoubly front = rearDoubly.next;
                n.next = front;
                n.prev = rearDoubly;
                front.prev = n;
                rearDoubly.next = n;
                rearDoubly = n;
            }
            sizeDoubly++;
        }

        String dequeueDoublyFront() {
            if (rearDoubly == null) {
                return null;
            }
            NodeDoubly front = rearDoubly.next;
            String v = front.data;
            if (front == rearDoubly) {
                rearDoubly = null;
            } else {
                NodeDoubly newFront = front.next;
                rearDoubly.next = newFront;
                newFront.prev = rearDoubly;
            }
            sizeDoubly = Math.max(0, sizeDoubly - 1);
            return v;
        }

        String dequeueDoublyRear() {
            if (rearDoubly == null) {
                return null;
            }
            String v = rearDoubly.data;
            if (rearDoubly.next == rearDoubly) {
                rearDoubly = null;
            } else {
                NodeDoubly newRear = rearDoubly.prev;
                NodeDoubly front = rearDoubly.next;
                newRear.next = front;
                front.prev = newRear;
                rearDoubly = newRear;
            }
            sizeDoubly = Math.max(0, sizeDoubly - 1);
            return v;
        }

        List<String> snapshotDoubly() {
            List<String> out = new ArrayList<>();
            if (rearDoubly == null || sizeDoubly == 0) {
                return out;
            }
            NodeDoubly p = rearDoubly.next;
            for (int i = 0; i < sizeDoubly && p != null; i++) {
                out.add(p.data);
                p = p.next;
            }
            return out;
        }

        //--------------------HISTORY WINDOW----------------------//
        void showHistoryWindow() {
            JDialog dlg = new JDialog(this, "History", true);
            dlg.setSize(360, 520);
            Point main = this.getLocationOnScreen();
            Dimension mainSize = this.getSize();
            int dlgW = 360;
            int dlgH = 520;
            dlg.setLocation(main.x + mainSize.width - dlgW - 70, main.y + (mainSize.height - dlgH) / 3);
            dlg.setLayout(new BorderLayout());

            JPanel card = new JPanel(new BorderLayout()) {
                @Override
                protected void paintComponent(Graphics g) {
                    super.paintComponent(g);
                    Graphics2D g2 = (Graphics2D) g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(new Color(255, 255, 255, 230));
                    //g2.fillRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 20, 20);
                    g2.setColor(new Color(40, 40, 40));
                    g2.setStroke(new BasicStroke(2f));
                    //g2.drawRoundRect(6, 6, getWidth() - 12, getHeight() - 12, 20, 20);
                    g2.dispose();
                }
            };
            card.setOpaque(false);
            card.setBorder(BorderFactory.createEmptyBorder(12, 12, 12, 12));

            JPanel listPanel = new JPanel();
            listPanel.setOpaque(false);
            listPanel.setLayout(new BoxLayout(listPanel, BoxLayout.Y_AXIS));
            Font leftFont = new Font("SansSerif", Font.PLAIN, 18);
            Font rightFont = new Font("SansSerif", Font.BOLD, 18);
            Font noteFont = new Font("SansSerif", Font.BOLD, 18);

            for (HistoryItem it : history) {
                JPanel row = new JPanel(new BorderLayout()) {
                    @Override
                    protected void paintComponent(Graphics g) {
                        super.paintComponent(g);
                        Graphics2D g2 = (Graphics2D) g.create();
                        g2.setColor(new Color(40, 40, 40));
                        g2.setStroke(new BasicStroke(2f));
                        int y = getHeight() - 2;
                        g2.drawLine(0, y, getWidth(), y);
                        g2.dispose();
                    }
                };
                row.setOpaque(false);
                row.setBorder(BorderFactory.createEmptyBorder(8, 8, 8, 8));
                if (it.note) {
                    JLabel note = new JLabel(it.left);
                    note.setFont(noteFont);

                    row.add(note, BorderLayout.CENTER);
                } else {
                    JLabel left = new JLabel(it.left);
                    left.setFont(leftFont);
                    JLabel right = new JLabel(it.right);
                    right.setFont(rightFont);
                    row.add(left, BorderLayout.WEST);
                    row.add(right, BorderLayout.EAST);
                }
                listPanel.add(row);
            }

            JScrollPane scroll = new JScrollPane(listPanel, JScrollPane.VERTICAL_SCROLLBAR_ALWAYS, JScrollPane.HORIZONTAL_SCROLLBAR_ALWAYS);
            scroll.setOpaque(false);
            scroll.getViewport().setOpaque(false);
            scroll.setBorder(BorderFactory.createEmptyBorder());
            card.add(scroll, BorderLayout.CENTER);
            dlg.add(card, BorderLayout.CENTER);
            dlg.setVisible(true);
        }

        //--------------------CANVAS----------------------//
        class NodeCanvas extends JPanel {

            protected void paintComponent(Graphics g) {
                super.paintComponent(g);
                java.util.List<String> items = snapshot();
                int n = items.size();
                if (n == 0) {
                    return;
                }

                boolean doubly = isDoubly();

                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);

                int W = getWidth(), H = getHeight();

                final int NW0 = 100;
                final int NH0 = 100;
                final int GAP0 = 35;
                final int PADX = 20;
                final int PADY = 20;
                final int TAGH = 18;
                final int LOOPPAD0 = 60;

                int loopCount = doubly ? 2 : 1;

                int totalW0 = n * NW0 + (n - 1) * GAP0;
                int availW = Math.max(50, W - 2 * PADX);
                double scaleW = (double) availW / Math.max(1, totalW0);

                int neededH = NH0 + LOOPPAD0;
                int availH = Math.max(50, H - (2 * PADY + TAGH + 8));
                double scaleH = (double) availH / Math.max(1, neededH);

                double scale = Math.min(1.0, Math.min(scaleW, scaleH));
                scale = Math.max(0.2, scale);

                int NW = (int) Math.round(NW0 * scale);
                int NH = (int) Math.round(NH0 * scale);
                int GAP = Math.max(10, (int) Math.round(GAP0 * scale));
                int LOOPPAD = (int) Math.round(LOOPPAD0 * scale);
                int LOOPPAD2 = doubly ? Math.max(12, (int) Math.round(20 * scale)) : 0;

                int arrowBarb = Math.max(6, (int) Math.round(10 * scale));

                int totalW = n * NW + (n - 1) * GAP;
                int startX = Math.max(PADX, (W - totalW) / 2);

                int yMinTop = PADY + TAGH + 8;
                int yMaxTop = H - PADY - NH - LOOPPAD - (doubly ? LOOPPAD2 : 0);
                int yTop = clamp((H - NH) / 2, yMinTop, yMaxTop);

                int baseY1 = yTop + NH + LOOPPAD;
                int baseY2 = doubly ? Math.min(H - PADY - 10, baseY1 + LOOPPAD2) : baseY1;

                Point[] leftMid = new Point[n];
                Point[] rightMid = new Point[n];
                int[] rx = new int[n];

                for (int i = 0; i < n; i++) {
                    rx[i] = startX + i * (NW + GAP);
                    int ry = yTop;

                    g2.drawRect(rx[i], ry, NW, NH);

                    String s = items.get(i);
                    FontMetrics fm = g2.getFontMetrics();
                    int tx = rx[i] + (NW - fm.stringWidth(s)) / 2;
                    int ty = ry + (NH + fm.getAscent()) / 2 - 4;
                    g2.drawString(s, tx, ty);

                    leftMid[i] = new Point(rx[i], ry + NH / 2);
                    rightMid[i] = new Point(rx[i] + NW, ry + NH / 2);
                }

                for (int i = 0; i < n - 1; i++) {
                    drawArrow(g2, rightMid[i].x, rightMid[i].y, leftMid[i + 1].x, leftMid[i + 1].y, arrowBarb);
                }

                if (doubly) {
                    for (int i = 0; i < n - 1; i++) {
                        drawArrow(g2, leftMid[i + 1].x, leftMid[i + 1].y, rightMid[i].x, rightMid[i].y, arrowBarb);
                    }
                }

                g2.drawLine(rightMid[n - 1].x, rightMid[n - 1].y, rightMid[n - 1].x, baseY1);
                g2.drawLine(rightMid[n - 1].x, baseY1, leftMid[0].x, baseY1);
                drawArrow(g2, leftMid[0].x, baseY1, leftMid[0].x, leftMid[0].y, arrowBarb);

                if (doubly) {
                    g2.drawLine(leftMid[0].x, leftMid[0].y, leftMid[0].x, baseY2);
                    g2.drawLine(leftMid[0].x, baseY2, rightMid[n - 1].x, baseY2);
                    drawArrow(g2, rightMid[n - 1].x, baseY2, rightMid[n - 1].x, rightMid[n - 1].y, arrowBarb);
                }

                highlightTag(g2, new Point(rx[0] + NW / 2, yTop - 6), "FRONT", 0);
                highlightTag(g2, new Point(rx[n - 1] + NW / 2, yTop - 6), "REAR", 0);

                g2.dispose();
            }

            void drawArrow(Graphics2D g2, int x1, int y1, int x2, int y2, int barb) {
                g2.drawLine(x1, y1, x2, y2);
                double theta = Math.atan2(y2 - y1, x2 - x1);
                double phi = Math.toRadians(25);

                int xa = (int) (x2 - barb * Math.cos(theta - phi));
                int ya = (int) (y2 - barb * Math.sin(theta - phi));
                g2.drawLine(x2, y2, xa, ya);

                int xb = (int) (x2 - barb * Math.cos(theta + phi));
                int yb = (int) (y2 - barb * Math.sin(theta + phi));
                g2.drawLine(x2, y2, xb, yb);
            }

            void highlightTag(Graphics2D g2, Point p, String text, int dy) {
                FontMetrics fm = g2.getFontMetrics();
                int tw = fm.stringWidth(text) + 10;
                int th = fm.getHeight();
                int rx = p.x - tw / 2;
                int ry = p.y + dy - th;

                Color old = g2.getColor();
                g2.setColor(new Color(0, 0, 0, 170));
                g2.fillRoundRect(rx, ry, tw, th, 10, 10);
                g2.setColor(Color.WHITE);
                g2.drawString(text, rx + 5, ry + th - 4);
                g2.setColor(old);
            }

            int clamp(int v, int lo, int hi) {
                return Math.max(lo, Math.min(hi, v));
            }
        }

    //--------------------CONTROLL----------------------//   
        public void actionPerformed(ActionEvent e) {
            Object src = e.getSource();
            if (src == button) {
                if (!singlyButton.isSelected() && !doublyButton.isSelected()) {
                    JOptionPane.showMessageDialog(this, "Chose Queue Type FIRST!!", "WARNING", JOptionPane.WARNING_MESSAGE);
                    return;
                }
                if (isEnqueue()) {
                    String val = textField.getText().trim();
                    if (val.isEmpty()) {
                        val = "Node " + (++counter);
                    }
                    enqueueCurrent(val);
                    textField.setText("");
                } else if (isDequeue()) {
                    dequeueCurrent();
                }

                refreshView();
            } else if (src == historyBT) {
                showHistoryWindow();
            }
        }

        public static void main(String[] args) {
            SwingUtilities.invokeLater(Project4::new);
            System.out.println(23/2);
        }

    }
