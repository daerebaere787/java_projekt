import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;
/** Scalable vector scenery, with distinct venue palettes and animated lighting. */
public final class StageArt extends JComponent {
    private final int venue; private boolean animated=true; private int tick; private volatile int hype; private final Timer timer=new Timer(90,e->{tick++;repaint();});
    private static final int[] COLORS={0xd18b42,0x32b5ce,0xa365ca,0xc64277,0x4478e5,0xffa94f,0x58bba4,0x7868ff,0xe34e77,0xe7bd59};
    StageArt(int venue){this.venue=Math.max(0,Math.min(9,venue));setPreferredSize(new Dimension(850,170));setMaximumSize(new Dimension(Integer.MAX_VALUE,190));setMinimumSize(new Dimension(200,100));}
    /** Publikumsstimmung 0..100: stärkere Scheinwerfer, Arme in der Luft, Funken. */
    void setHype(int value){hype=Math.max(0,Math.min(100,value));}
    void staticPreview(){animated=false;timer.stop();}
    public void addNotify(){super.addNotify();if(animated)timer.start();}public void removeNotify(){timer.stop();super.removeNotify();}
    protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.scale(getWidth()/900.0,getHeight()/200.0);Color c=new Color(COLORS[venue]);g.setPaint(new GradientPaint(0,0,new Color(13,18,33),0,200,c.darker().darker()));g.fillRect(0,0,900,200);Random r=new Random(17+venue);
        if(venue==0){g.setColor(new Color(65,49,47));for(int y=10;y<140;y+=17)for(int x=-30;x<900;x+=85)g.drawRect(x+(y%2)*30,y,83,15);g.setColor(new Color(32,33,40));g.fillRect(340,22,220,115);for(int y=26;y<135;y+=14)g.drawLine(340,y,560,y);}
        else if(venue==1||venue==5||venue==6||venue==8){for(int x=0;x<900;x+=55){int h=30+r.nextInt(75);g.setColor(new Color(20,25,40));g.fillRect(x,130-h,52,h);g.setColor(c.darker());for(int y=140-h;y<125;y+=12)for(int j=x+8;j<x+45;j+=13)if(r.nextBoolean())g.fillRect(j,y,5,6);}}
        else{g.setColor(new Color(35,40,56));for(int x=0;x<900;x+=150){g.fillRect(x,0,9,145);g.drawLine(x,0,x+150,35);g.drawLine(x,35,x+150,0);}g.fillRect(0,0,900,10);}
        // Depth, stage architecture and individual venue set dressing.
        g.setColor(new Color(9,13,23,160));g.fillRect(0,128,900,22);
        if(venue>=7){for(int tier=0;tier<3;tier++){g.setColor(new Color(35+tier*4,42+tier*4,60+tier*5));g.fillRect(0,20+tier*26,900,18);for(int x=9;x<900;x+=14){g.setColor(r.nextBoolean()?new Color(255,220,145,140):new Color(94,145,223,120));g.fillOval(x,25+tier*26,3,3);}}}
        if(venue==5||venue==9){g.setColor(new Color(12,16,26));g.fillRect(180,14,540,116);g.setColor(c.darker());g.setStroke(new BasicStroke(3));g.drawRect(180,14,540,116);for(int y=22;y<128;y+=7)for(int x=190;x<718;x+=9){double wave=Math.sin(x*.016+y*.025+tick*.04);g.setColor(new Color(c.getRed(),c.getGreen(),c.getBlue(),(int)(35+55*(1+wave))));g.fillRect(x,y,5,3);}}
        if(venue==0){g.setColor(new Color(190,135,71));g.setFont(new Font("Monospaced",Font.BOLD,11));g.drawString("REHEARSAL ROOM",42,35);g.drawString("NOISE AFTER 22:00",42,49);g.setColor(new Color(81,66,50));g.fillRect(65,62,58,73);for(int y=70;y<132;y+=12){g.setColor(new Color(125,100,69));g.drawLine(69,y,119,y);}}
        if(venue==1||venue==2){g.setColor(new Color(255,204,130));for(int x=20;x<900;x+=55){int y=25+(int)(13*Math.sin(x*.009));g.fillOval(x,y,5,5);g.setColor(new Color(180,145,90));g.drawLine(x,y,x+55,25+(int)(13*Math.sin((x+55)*.009)));g.setColor(new Color(255,204,130));}}
        // Rigging and drum kit silhouettes behind the foreground crowd.
        g.setColor(new Color(92,102,118));g.setStroke(new BasicStroke(2));for(int x=0;x<900;x+=32){g.drawLine(x,4,x+32,15);g.drawLine(x,15,x+32,4);}g.drawLine(0,3,900,3);g.drawLine(0,16,900,16);
        for(int x:new int[]{235,650}){g.setColor(new Color(23,27,36));g.fillRoundRect(x,101,42,43,5,5);g.setColor(new Color(80,88,101));g.drawRoundRect(x+4,105,34,35,3,3);for(int y=109;y<139;y+=4)g.drawLine(x+7,y,x+34,y);}
        g.setColor(new Color(20,23,32));g.fillOval(420,108,63,42);g.setColor(c.darker());g.setStroke(new BasicStroke(3));g.drawOval(420,108,63,42);g.setColor(new Color(120,124,132));for(int x:new int[]{405,496}){g.drawLine(x,93,x,144);g.fillOval(x-20,91,40,5);}g.setColor(new Color(35,39,49));g.fillOval(425,97,23,18);g.fillOval(454,97,23,18);
        for(int i=0;i<5;i++){int x=90+i*180;double angle=Math.sin(tick*.045+i)*100;g.setPaint(new GradientPaint(x,10,new Color(c.getRed(),c.getGreen(),c.getBlue(),Math.min(235,130+hype)),x,155,new Color(c.getRed(),c.getGreen(),c.getBlue(),0)));Path2D beam=new Path2D.Double();beam.moveTo(x,9);beam.lineTo(x+angle-120,160);beam.lineTo(x+angle+120,160);beam.closePath();g.fill(beam);g.setColor(c.brighter());g.fillOval(x-9,4,18,12);}
        g.setPaint(new GradientPaint(0,143,new Color(30,34,45),0,200,new Color(8,10,18)));g.fillRect(0,143,900,57);g.setColor(new Color(93,101,121,90));for(int x=-300;x<1200;x+=95)g.drawLine(450,143,x,200);for(int x:new int[]{35,790}){g.setColor(new Color(33,38,47));g.fillRoundRect(x,74,74,77,7,7);g.setColor(Color.BLACK);g.fillOval(x+12,80,48,48);g.setColor(c.darker());g.drawOval(x+15,83,42,42);}
        g.setColor(new Color(13,15,23));int count=12+venue*7;for(int i=0;i<count;i++){int x=r.nextInt(900),y=161+r.nextInt(36)+(int)(Math.sin(tick*.1+i)*3);g.fillOval(x,y-14,12,12);g.fillRoundRect(x-4,y-1,20,40,10,10);if(i%4==0||(hype>=50&&i%2==0)||hype>=85){g.setStroke(new BasicStroke(5));g.drawLine(x,y+4,x-9,y-17);}}
        if(hype>=60){for(int i=0;i<hype/3;i++){double a=(tick*.07+i*1.7);int x=(int)((i*97+tick*(3+i%4))%900),y=(int)(150-((tick*4+i*31)%140));g.setColor(new Color(255,(int)(190+60*Math.sin(a)),90,170));g.fillOval(x,y,4,4);}}
        g.setColor(new Color(10,13,22,185));g.fillRoundRect(235,30,430,58,16,16);g.setFont(new Font("SansSerif",Font.BOLD,27));g.setColor(Color.WHITE);String name=Venue.ALL[venue].name().toUpperCase();g.drawString(name,450-g.getFontMetrics().stringWidth(name)/2,57);g.setFont(new Font("SansSerif",Font.PLAIN,11));g.setColor(c.brighter());String sub="GUITAR EMPIRE  /  LIVE SESSION";g.drawString(sub,450-g.getFontMetrics().stringWidth(sub)/2,75);g.dispose();}
}
