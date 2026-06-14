package timeseries;

import javax.swing.*;
import javax.swing.border.EmptyBorder;
import java.awt.*;
import java.awt.event.*;
import java.time.LocalDateTime;
import java.time.format.DateTimeFormatter;
import java.util.List;
import java.util.Map;

public class MainWindow extends JFrame {

    private static final Color PAGE_BG     = new Color(240, 242, 246);
    private static final Color CARD_BG     = Color.WHITE;
    private static final Color CARD_BORDER = new Color(220, 226, 234);
    private static final Color HDR_A       = new Color(10,  18,  38);
    private static final Color HDR_C       = new Color(25,  82, 190);
    private static final Color INK         = new Color(15,  23,  42);
    private static final Color INK_2       = new Color(51,  65,  85);
    private static final Color INK_3       = new Color(100, 116, 139);
    private static final Color INK_4       = new Color(148, 163, 184);
    private static final Color BLUE        = new Color(37,  99, 235);
    private static final Color BLUE_DARK   = new Color(29,  78, 216);
    private static final Color BLUE_LIGHT  = new Color(219, 234, 254);
    private static final Color GREEN       = new Color(5,  150, 105);
    private static final Color GREEN_BG    = new Color(209, 250, 229);
    private static final Color AMBER       = new Color(180,  83,   9);
    private static final Color AMBER_BG    = new Color(254, 243, 199);
    private static final Color RED         = new Color(185,  28,  28);
    private static final Color RED_BG      = new Color(254, 226, 226);
    private static final Color PURPLE      = new Color(109,  40, 217);
    private static final Color PURPLE_BG   = new Color(237, 233, 254);

    private static final Color[]  FEEL_FC   = {GREEN,    BLUE,       AMBER,   RED,    PURPLE};
    private static final Color[]  FEEL_BG   = {GREEN_BG, BLUE_LIGHT, AMBER_BG,RED_BG, PURPLE_BG};
    private static final String[] FEEL_NAME = {"Fresh",  "Clean",    "Hazy",  "Heavy","Thick"};
    private static final double[] FEEL_PM   = {20,       40,         65,      90,     130};
    private static final String[] FEEL_DESC = {
        "Clear sky, no smell",
        "Normal, slight haze",
        "Visible haze, mild odor",
        "Strong smell, eye irritation",
        "Hard to breathe"
    };
    private static final int[] FEEL_ICON = {0, 1, 2, 3, 4};

    private List<AirQualityRecord> records;
    private Map<WekaModel.ModelType, WekaModel> models;
    private int selectedFeel = 1;

    private JLabel clockLabel, dateLabel, statusLabel;
    private JLabel statAvg, statMax, statMin;
    private JPanel scaleGrid;
    private JLabel infoChip;
    private JButton predictBtn;
    private JPanel contentPane;
    private JPanel resultPanel;
    private JScrollPane scroll;

    public MainWindow() {
        setTitle("Air Quality Predictor — Algiers");
        setDefaultCloseOperation(JFrame.EXIT_ON_CLOSE);
        setSize(1100, 860);
        setMinimumSize(new Dimension(800, 600));
        setLocationRelativeTo(null);

        JPanel root = new JPanel(new BorderLayout());
        root.setBackground(PAGE_BG);

        contentPane = new JPanel();
        contentPane.setLayout(new BoxLayout(contentPane, BoxLayout.Y_AXIS));
        contentPane.setBackground(CARD_BG);
        contentPane.setBorder(BorderFactory.createLineBorder(CARD_BORDER, 1));

        contentPane.add(buildHeader());
        contentPane.add(buildStatStrip());
        contentPane.add(divider());
        contentPane.add(buildScaleSection());
        contentPane.add(buildPredictRow());

        resultPanel = new JPanel();
        resultPanel.setBackground(CARD_BG);
        contentPane.add(resultPanel);
        contentPane.add(buildFooter());

        scroll = new JScrollPane(contentPane);
        scroll.setBorder(null);
        scroll.getVerticalScrollBar().setUnitIncrement(16);
        scroll.setHorizontalScrollBarPolicy(JScrollPane.HORIZONTAL_SCROLLBAR_NEVER);
        scroll.getVerticalScrollBar().setUI(new javax.swing.plaf.basic.BasicScrollBarUI() {
            protected void configureScrollBarColors() { thumbColor = new Color(203,213,225); trackColor = CARD_BG; }
            protected JButton createDecreaseButton(int o) { JButton b=new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
            protected JButton createIncreaseButton(int o) { JButton b=new JButton(); b.setPreferredSize(new Dimension(0,0)); return b; }
        });

        JPanel centerWrap = new JPanel(new GridBagLayout());
        centerWrap.setBackground(PAGE_BG);
        GridBagConstraints gbc = new GridBagConstraints();
        gbc.fill = GridBagConstraints.BOTH; gbc.weighty = 1.0;

        JPanel lSp = new JPanel(); lSp.setBackground(PAGE_BG); gbc.weightx = 1.0; centerWrap.add(lSp, gbc);
        scroll.setPreferredSize(new Dimension(900, 800));
        scroll.setMinimumSize(new Dimension(600, 400));
        gbc.weightx = 0; centerWrap.add(scroll, gbc);
        JPanel rSp = new JPanel(); rSp.setBackground(PAGE_BG); gbc.weightx = 1.0; centerWrap.add(rSp, gbc);

        JPanel vertWrap = new JPanel(new BorderLayout());
        vertWrap.setBackground(PAGE_BG);
        vertWrap.setBorder(new EmptyBorder(24, 0, 24, 0));
        vertWrap.add(centerWrap, BorderLayout.CENTER);

        root.add(vertWrap, BorderLayout.CENTER);
        setContentPane(root);

        startClock();
        autoLoad();
    }

    private JPanel buildHeader() {
        JPanel header = new JPanel(null) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2 = (Graphics2D) g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setPaint(new GradientPaint(0,0,HDR_A,getWidth(),getHeight(),HDR_C));
                g2.fillRect(0, 0, getWidth(), getHeight());
                g2.setColor(new Color(255,255,255,5));
                g2.setStroke(new BasicStroke(0.5f));
                for (int x=0;x<getWidth();x+=44) g2.drawLine(x,0,x,getHeight());
                for (int y=0;y<getHeight();y+=44) g2.drawLine(0,y,getWidth(),y);
                g2.setColor(new Color(255,255,255,7)); g2.fillOval(getWidth()-240,-90,380,380);
                g2.setColor(new Color(255,255,255,4)); g2.fillOval(getWidth()-150,-40,220,220);
                g2.dispose();
            }
            @Override public Dimension getPreferredSize() { return new Dimension(super.getPreferredSize().width, 220); }
        };
        header.setOpaque(false);
        header.addComponentListener(new ComponentAdapter() {
            @Override public void componentResized(ComponentEvent e) { layoutHeader(header); }
        });

        JLabel eye = new JLabel("AIR QUALITY FORECAST");
        eye.setName("eye"); eye.setFont(new Font("Segoe UI",Font.BOLD,9)); eye.setForeground(new Color(147,197,253));
        header.add(eye);

        JLabel city = new JLabel("Algiers");
        city.setName("city"); city.setFont(new Font("Segoe UI",Font.BOLD,54)); city.setForeground(Color.WHITE);
        header.add(city);

        JLabel sub = new JLabel("Algeria  ·  Tomorrow's prediction");
        sub.setName("sub"); sub.setFont(new Font("Segoe UI",Font.PLAIN,12)); sub.setForeground(new Color(148,163,184));
        header.add(sub);

        clockLabel = new JLabel("--:--");
        clockLabel.setName("clock"); clockLabel.setFont(new Font("Segoe UI Light",Font.PLAIN,44));
        clockLabel.setForeground(Color.WHITE); clockLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(clockLabel);

        dateLabel = new JLabel("--");
        dateLabel.setName("date"); dateLabel.setFont(new Font("Segoe UI",Font.PLAIN,11));
        dateLabel.setForeground(new Color(148,163,184)); dateLabel.setHorizontalAlignment(SwingConstants.RIGHT);
        header.add(dateLabel);

        JPanel chip = new JPanel(new FlowLayout(FlowLayout.LEFT,7,0)) {
            @Override protected void paintComponent(Graphics g) {
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(new Color(255,255,255,14)); g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);
                g2.setColor(new Color(255,255,255,25)); g2.setStroke(new BasicStroke(0.75f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20); g2.dispose();
            }
        };
        chip.setName("chip"); chip.setOpaque(false);

        JLabel dot = new JLabel("●") {
            float alpha=1f; boolean dn=false;
            { new Timer(600,e->{ alpha=dn?Math.min(1f,alpha+.18f):Math.max(.15f,alpha-.18f); if(alpha<=.15f)dn=true; if(alpha>=1f)dn=false; repaint(); }).start(); }
            @Override protected void paintComponent(Graphics g){
                ((Graphics2D)g).setComposite(AlphaComposite.getInstance(AlphaComposite.SRC_OVER,alpha));
                super.paintComponent(g);
            }
        };
        dot.setFont(new Font("Segoe UI",Font.PLAIN,8)); dot.setForeground(new Color(74,222,128));
        statusLabel = new JLabel("Initializing...");
        statusLabel.setFont(new Font("Segoe UI",Font.PLAIN,11)); statusLabel.setForeground(new Color(186,230,253));
        chip.add(dot); chip.add(statusLabel);
        header.add(chip);

        header.addHierarchyListener(e -> {
            if ((e.getChangeFlags() & java.awt.event.HierarchyEvent.SHOWING_CHANGED) != 0 && header.isShowing())
                layoutHeader(header);
        });
        return header;
    }

    private void layoutHeader(JPanel h) {
        int W=h.getWidth(); if(W==0)W=900; int H=h.getHeight(); if(H==0)H=220; int L=36;
        for (Component c : h.getComponents()) {
            if (!(c instanceof JComponent)) continue;
            String n=((JComponent)c).getName(); if(n==null) continue;
            switch(n){
                case "eye":   c.setBounds(L,26,280,14); break;
                case "city":  c.setBounds(L-4,46,W/2,68); break;
                case "sub":   c.setBounds(L,120,400,18); break;
                case "clock": c.setBounds(W-230,28,210,56); break;
                case "date":  c.setBounds(W-230,88,210,16); break;
                case "chip":  c.setBounds(L,H-54,460,34); break;
            }
        }
    }

    private JPanel buildStatStrip() {
        JPanel s = new JPanel(new GridLayout(1,3,0,0));
        s.setBackground(CARD_BG); s.setMaximumSize(new Dimension(Integer.MAX_VALUE,96)); s.setPreferredSize(new Dimension(100,96));
        statAvg=mkNum(BLUE); statMax=mkNum(RED); statMin=mkNum(GREEN);
        s.add(statTile("Historical Average",statAvg,BLUE,false));
        s.add(statTile("Worst Recorded",statMax,RED,true));
        s.add(statTile("Best Recorded",statMin,GREEN,true));
        return s;
    }

    private JLabel mkNum(Color c){ JLabel l=new JLabel("—"); l.setFont(new Font("Segoe UI",Font.BOLD,32)); l.setForeground(c); return l; }

    private JPanel statTile(String lbl, JLabel val, Color accent, boolean leftBorder) {
        JPanel tile = new JPanel(){
            @Override protected void paintComponent(Graphics g){
                g.setColor(CARD_BG); g.fillRect(0,0,getWidth(),getHeight());
                if(leftBorder){g.setColor(CARD_BORDER);g.fillRect(0,10,1,getHeight()-20);}
                g.setColor(accent); g.fillRect(0,0,getWidth(),3);
            }
        };
        tile.setLayout(new BoxLayout(tile,BoxLayout.Y_AXIS)); tile.setOpaque(false); tile.setBorder(new EmptyBorder(14,26,12,16));
        JLabel cap=ink(lbl,11,INK_3); cap.setAlignmentX(LEFT_ALIGNMENT); val.setAlignmentX(LEFT_ALIGNMENT);
        JLabel unit=ink("µg/m³  PM2.5",10,INK_4); unit.setAlignmentX(LEFT_ALIGNMENT);
        tile.add(cap); tile.add(Box.createVerticalStrut(3)); tile.add(val); tile.add(unit);
        return tile;
    }

    private JPanel buildScaleSection() {
        JPanel section = new JPanel(); section.setLayout(new BoxLayout(section,BoxLayout.Y_AXIS));
        section.setBackground(CARD_BG); section.setBorder(new EmptyBorder(24,28,20,28));
        section.setMaximumSize(new Dimension(Integer.MAX_VALUE,400));

        JPanel sh = new JPanel(new BorderLayout()); sh.setOpaque(false); sh.setMaximumSize(new Dimension(Integer.MAX_VALUE,28));
        JLabel title=ink("How does the air feel right now?",15,INK); title.setFont(new Font("Segoe UI",Font.BOLD,15));
        sh.add(title,BorderLayout.WEST); sh.add(ink("Select the closest description",11,INK_4),BorderLayout.EAST);
        section.add(sh); section.add(Box.createVerticalStrut(18));

        scaleGrid = new JPanel(new GridLayout(1,5,10,0)); scaleGrid.setOpaque(false);
        scaleGrid.setMaximumSize(new Dimension(Integer.MAX_VALUE,162)); scaleGrid.setPreferredSize(new Dimension(100,162));
        rebuildScaleCards(); section.add(scaleGrid); section.add(Box.createVerticalStrut(14));

        infoChip = new JLabel(){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create();
                g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                Color fc=FEEL_FC[selectedFeel],bg=FEEL_BG[selectedFeel];
                g2.setColor(bg); g2.fillRoundRect(0,0,getWidth(),getHeight(),10,10);
                g2.setColor(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),60));
                g2.setStroke(new BasicStroke(1f)); g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,10,10);
                g2.setColor(fc); g2.fillRect(0,0,4,getHeight()); g2.dispose();
                super.paintComponent(g);
            }
        };
        updateChip(); infoChip.setFont(new Font("Segoe UI",Font.PLAIN,12)); infoChip.setForeground(INK_2);
        infoChip.setOpaque(false); infoChip.setBorder(new EmptyBorder(11,18,11,18));
        infoChip.setMaximumSize(new Dimension(Integer.MAX_VALUE,46));
        section.add(infoChip);
        return section;
    }

    private void rebuildScaleCards() {
        scaleGrid.removeAll();
        for (int i=0;i<5;i++){
            final int idx=i; boolean sel=(i==selectedFeel);
            Color fc=FEEL_FC[i],bg=FEEL_BG[i]; int iconType=FEEL_ICON[i];
            JPanel card = new JPanel(){
                boolean hover=false;
                { addMouseListener(new MouseAdapter(){
                    public void mouseEntered(MouseEvent e){hover=true;repaint();}
                    public void mouseExited(MouseEvent e){hover=false;repaint();}
                    public void mouseClicked(MouseEvent e){
                        selectedFeel=idx; rebuildScaleCards(); scaleGrid.revalidate(); scaleGrid.repaint();
                        updateChip(); infoChip.repaint();
                    }
                }); setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); }
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    if(sel){g2.setColor(bg);g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);g2.setColor(fc);g2.setStroke(new BasicStroke(2f));g2.drawRoundRect(1,1,getWidth()-2,getHeight()-2,14,14);g2.fillRect(0,0,getWidth(),4);}
                    else if(hover){g2.setColor(new Color(248,250,252));g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);g2.setColor(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),100));g2.setStroke(new BasicStroke(1.5f));g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);}
                    else{g2.setColor(CARD_BG);g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);g2.setColor(CARD_BORDER);g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);}
                    g2.dispose();
                }
            };
            card.setLayout(new BoxLayout(card,BoxLayout.Y_AXIS)); card.setOpaque(false); card.setBorder(new EmptyBorder(16,8,14,8));

            JPanel icon = new JPanel(){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create();
                    g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(sel?fc:INK_3); g2.setStroke(new BasicStroke(1.8f,BasicStroke.CAP_ROUND,BasicStroke.JOIN_ROUND));
                    int cx=getWidth()/2,cy=getHeight()/2,s=10;
                    switch(iconType){
                        case 0:g2.drawOval(cx-s,cy-s,s*2,s*2);g2.drawLine(cx,cy+s,cx,cy-s);g2.drawLine(cx-s,cy,cx+s,cy);break;
                        case 1:g2.drawPolyline(new int[]{cx-s,cx-3,cx+s},new int[]{cy,cy+7,cy-7},3);break;
                        case 2:for(int r=0;r<3;r++){int y0=cy-8+r*8;g2.drawArc(cx-s,y0-4,12,8,0,180);g2.drawArc(cx-2,y0-4,12,8,180,180);}break;
                        case 3:g2.drawPolygon(new int[]{cx-s,cx,cx+s,cx+s,cx,cx-s},new int[]{cy-s,cy-s-4,cy-s,cy+s,cy+s+3,cy+s},6);g2.drawLine(cx-s,cy,cx+s,cy);break;
                        case 4:g2.drawPolygon(new int[]{cx,cx-s,cx+s},new int[]{cy-s,cy+s,cy+s},3);g2.fillRect(cx-1,cy-3,2,6);g2.fillRect(cx-1,cy+5,2,2);break;
                    }
                    g2.dispose();
                }
                @Override public Dimension getPreferredSize(){return new Dimension(28,28);}
                @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,28);}
            };
            icon.setOpaque(false); icon.setAlignmentX(CENTER_ALIGNMENT);

            JLabel name=ink(FEEL_NAME[i],12,sel?fc:INK_2); name.setFont(new Font("Segoe UI",Font.BOLD,12)); name.setAlignmentX(CENTER_ALIGNMENT);

            JLabel pm=new JLabel("~"+(int)FEEL_PM[i]+" µg/m³"){
                @Override protected void paintComponent(Graphics g){
                    Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                    g2.setColor(sel?new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),28):new Color(241,245,249));
                    g2.fillRoundRect(0,0,getWidth(),getHeight(),6,6); super.paintComponent(g); g2.dispose();
                }
            };
            pm.setFont(new Font("Consolas",Font.PLAIN,10)); pm.setForeground(sel?fc:INK_3);
            pm.setOpaque(false); pm.setBorder(new EmptyBorder(3,7,3,7)); pm.setAlignmentX(CENTER_ALIGNMENT);

            JLabel desc=new JLabel("<html><center>"+FEEL_DESC[i]+"</center></html>");
            desc.setFont(new Font("Segoe UI",Font.PLAIN,10)); desc.setForeground(INK_3); desc.setAlignmentX(CENTER_ALIGNMENT);

            card.add(icon); card.add(Box.createVerticalStrut(7)); card.add(name);
            card.add(Box.createVerticalStrut(5)); card.add(pm); card.add(Box.createVerticalStrut(7)); card.add(desc);
            scaleGrid.add(card);
        }
    }

    private void updateChip(){
        infoChip.setText("  Today's air is approximately "+(int)FEEL_PM[selectedFeel]
                +" µg/m³  ·  "+FEEL_NAME[selectedFeel]+" — "+FEEL_DESC[selectedFeel]);
    }

    private JPanel buildPredictRow(){
        JPanel wrap=new JPanel(new BorderLayout()); wrap.setBackground(CARD_BG);
        wrap.setBorder(new EmptyBorder(8,28,26,28)); wrap.setMaximumSize(new Dimension(Integer.MAX_VALUE,74));
        predictBtn=new JButton("Predict Tomorrow's Air Quality  →"){
            boolean hover=false;
            {addMouseListener(new MouseAdapter(){public void mouseEntered(MouseEvent e){hover=true;repaint();}public void mouseExited(MouseEvent e){hover=false;repaint();}});}
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                if(!isEnabled()){g2.setColor(new Color(241,245,249));g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);g2.setColor(CARD_BORDER);g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,12,12);g2.setColor(INK_4);g2.setFont(getFont());FontMetrics fm=g2.getFontMetrics();g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);}
                else{g2.setColor(hover?BLUE_DARK:BLUE);g2.fillRoundRect(0,0,getWidth(),getHeight(),12,12);g2.setColor(new Color(255,255,255,20));g2.fillRoundRect(1,1,getWidth()-2,(getHeight()-2)/2,10,10);g2.setColor(Color.WHITE);g2.setFont(getFont());FontMetrics fm=g2.getFontMetrics();g2.drawString(getText(),(getWidth()-fm.stringWidth(getText()))/2,(getHeight()+fm.getAscent()-fm.getDescent())/2);}
                g2.dispose();
            }
        };
        predictBtn.setFont(new Font("Segoe UI",Font.BOLD,14)); predictBtn.setEnabled(false);
        predictBtn.setContentAreaFilled(false); predictBtn.setBorderPainted(false); predictBtn.setFocusPainted(false);
        predictBtn.setCursor(Cursor.getPredefinedCursor(Cursor.HAND_CURSOR)); predictBtn.setPreferredSize(new Dimension(100,48));
        predictBtn.addActionListener(e->runPredict());
        wrap.add(predictBtn,BorderLayout.CENTER);
        return wrap;
    }

    private JPanel buildResultCard(double pm25){
        String[] info=aqiInfo(pm25); Color fc=Color.decode(info[0]),bgc=Color.decode(info[1]);
        JPanel outer=new JPanel(); outer.setLayout(new BoxLayout(outer,BoxLayout.Y_AXIS));
        outer.setBackground(CARD_BG); outer.setBorder(new EmptyBorder(0,28,28,28));
        outer.setMaximumSize(new Dimension(Integer.MAX_VALUE,800));

        JPanel lRow=new JPanel(new BorderLayout()); lRow.setOpaque(false);
        lRow.setMaximumSize(new Dimension(Integer.MAX_VALUE,28)); lRow.setBorder(new EmptyBorder(0,0,12,0));
        JLabel sl=ink("Prediction Result",13,INK_2); sl.setFont(new Font("Segoe UI",Font.BOLD,13));
        lRow.add(sl,BorderLayout.WEST); outer.add(lRow);

        JPanel banner=new JPanel(null){
            @Override protected void paintComponent(Graphics g){
                Graphics2D g2=(Graphics2D)g.create(); g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
                g2.setColor(bgc); g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);
                g2.setColor(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),15)); g2.fillOval(getWidth()-160,-60,280,280);
                g2.setColor(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),50)); g2.setStroke(new BasicStroke(1.25f));
                g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14); g2.dispose();
            }
            @Override public Dimension getPreferredSize(){return new Dimension(100,138);}
            @Override public Dimension getMaximumSize(){return new Dimension(Integer.MAX_VALUE,138);}
        };
        banner.setOpaque(false);

        JLabel eyebrow=new JLabel("TOMORROW'S FORECAST");
        eyebrow.setFont(new Font("Segoe UI",Font.BOLD,9)); eyebrow.setForeground(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),180));
        banner.add(eyebrow);
        JLabel numVal=new JLabel(String.format("%.1f",pm25));
        numVal.setFont(new Font("Segoe UI",Font.BOLD,60)); numVal.setForeground(fc); banner.add(numVal);
        JLabel unitLbl=new JLabel("µg/m³  PM2.5");
        unitLbl.setFont(new Font("Segoe UI",Font.PLAIN,12)); unitLbl.setForeground(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),155)); banner.add(unitLbl);
        JLabel badge=new JLabel(info[2]){
            @Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(fc);g2.fillRoundRect(0,0,getWidth(),getHeight(),24,24);super.paintComponent(g);g2.dispose();}
        };
        badge.setFont(new Font("Segoe UI",Font.BOLD,12)); badge.setForeground(Color.WHITE);
        badge.setOpaque(false); badge.setHorizontalAlignment(SwingConstants.CENTER); badge.setBorder(new EmptyBorder(0,18,0,18));
        banner.add(badge);

        banner.addComponentListener(new ComponentAdapter(){
            @Override public void componentResized(ComponentEvent e){
                int W=banner.getWidth(); if(W<1)W=800;
                eyebrow.setBounds(20,18,300,14); numVal.setBounds(12,26,320,74);
                unitLbl.setBounds(18,106,200,18); badge.setBounds(W-168,50,158,36);
            }
        });
        outer.add(banner); outer.add(Box.createVerticalStrut(6));

        JPanel infoCard=new JPanel(){
            @Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(CARD_BG);g2.fillRoundRect(0,0,getWidth(),getHeight(),14,14);g2.setColor(CARD_BORDER);g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,14,14);g2.dispose();}
        };
        infoCard.setLayout(new BoxLayout(infoCard,BoxLayout.Y_AXIS)); infoCard.setOpaque(false);
        infoCard.setMaximumSize(new Dimension(Integer.MAX_VALUE,500));
        infoCard.add(infoRow("What this means",info[3]));
        infoCard.add(hline()); infoCard.add(infoRow("What you should do",info[4]));
        infoCard.add(hline()); infoCard.add(tagsRow("Who should be careful",info[5],fc,bgc));
        outer.add(infoCard);
        return outer;
    }

    private JPanel infoRow(String label,String text){
        JPanel p=new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(CARD_BG); p.setBorder(new EmptyBorder(16,20,16,20)); p.setMaximumSize(new Dimension(Integer.MAX_VALUE,200));
        JLabel l=ink(label,12,INK_2); l.setFont(new Font("Segoe UI",Font.BOLD,12)); l.setAlignmentX(LEFT_ALIGNMENT);
        JLabel t=new JLabel("<html><p style='line-height:175%;color:#"+hexOf(INK_3)+"'>"+text+"</p></html>");
        t.setFont(new Font("Segoe UI",Font.PLAIN,13)); t.setAlignmentX(LEFT_ALIGNMENT);
        p.add(l); p.add(Box.createVerticalStrut(5)); p.add(t); return p;
    }

    private JPanel tagsRow(String heading,String csv,Color fc,Color bgc){
        JPanel p=new JPanel(); p.setLayout(new BoxLayout(p,BoxLayout.Y_AXIS));
        p.setBackground(CARD_BG); p.setBorder(new EmptyBorder(14,20,16,20)); p.setMaximumSize(new Dimension(Integer.MAX_VALUE,120));
        JLabel h=ink(heading,12,INK_2); h.setFont(new Font("Segoe UI",Font.BOLD,12)); h.setAlignmentX(LEFT_ALIGNMENT);
        p.add(h); p.add(Box.createVerticalStrut(8));
        JPanel tags=new JPanel(new FlowLayout(FlowLayout.LEFT,6,0)); tags.setBackground(CARD_BG);
        for(String tag:csv.split(",")){
            JLabel tl=new JLabel(tag.trim()){
                @Override protected void paintComponent(Graphics g){Graphics2D g2=(Graphics2D)g.create();g2.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g2.setColor(bgc);g2.fillRoundRect(0,0,getWidth(),getHeight(),20,20);g2.setColor(new Color(fc.getRed(),fc.getGreen(),fc.getBlue(),80));g2.setStroke(new BasicStroke(1f));g2.drawRoundRect(0,0,getWidth()-1,getHeight()-1,20,20);super.paintComponent(g);g2.dispose();}
            };
            tl.setFont(new Font("Segoe UI",Font.PLAIN,11)); tl.setForeground(fc);
            tl.setOpaque(false); tl.setBorder(new EmptyBorder(5,14,5,14)); tags.add(tl);
        }
        p.add(tags); return p;
    }

    private Component hline(){
        JPanel h=new JPanel(); h.setBackground(CARD_BORDER);
        h.setMaximumSize(new Dimension(Integer.MAX_VALUE,1)); h.setPreferredSize(new Dimension(100,1)); return h;
    }

    private JPanel buildFooter(){
        JPanel f=new JPanel(new FlowLayout(FlowLayout.CENTER)); f.setBackground(CARD_BG);
        f.setBorder(new EmptyBorder(0,0,20,0)); f.setMaximumSize(new Dimension(Integer.MAX_VALUE,40));
        f.add(ink("Know your exact reading? Check iqair.com for Algiers live data.",10,INK_4));
        return f;
    }

    private JPanel divider(){
        JPanel d=new JPanel(){@Override protected void paintComponent(Graphics g){g.setColor(CARD_BORDER);g.fillRect(0,0,getWidth(),1);}};
        d.setBackground(CARD_BG); d.setMaximumSize(new Dimension(Integer.MAX_VALUE,1)); d.setPreferredSize(new Dimension(100,1)); return d;
    }

    private void startClock(){
        new Timer(1000,e->{LocalDateTime n=LocalDateTime.now();clockLabel.setText(n.format(DateTimeFormatter.ofPattern("HH:mm")));dateLabel.setText(n.format(DateTimeFormatter.ofPattern("EEE, dd MMM yyyy")));}).start();
    }

    private void autoLoad(){
        String defaultPath="algiers.csv";
        java.io.File f=new java.io.File(defaultPath);
        if(!f.exists()){
            JFileChooser chooser=new JFileChooser(); chooser.setDialogTitle("Select Algiers air quality CSV");
            int res=chooser.showOpenDialog(this);
            if(res==JFileChooser.APPROVE_OPTION) defaultPath=chooser.getSelectedFile().getAbsolutePath();
            else{statusLabel.setText("No file selected");return;}
        }
        final String path=defaultPath; statusLabel.setText("Loading data...");
        new Thread(()->{
            try{
                records=new AirQualityDataLoader(path).load();
                double avg=records.stream().mapToDouble(AirQualityRecord::getPm25).average().orElse(0);
                double max=records.stream().mapToDouble(AirQualityRecord::getPm25).max().orElse(0);
                double min=records.stream().mapToDouble(AirQualityRecord::getPm25).min().orElse(0);
                SwingUtilities.invokeLater(()->{statAvg.setText(String.format("%.1f",avg));statMax.setText(String.format("%.1f",max));statMin.setText(String.format("%.1f",min));statusLabel.setText("Training model...");});
                FeatureEngineer eng=new FeatureEngineer(records);
                weka.core.Instances dataset=eng.buildFeatures();
                WekaModel best=new WekaModel(WekaModel.ModelType.M5P); best.train(dataset);
                models=new java.util.HashMap<>(); models.put(WekaModel.ModelType.M5P,best);
                SwingUtilities.invokeLater(()->{statusLabel.setText("Model ready  ·  "+records.size()+" days  ·  M5P");predictBtn.setEnabled(true);});
            }catch(Exception e){SwingUtilities.invokeLater(()->statusLabel.setText("Error: "+e.getMessage()));}
        }).start();
    }

    private void runPredict(){
        if(models==null||records==null)return;
        try{
            double todayPm25=FEEL_PM[selectedFeel]; WekaModel model=models.get(WekaModel.ModelType.M5P);
            int last=records.size()-1; double[] ft=new double[10];
            ft[0]=todayPm25; ft[1]=records.get(last).getPm25(); ft[2]=records.get(last-1).getPm25(); ft[3]=records.get(last-5).getPm25();
            double s7=todayPm25; for(int j=last-5;j<=last;j++) s7+=records.get(j).getPm25(); ft[4]=s7/7.0;
            double s30=0; for(int j=last-28;j<=last;j++) s30+=records.get(j).getPm25(); ft[5]=(s30+todayPm25)/30.0;
            double m7=ft[4],vr=Math.pow(todayPm25-m7,2); for(int j=last-5;j<=last;j++) vr+=Math.pow(records.get(j).getPm25()-m7,2); ft[6]=Math.sqrt(vr/7.0);
            int hd=todayPm25>75?1:0; for(int j=last-5;j<=last;j++) if(records.get(j).getPm25()>75) hd++; ft[7]=hd;
            int mo=records.get(last).getDate().getMonthValue(); ft[8]=mo; ft[9]=getSeason(mo);
            double pred=model.predict(ft);
            contentPane.remove(resultPanel); resultPanel=buildResultCard(pred);
            contentPane.add(resultPanel,contentPane.getComponentCount()-1);
            contentPane.revalidate(); contentPane.repaint();
            SwingUtilities.invokeLater(()->scroll.getVerticalScrollBar().setValue(scroll.getVerticalScrollBar().getMaximum()));
        }catch(Exception ex){JOptionPane.showMessageDialog(this,"Prediction error: "+ex.getMessage());}
    }

    private String[] aqiInfo(double pm25){
        if(pm25<=35)  return new String[]{"#059669","#D1FAE5","Good","Air quality is satisfactory with little or no health risk.","Safe to go outside freely. Enjoy all outdoor activities with no restrictions.","Everyone"};
        if(pm25<=75)  return new String[]{"#B45309","#FEF3C7","Moderate","Air quality is acceptable. Sensitive individuals may experience mild effects.","Most people can carry on normally. Sensitive groups should reduce prolonged outdoor exertion.","Elderly,Young children,Asthma patients,Heart conditions"};
        if(pm25<=115) return new String[]{"#B91C1C","#FEE2E2","Unhealthy","Everyone may begin to experience health effects from air pollution.","Wear a mask outdoors. Keep windows closed. Avoid outdoor exercise.","Elderly,Children,Asthma,Heart patients,Athletes"};
        return         new String[]{"#6D28D9","#EDE9FE","Hazardous","Health alert — the entire population faces serious risk.","Stay indoors. Keep all windows shut. Use air purifier if available.","Everyone,Elderly,Children,Respiratory patients"};
    }

    private JLabel ink(String t,int s,Color c){JLabel l=new JLabel(t);l.setFont(new Font("Segoe UI",Font.PLAIN,s));l.setForeground(c);return l;}
    private String hexOf(Color c){return String.format("%02x%02x%02x",c.getRed(),c.getGreen(),c.getBlue());}
    private int getSeason(int m){if(m>=3&&m<=5)return 0;if(m>=6&&m<=8)return 1;if(m>=9&&m<=11)return 2;return 3;}
}
