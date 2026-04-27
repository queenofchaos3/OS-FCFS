// to run in desktop only: in vs code terminal = javac FCFS_GUI_Adv.java --> java FCFS_GUI_Adv
// to run on web: in terminal/windows powershell = cd C:\OS_Proj\webapp --> npm run dev

import java.awt.*;
import java.awt.event.*;
import java.util.*;
import java.util.List;
import java.util.Timer;
import javax.swing.*;
import javax.swing.table.*;

public class FCFS_GUI_Adv extends JFrame {

    // ── Palette ──────────────────────────────────────────────────────────────
    static final Color SKY_TOP  = new Color(135, 206, 250);
    static final Color SKY_BOT  = new Color(200, 235, 255);
    static final Color CL_WHITE = new Color(255, 255, 255, 230);
    static final Color OR       = new Color(255, 140,  30);
    static final Color GR       = new Color( 60, 170,  60);
    static final Color OR_DK    = new Color(180,  80,  10);
    static final Color GRASS_LT = new Color( 80, 180,  60);
    static final Color GRASS_DK = new Color( 50, 140,  40);
    static final Color SOIL_LT  = new Color(160, 110,  60);
    static final Color SOIL_DK  = new Color(110,  75,  35);
    static final Color BK       = new Color(  0,   0,   0);
    static final Color BW       = new Color(255, 255, 255);
    static final Color BP       = new Color(255, 182, 193);  // bunny pink
    static final Color TXT      = new Color( 25,  15,   5);  // dark text

    // 1 logical pixel = P×P screen pixels
    static final int P = 3;

    // ── Data ─────────────────────────────────────────────────────────────────
    static class Call {
        int id, at, bt, startTime, endTime, waitTime;
        Color color;
        static final Color[] PAL = {
            new Color(230,80,60),  new Color(240,170,30), new Color(60,190,100),
            new Color(50,140,220), new Color(180,70,210), new Color(30,200,190),
            new Color(230,110,170),new Color(160,210,60)
        };
        Call(int id, int at, int bt) {
            this.id=id; this.at=at; this.bt=bt;
            this.color = PAL[(id-1) % PAL.length];
        }
    }

    List<Call> calls  = new ArrayList<>();
    int        nextId = 1;

    SkyPanel   sky;
    FieldPanel field;
    GanttPanel gantt;

    public FCFS_GUI_Adv() {
        super("🐰 Bunny FCFS Scheduler");
        setDefaultCloseOperation(EXIT_ON_CLOSE);
        setSize(1000, 840);
        setLocationRelativeTo(null);
        setResizable(false);
        setLayout(new BorderLayout());

        sky   = new SkyPanel();
        field = new FieldPanel();
        gantt = new GanttPanel();

        JSplitPane split = new JSplitPane(JSplitPane.VERTICAL_SPLIT, field, gantt);
        split.setDividerLocation(280);
        split.setDividerSize(5);
        split.setBorder(null);

        add(sky,   BorderLayout.NORTH);
        add(split, BorderLayout.CENTER);
        setVisible(true);
    }

    // =========================================================================
    //  PIXEL-ART DRAWING
    // =========================================================================

    /** Paint one logical pixel at grid (gx, gy) from top-left (ox, oy). */
    static void px(Graphics2D g, int ox, int oy, int gx, int gy, Color c) {
        g.setColor(c);
        g.fillRect(ox + gx*P, oy + gy*P, P, P);
    }

    /**
     * Pixel-art bunny — SITTING pose, 13 cols × 18 rows.
     *
     * Carefully hand-mapped from the reference photo:
     *   - Two tall thin ears, white with pink inner strip
     *   - Round white head, black dot eyes, pink dot nose
     *   - Plump white body
     *   - Two stubby legs / feet at the bottom
     *
     * Key: B=black outline, W=white, K=pink, .=transparent
     */
    static void drawBunnySit(Graphics2D g, int ox, int oy) {
        //        0123456789012   (13 cols)
        String[] rows = {
            "....BBBBB....",  //  0  ear tops
            "...BB.B.BB...",  //  1  ears outer
            "...BWKBKWB...",  //  2  ears — white + pink centre
            "...BWKBKWB...",  //  3
            "...BWKBKWB...",  //  4
            "...BWWBWWB...",  //  5  ears lower
            "..BBBWWWBBB..",  //  6  head top (ears join head)
            "..BWWWWWWWB..",  //  7  head
            "..BWBBWBBWB..",  //  8  eyes  (B = pupils)
            "..BWWWWWWWB..",  //  9
            "..BWWWKWWWB..",  // 10  nose  (K = pink)
            "..BBBWWWBBB..",  // 11  chin
            "..BWWWWWWWB..",  // 12  body top
            "..BWWWWWWWB..",  // 13
            "..BWWWWWWWB..",  // 14
            "..BBBWWWBBB..",  // 15  body bottom
            "...BB.B.BB...",  // 16  legs
            "...BB.B.BB...",  // 17  feet
        };
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                if      (ch == 'B') px(g, ox, oy, c, r, BK);
                else if (ch == 'W') px(g, ox, oy, c, r, BW);
                else if (ch == 'K') px(g, ox, oy, c, r, BP);
            }
        }
    }

    /**
     * Pixel-art bunny — RUNNING/HOPPING pose, 13 cols × 18 rows.
     * Same head as sitting bunny but with body leaning forward and legs extended.
     * facingRight=true  →  hops to the right
     * facingRight=false →  mirrored, hops to the left
     */
    static void drawBunnyRun(Graphics2D g, int ox, int oy, boolean facingRight) {
        //        0123456789012   (13 cols)
        String[] rows = {
            "....BBBBB....",  //  0  ear tops
            "...BB.B.BB...",  //  1
            "...BWKBKWB...",  //  2  ears with pink
            "...BWKBKWB...",  //  3
            "...BWKBKWB...",  //  4
            "...BWWBWWB...",  //  5
            "..BBBWWWBBB..",  //  6  head top
            "..BWWWWWWWB..",  //  7
            "..BWBBWBBWB..",  //  8  eyes
            "..BWWWWWWWB..",  //  9
            "..BWWWKWWWB..",  // 10  nose
            ".BBBBBWBBBBB.",  // 11  neck/body top — wider, leaning
            ".BWWWWWWWWWB.",  // 12  body
            ".BWWWWWWWWWB.",  // 13
            "..BBBWWWWBB..",  // 14  body bottom
            "....BBWBB....",  // 15  hind legs up
            "...BB.B.BB...",  // 16  legs
            "..BB..B..BB..",  // 17  feet extended
        };
        int W = 13;
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < W; c++) {
                // mirror by reading the column in reverse when facing left
                int srcCol = facingRight ? c : (W - 1 - c);
                if (srcCol >= row.length()) continue;
                char ch = row.charAt(srcCol);
                if      (ch == 'B') px(g, ox, oy, c, r, BK);
                else if (ch == 'W') px(g, ox, oy, c, r, BW);
                else if (ch == 'K') px(g, ox, oy, c, r, BP);
            }
        }
    }

    /**
     * Pixel-art carrot — 5 cols × 10 rows.
     */
    static void drawCarrot(Graphics2D g, int ox, int oy) {
        String[] rows = {
            ".GGG.",  // 0  leaves
            "GGGGG",  // 1
            ".GGG.",  // 2
            ".OOO.",  // 3  body
            ".OOO.",  // 4
            ".OOO.",  // 5
            ".OOO.",  // 6
            "..O..",  // 7  taper
            "..O..",  // 8
            "..D..",  // 9  tip
        };
        for (int r = 0; r < rows.length; r++) {
            String row = rows[r];
            for (int c = 0; c < row.length(); c++) {
                char ch = row.charAt(c);
                if      (ch == 'G') px(g, ox, oy, c, r, GR);
                else if (ch == 'O') px(g, ox, oy, c, r, OR);
                else if (ch == 'D') px(g, ox, oy, c, r, OR_DK);
            }
        }
    }

    // =========================================================================
    //  SKY / INPUT PANEL  (height 335 — baskets live below buttons)
    // =========================================================================
    class SkyPanel extends JPanel {
        JTextField atField, btField;
        JButton    addBtn, randomBtn, runBtn, clearBtn;

        boolean animating = false;
        float   lx, ly, rx, ry;
        int     hopFrame, hopCount;
        static final int HOP_FRAMES = 18;
        static final int TOTAL_HOPS = 4;
        float   lTargX, rTargX, targY;
        float   lStartX, rStartX;

        boolean dropping  = false;
        int     dropFrame = 0;
        float   carrotLX, carrotLY, carrotRX, carrotRY;

        int pendAT, pendBT;

        // Baskets — comfortably below the buttons (buttons at y≈128, baskets at y=258)
        static final int BASK_LX = 110;
        static final int BASK_RX = 360;
        static final int BASK_Y  = 258;

        SkyPanel() {
            setPreferredSize(new Dimension(1000, 335));
            setLayout(null);
            setOpaque(false);

            JLabel atLbl = mkLabel("Arrival Time:");
            atLbl.setBounds(55, 48, 160, 26);
            add(atLbl);

            JLabel btLbl = mkLabel("Burst Time:");
            btLbl.setBounds(260, 48, 160, 26);
            add(btLbl);

            atField = mkField();
            atField.setBounds(55, 76, 120, 36);
            add(atField);

            btField = mkField();
            btField.setBounds(260, 76, 120, 36);
            add(btField);

            // Buttons at y=128 — well above baskets at y=258
            addBtn    = mkBtn("➕ ADD",    new Color(230,110,20));
            randomBtn = mkBtn("🎲 RANDOM", new Color(45,155,45));
            runBtn    = mkBtn("▶  RUN",    new Color(45,120,215));
            clearBtn  = mkBtn("✖ CLEAR",   new Color(195,55,55));

            addBtn   .setBounds( 55, 128, 120, 36);
            randomBtn.setBounds(195, 128, 142, 36);
            runBtn   .setBounds(355, 128, 120, 36);
            clearBtn .setBounds(495, 128, 120, 36);

            add(addBtn); add(randomBtn); add(runBtn); add(clearBtn);

            JLabel tip = mkLabel("← type AT & BT, then ADD");
            tip.setForeground(new Color(40, 28, 8, 180));
            tip.setBounds(660, 88, 320, 24);
            add(tip);

            addBtn   .addActionListener(e -> handleAdd());
            randomBtn.addActionListener(e -> handleRandom());
            runBtn   .addActionListener(e -> handleRun());
            clearBtn .addActionListener(e -> handleClear());
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);

            // Sky gradient
            g2.setPaint(new GradientPaint(0,0, SKY_TOP, 0,getHeight(), SKY_BOT));
            g2.fillRect(0, 0, getWidth(), getHeight());

            // Clouds
            drawCloud(g2,  30, 14, 120);
            drawCloud(g2, 390,  6, 100);
            drawCloud(g2, 630, 20, 130);
            drawCloud(g2, 860, 10,  90);

            // Sun
            drawSun(g2, 940, 44);

            // Baskets
            drawBasket(g2, BASK_LX, BASK_Y, OR, "AT Basket");
            drawBasket(g2, BASK_RX, BASK_Y, GR, "BT Basket");

            // ── Hop phase: bunnies carrying carrots ──────────────────────────
            if (animating && !dropping) {
                drawBunnyRun(g2, (int)lx, (int)ly, true);
                drawCarrot  (g2, (int)lx + 10*P, (int)ly + 10*P);

                drawBunnyRun(g2, (int)rx, (int)ry, false);
                drawCarrot  (g2, (int)rx +  1*P, (int)ry + 10*P);
            }
            // ── Drop phase: bunnies parked, carrots fall ─────────────────────
            if (animating && dropping) {
                drawBunnyRun(g2, (int)lx, (int)ly, true);
                drawBunnyRun(g2, (int)rx, (int)ry, false);
                drawCarrot  (g2, (int)carrotLX, (int)carrotLY);
                drawCarrot  (g2, (int)carrotRX, (int)carrotRY);
            }

            g2.dispose();
            super.paintChildren(g);
        }

        void startAddAnim(int at, int bt) {
            pendAT = at; pendBT = bt;
            lStartX = -13*P - 30;
            rStartX = getWidth() + 30;
            lx = lStartX; rx = rStartX;
            lTargX = BASK_LX - 2;
            rTargX = BASK_RX - 2;
            targY  = BASK_Y  - 18*P - 2;
            ly = targY; ry = targY;
            hopFrame = 0; hopCount = 0;
            dropping = false; animating = true;

            Timer t = new Timer(true);
            t.scheduleAtFixedRate(new TimerTask() {
                @Override public void run() {
                    if (dropping) {
                        dropFrame++;
                        carrotLY += 7;
                        carrotRY += 7;
                        if (dropFrame > 14) {
                            animating = false; dropping = false;
                            calls.add(new Call(nextId++, pendAT, pendBT));
                            SwingUtilities.invokeLater(() -> field.refresh());
                            t.cancel();
                        }
                        SwingUtilities.invokeLater(() -> repaint());
                        return;
                    }
                    hopFrame++;
                    int totalF = TOTAL_HOPS * HOP_FRAMES;
                    float prog = Math.min((float)(hopCount*HOP_FRAMES + hopFrame)/totalF, 1f);
                    lx = lStartX + (lTargX - lStartX) * prog;
                    rx = rStartX + (rTargX - rStartX) * prog;
                    float bounce = (float) Math.sin((float)hopFrame/HOP_FRAMES * Math.PI) * 26f;
                    ly = targY - bounce;
                    ry = targY - bounce;
                    if (hopFrame >= HOP_FRAMES) {
                        hopFrame = 0; hopCount++;
                        if (hopCount >= TOTAL_HOPS) {
                            lx = lTargX; ly = targY;
                            rx = rTargX; ry = targY;
                            dropping  = true; dropFrame = 0;
                            carrotLX  = lx + 10*P; carrotLY = ly + 10*P;
                            carrotRX  = rx +  1*P; carrotRY = ry + 10*P;
                        }
                    }
                    SwingUtilities.invokeLater(() -> repaint());
                }
            }, 0, 16);
        }

        void drawCloud(Graphics2D g2, int x, int y, int w) {
            int h = w / 3;
            g2.setColor(CL_WHITE);
            g2.fillOval(x,         y,      w*2/5, h+10);
            g2.fillOval(x+w/5,     y-h/2,  w*2/5, h+12);
            g2.fillOval(x+w*2/5,   y-h/4,  w*2/5, h+8);
            g2.fillOval(x+w*3/5,   y,      w*2/5, h+6);
            g2.fillRect(x,         y+h/2,  w,     h/2+4);
        }

        void drawBasket(Graphics2D g2, int x, int y, Color rimColor, String label) {
            int[] bxs = {x+3, x+52, x+46, x+9};
            int[] bys = {y,   y,    y+34,  y+34};
            g2.setColor(new Color(148, 92, 32));
            g2.fillPolygon(bxs, bys, 4);
            g2.setColor(new Color(112, 68, 18));
            for (int i = 6; i < 34; i += 7) g2.fillRect(x+3, y+i, 49, 2);
            g2.setColor(rimColor);
            g2.fillRect(x-2, y-4, 58, 7);
            g2.setColor(BK);
            g2.setStroke(new BasicStroke(2));
            g2.drawRect(x-2, y-4, 58, 7);
            g2.setStroke(new BasicStroke(1));
            g2.setColor(new Color(130,78,22));
            g2.setStroke(new BasicStroke(3));
            g2.drawArc(x+12, y-26, 34, 28, 0, 180);
            g2.setStroke(new BasicStroke(1));
            g2.setColor(TXT);
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            g2.drawString(label, x+4, y+52);
        }

        void drawSun(Graphics2D g2, int cx, int cy) {
            g2.setColor(new Color(255, 210, 40));
            g2.setStroke(new BasicStroke(3));
            for (int a = 0; a < 360; a += 45) {
                double r = Math.toRadians(a);
                g2.drawLine(cx+(int)(22*Math.cos(r)), cy+(int)(22*Math.sin(r)),
                            cx+(int)(34*Math.cos(r)), cy+(int)(34*Math.sin(r)));
            }
            g2.setStroke(new BasicStroke(1));
            g2.fillOval(cx-18, cy-18, 36, 36);
            g2.setColor(new Color(210,150,0));
            g2.drawOval(cx-18, cy-18, 36, 36);
            g2.setColor(new Color(150,95,0));
            g2.fillOval(cx-7, cy-5, 4, 4);
            g2.fillOval(cx+3, cy-5, 4, 4);
            g2.drawArc(cx-5, cy+2, 10, 6, 0, -180);
        }
    }

    // =========================================================================
    //  CARROT FIELD / TABLE PANEL
    // =========================================================================
    class FieldPanel extends JPanel {
        DefaultTableModel model;
        JTable            table;
        JLabel            avgLbl;

        FieldPanel() {
            setLayout(new BorderLayout(0, 4));
            setOpaque(false);

            String[] cols = {"ID  (🥕 = 1 call)", "Arrival Time", "Burst Time",
                             "Start Time", "End Time", "Wait Time"};
            model = new DefaultTableModel(cols, 0) {
                public boolean isCellEditable(int r, int c) { return false; }
            };
            table = new JTable(model);
            table.setFont(new Font("Monospaced", Font.PLAIN, 13));
            table.setRowHeight(34);
            table.setGridColor(new Color(200, 174, 128));
            table.setDefaultRenderer(Object.class, new DefaultTableCellRenderer() {
                public Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                    JLabel l = (JLabel) super.getTableCellRendererComponent(
                                             t, v, sel, foc, row, col);
                    l.setHorizontalAlignment(CENTER);
                    l.setFont(col == 0
                        ? new Font("Dialog",    Font.PLAIN, 15)
                        : new Font("Monospaced", Font.BOLD, 13));
                    l.setForeground(TXT);
                    l.setBackground(sel ? new Color(255,198,90)
                        : row%2==0 ? new Color(255,248,228) : new Color(240,255,225));
                    return l;
                }
            });

            // ── Table header — DARK text on orange so it's always readable ──
            JTableHeader hdr = table.getTableHeader();
            hdr.setFont(new Font("Monospaced", Font.BOLD, 13));
            hdr.setBackground(OR);
            hdr.setForeground(TXT);            // ← was Color.WHITE (invisible); now dark
            hdr.setDefaultRenderer(new DefaultTableCellRenderer() {
                {
                    setHorizontalAlignment(CENTER);
                    setOpaque(true);
                }
                public Component getTableCellRendererComponent(
                        JTable t, Object v, boolean sel, boolean foc, int row, int col) {
                    JLabel l = (JLabel) super.getTableCellRendererComponent(
                                             t, v, sel, foc, row, col);
                    l.setBackground(OR);
                    l.setForeground(TXT);
                    l.setFont(new Font("Monospaced", Font.BOLD, 13));
                    l.setHorizontalAlignment(CENTER);
                    l.setBorder(BorderFactory.createMatteBorder(0,0,2,1,OR_DK));
                    return l;
                }
            });

            JScrollPane scroll = new JScrollPane(table);
            scroll.setBorder(BorderFactory.createLineBorder(OR, 3));

            avgLbl = new JLabel("🥕 Avg Wait: —  |  Calls: 0", JLabel.CENTER);
            avgLbl.setFont(new Font("Monospaced", Font.BOLD, 14));
            avgLbl.setForeground(TXT);
            avgLbl.setOpaque(true);
            avgLbl.setBackground(new Color(255, 215, 140));
            avgLbl.setBorder(BorderFactory.createLineBorder(OR_DK, 2));

            add(scroll, BorderLayout.CENTER);
            add(avgLbl, BorderLayout.SOUTH);
        }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setPaint(new GradientPaint(0,0, SOIL_LT, 0,getHeight(), SOIL_DK));
            g2.fillRect(0, 0, getWidth(), getHeight());
            for (int i = 0; i < 16; i++) drawCarrot(g2, 12 + i*62, 3);
            g2.dispose();
            super.paintChildren(g);
        }

        void refresh() {
            model.setRowCount(0);
            boolean hr = gantt.hasResult;
            for (Call c : calls) {
                StringBuilder cs = new StringBuilder();
                for (int i = 0; i < c.id; i++) cs.append("🥕");
                model.addRow(new Object[]{
                    cs.toString(), c.at, c.bt,
                    hr ? c.startTime : "—",
                    hr ? c.endTime   : "—",
                    hr ? c.waitTime  : "—"
                });
            }
            if (hr && !calls.isEmpty()) {
                double avg = calls.stream().mapToInt(c -> c.waitTime).average().orElse(0);
                avgLbl.setText(String.format("🥕 Avg Wait: %.2f units  |  Calls: %d",
                               avg, calls.size()));
            } else {
                avgLbl.setText("🥕 Avg Wait: —  |  Calls: " + calls.size());
            }
        }
    }

    // =========================================================================
    //  GANTT / GRASS PANEL
    // =========================================================================
    class GanttPanel extends JPanel {
        boolean    hasResult   = false;
        List<Call> result      = new ArrayList<>();
        int        filledSlots = 0;

        boolean hopAnim = false;
        float   bx, by, bDestX, bDestY, bSrcX, bSrcY;
        int     bHopF, bHopC;
        static final int BHF = 22;   // frames per hop (slower = nicer)
        static final int BHC =  4;   // hops before landing

        GanttPanel() { setOpaque(false); }

        @Override protected void paintComponent(Graphics g) {
            Graphics2D g2 = (Graphics2D) g.create();
            g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_OFF);
            int W = getWidth(), H = getHeight();

            // Sky strip
            g2.setColor(SKY_BOT);
            g2.fillRect(0, 0, W, 28);

            // Grass
            g2.setColor(GRASS_LT);
            g2.fillRect(0, 22, W, 24);
            g2.setColor(GRASS_DK);
            for (int x = 2; x < W; x += 8) {
                g2.fillRect(x,   18, 3, 10);
                g2.fillRect(x+4, 16, 3, 13);
            }
            g2.setColor(new Color(38,108,28));
            g2.fillRect(0, 46, W, 8);

            // Soil
            g2.setPaint(new GradientPaint(0,54, SOIL_LT, 0,H, SOIL_DK));
            g2.fillRect(0, 54, W, H-54);

            // Title — dark so always visible
            g2.setColor(TXT);
            g2.setFont(new Font("Monospaced", Font.BOLD, 14));
            g2.drawString("GANTT CHART", 12, 18);

            if (!hasResult || result.isEmpty()) {
                g2.setColor(new Color(148,112,55));
                g2.setFont(new Font("Monospaced", Font.BOLD, 15));
                g2.drawString("Press  RUN  to watch the bunnies hop in!", 200, 115);
                for (int i = 0; i < 3; i++) drawBunnySit(g2, 55 + i*85, 62);
                g2.dispose(); return;
            }

            int   maxEnd = result.stream().mapToInt(c -> c.endTime).max().orElse(1);
            int   areaW  = W - 22;
            int   slotY  = 58, slotH = 95;
            float scale  = (float)areaW / maxEnd;

            for (int i = 0; i < result.size(); i++) {
                Call c    = result.get(i);
                int  bxS  = 10 + (int)(c.startTime * scale);
                int  bwS  = Math.max((int)(c.bt * scale), 30);

                // Black border
                g2.setColor(BK);
                g2.fillRect(bxS-1, slotY-1, bwS+2, slotH+2);

                if (i < filledSlots) {
                    // Filled slot
                    g2.setColor(c.color);
                    g2.fillRect(bxS, slotY, bwS, slotH);
                    g2.setColor(new Color(0,0,0,20));
                    for (int px2=bxS; px2<bxS+bwS; px2+=P*2)
                        for (int py=slotY; py<slotY+slotH; py+=P*2)
                            g2.fillRect(px2, py, P, P);
                    // Sitting bunny
                    int bunW = 13*P, bunH = 18*P;
                    drawBunnySit(g2, bxS+bwS/2-bunW/2, slotY+slotH/2-bunH/2);
                    // Carrot ID
                    g2.setFont(new Font("Dialog", Font.PLAIN, 11));
                    g2.setColor(BW);
                    StringBuilder cs = new StringBuilder();
                    for (int k=0; k<c.id; k++) cs.append("🥕");
                    g2.drawString(cs.toString(), bxS+3, slotY+slotH-5);
                    // Time labels
                    g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g2.setColor(TXT);
                    g2.drawString(""+c.startTime, bxS, slotY+slotH+14);
                    if (i==result.size()-1)
                        g2.drawString(""+c.endTime, bxS+bwS-16, slotY+slotH+14);
                    g2.setColor(new Color(175,65,8));
                    g2.drawString("W:"+c.waitTime, bxS+3, slotY+slotH+26);

                } else if (i==filledSlots && hopAnim) {
                    // Slot being hopped into
                    g2.setColor(new Color(188,148,78,120));
                    g2.fillRect(bxS, slotY, bwS, slotH);
                    g2.setColor(new Color(135,98,48));
                    float[] dash = {4f};
                    g2.setStroke(new BasicStroke(2,BasicStroke.CAP_BUTT,
                                 BasicStroke.JOIN_MITER,1,dash,0));
                    g2.drawRect(bxS, slotY, bwS, slotH);
                    g2.setStroke(new BasicStroke(1));
                    drawBunnyRun(g2, (int)bx, (int)by, false);
                    g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g2.setColor(TXT);
                    g2.drawString(""+c.startTime, bxS, slotY+slotH+14);
                } else {
                    // Empty slot
                    g2.setColor(new Color(188,148,78,100));
                    g2.fillRect(bxS, slotY, bwS, slotH);
                    g2.setColor(new Color(135,98,48));
                    float[] dash = {4f};
                    g2.setStroke(new BasicStroke(2,BasicStroke.CAP_BUTT,
                                 BasicStroke.JOIN_MITER,1,dash,0));
                    g2.drawRect(bxS, slotY, bwS, slotH);
                    g2.setStroke(new BasicStroke(1));
                    g2.setFont(new Font("Monospaced", Font.BOLD, 10));
                    g2.setColor(new Color(135,98,48));
                    g2.drawString(""+c.startTime, bxS, slotY+slotH+14);
                }
            }

            double avg = result.stream().mapToInt(c->c.waitTime).average().orElse(0);
            g2.setColor(new Color(255,215,140));
            g2.fillRoundRect(10, H-28, 400, 22, 8, 8);
            g2.setColor(TXT);
            g2.setFont(new Font("Monospaced", Font.BOLD, 12));
            g2.drawString(String.format("🥕 Avg Wait: %.2f  |  Total Calls: %d",
                          avg, result.size()), 18, H-12);
            g2.dispose();
        }

        void startGanttAnim() {
            filledSlots = 0;
            if (!result.isEmpty()) SwingUtilities.invokeLater(this::hopNextBunny);
        }

        void hopNextBunny() {
            if (filledSlots >= result.size()) return;
            Call  c      = result.get(filledSlots);
            int   maxEnd = result.stream().mapToInt(x->x.endTime).max().orElse(1);
            float scale  = (float)(getWidth()-22) / maxEnd;
            int   slotX  = 10 + (int)(c.startTime * scale);
            int   slotW  = Math.max((int)(c.bt*scale), 30);

            bSrcX  = getWidth() + 30f;
            bSrcY  = 58 + 95/2 - 18*P/2f;
            bDestX = slotX + slotW/2 - 13*P/2f;
            bDestY = bSrcY;
            bx = bSrcX; by = bSrcY;
            bHopF = 0; bHopC = 0; hopAnim = true;

            Timer t = new Timer(true);
            t.scheduleAtFixedRate(new TimerTask() {
                @Override public void run() {
                    bHopF++;
                    int   totalF = BHC * BHF;
                    float prog   = Math.min((float)(bHopC*BHF + bHopF)/totalF, 1f);
                    float ease   = prog<0.5f ? 4*prog*prog*prog
                                 : 1-(float)Math.pow(-2*prog+2,3)/2;
                    bx = bSrcX + (bDestX-bSrcX)*ease;
                    by = bSrcY - (float)Math.sin((float)bHopF/BHF*Math.PI)*28f;
                    if (bHopF >= BHF) {
                        bHopF=0; bHopC++;
                        if (bHopC >= BHC) {
                            hopAnim=false; filledSlots++;
                            SwingUtilities.invokeLater(() -> { repaint(); field.refresh(); });
                            t.cancel();
                            new Timer(true).schedule(new TimerTask(){
                                public void run(){
                                    SwingUtilities.invokeLater(()->hopNextBunny());
                                }
                            }, 550);
                            return;
                        }
                    }
                    SwingUtilities.invokeLater(()->repaint());
                }
            }, 0, 16);
        }
    }

    // =========================================================================
    //  ACTION HANDLERS
    // =========================================================================
    void handleAdd() {
        if (sky.animating) return;
        String as = sky.atField.getText().trim(), bs = sky.btField.getText().trim();
        if (as.isEmpty()||bs.isEmpty()){msg("Enter both AT and BT! 🐰");return;}
        try {
            int at=Integer.parseInt(as), bt=Integer.parseInt(bs);
            if(at<0||bt<=0){msg("AT ≥ 0 and BT > 0 please! 🥕");return;}
            sky.atField.setText(""); sky.btField.setText("");
            gantt.hasResult=false; gantt.filledSlots=0; gantt.repaint();
            sky.startAddAnim(at,bt);
        } catch(NumberFormatException ex){msg("Numbers only! 🐰");}
    }
    void handleRandom() {
        if(sky.animating)return;
        Random rnd=new Random();
        int at=calls.isEmpty()?0:calls.get(calls.size()-1).at+rnd.nextInt(5);
        int bt=1+rnd.nextInt(8);
        gantt.hasResult=false; gantt.filledSlots=0; gantt.repaint();
        sky.startAddAnim(at,bt);
    }
    void handleRun() {
        if(calls.isEmpty()){msg("Add some calls first! 🐰");return;}
        List<Call> sorted=new ArrayList<>(calls);
        sorted.sort(Comparator.comparingInt(c->c.at));
        int cur=0;
        for(Call c:sorted){
            if(cur<c.at)cur=c.at;
            c.startTime=cur; c.endTime=cur+c.bt; c.waitTime=c.startTime-c.at; cur=c.endTime;
        }
        gantt.result=sorted; gantt.hasResult=true; gantt.filledSlots=0;
        field.refresh(); gantt.startGanttAnim();
    }
    void handleClear() {
        calls.clear(); nextId=1;
        gantt.hasResult=false; gantt.filledSlots=0; gantt.result.clear();
        field.refresh(); gantt.repaint();
    }

    // =========================================================================
    //  UI FACTORIES
    // =========================================================================
    JLabel mkLabel(String text) {
        JLabel l = new JLabel(text);
        l.setFont(new Font("Monospaced", Font.BOLD, 14));
        l.setForeground(TXT);
        return l;
    }
    JTextField mkField() {
        JTextField f = new JTextField() {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setColor(new Color(255,255,255,210));
                g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(new Color(155,198,228));
                g2.setStroke(new BasicStroke(2));
                g2.drawRoundRect(1,1,getWidth()-2,getHeight()-2,10,10);
                g2.dispose();
                super.paintComponent(g);
            }
        };
        f.setFont(new Font("Monospaced",Font.BOLD,16));
        f.setForeground(TXT);
        f.setOpaque(false);
        f.setBorder(BorderFactory.createEmptyBorder(4,10,4,10));
        f.setHorizontalAlignment(JTextField.CENTER);
        return f;
    }
    JButton mkBtn(String txt, Color bg) {
        JButton b = new JButton(txt) {
            boolean hov=false;
            { addMouseListener(new MouseAdapter(){
                public void mouseEntered(MouseEvent e){hov=true;repaint();}
                public void mouseExited(MouseEvent e){hov=false;repaint();}
            }); }
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_OFF);
                Color c=hov?bg.brighter():bg;
                g2.setColor(bg.darker().darker());
                g2.fillRect(3,3,getWidth(),getHeight());
                g2.setColor(c);
                g2.fillRect(0,0,getWidth()-3,getHeight()-3);
                g2.setColor(new Color(255,255,255,65));
                g2.fillRect(0,0,getWidth()-3,4);
                g2.setColor(BK);
                g2.setStroke(new BasicStroke(2));
                g2.drawRect(0,0,getWidth()-4,getHeight()-4);
                g2.setStroke(new BasicStroke(1));
                g2.setColor(Color.WHITE);
                g2.setFont(getFont());
                FontMetrics fm=g2.getFontMetrics();
                g2.drawString(getText(),
                    (getWidth()-3-fm.stringWidth(getText()))/2,
                    (getHeight()-3-fm.getHeight())/2+fm.getAscent());
                g2.dispose();
            }
        };
        b.setFont(new Font("Monospaced",Font.BOLD,13));
        b.setFocusPainted(false); b.setBorderPainted(false); b.setContentAreaFilled(false);
        b.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR));
        return b;
    }
    void msg(String s){
        JOptionPane.showMessageDialog(this,s,"🐰 Bunny Says",JOptionPane.INFORMATION_MESSAGE);
    }

    // =========================================================================
    //  MAIN
    // =========================================================================
    public static void main(String[] args) {
        try{UIManager.setLookAndFeel(UIManager.getSystemLookAndFeelClassName());}
        catch(Exception ignored){}
        SwingUtilities.invokeLater(FCFS_GUI_Adv::new);
    }
}