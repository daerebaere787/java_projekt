import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;
/** Detailed original illustrations inspired by classic electric guitar silhouettes. */
public class GuitarArt extends JComponent {
    private final Gear gear;
    GuitarArt(Gear gear){this.gear=gear;setPreferredSize(new Dimension(300,185));setMinimumSize(new Dimension(150,100));}
    static Path2D body(int shape){Path2D p=new Path2D.Double();p.moveTo(135,65);
        switch(shape){
            case 2 -> {p.lineTo(16,6);p.lineTo(55,78);p.lineTo(14,148);p.lineTo(135,96);}
            case 8 -> {p.lineTo(30,5);p.lineTo(48,62);p.lineTo(8,95);p.lineTo(70,150);p.lineTo(100,100);p.lineTo(135,96);}
            case 3 -> {p.curveTo(146,20,100,25,91,43);p.curveTo(55,6,13,32,12,76);p.curveTo(5,128,62,152,100,124);p.curveTo(120,108,148,118,135,96);}
            case 7 -> {p.curveTo(155,22,110,20,96,42);p.curveTo(65,4,9,19,8,77);p.curveTo(6,135,61,153,100,120);p.curveTo(150,140,155,110,135,96);}
            case 1 -> {p.curveTo(137,37,110,28,90,45);p.curveTo(54,13,13,30,13,76);p.curveTo(10,127,65,146,102,120);p.curveTo(144,132,150,103,135,96);}
            case 4,5 -> {p.lineTo(139,20);p.curveTo(114,35,112,53,90,46);p.curveTo(48,15,12,32,12,78);p.curveTo(10,124,56,141,90,115);p.curveTo(112,103,120,125,140,133);p.lineTo(135,96);}
            case 9 -> {p.curveTo(155,8,112,12,93,42);p.curveTo(49,21,4,51,12,95);p.curveTo(22,147,85,149,106,117);p.curveTo(151,136,152,105,135,96);}
            default -> {p.curveTo(155,15,124,15,105,47);p.curveTo(83,68,76,30,49,30);p.curveTo(7,30,4,89,25,113);p.curveTo(50,148,96,130,107,111);p.curveTo(125,97,140,129,145,116);p.lineTo(135,96);}
        }p.closePath();return p;}
    @Override protected void paintComponent(Graphics graphics){Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);double scale=Math.min(getWidth()/360.,getHeight()/200.);g.translate((getWidth()-360*scale)/2,(getHeight()-200*scale)/2);g.scale(scale,scale);g.setPaint(new RadialGradientPaint(180,95,200,new float[]{0,1},new Color[]{new Color(65,76,95),new Color(13,17,25)}));g.fillRoundRect(0,0,360,200,18,18);g.translate(12,20);g.rotate(-.12,170,80);
        int shape=gear.shape();Color c=new Color(gear.color());Path2D p=body(shape);g.translate(3,5);g.setColor(new Color(0,0,0,130));g.fill(p);g.translate(-3,-5);g.setPaint(new RadialGradientPaint(75,73,100,new float[]{0,.64f,1},new Color[]{c.brighter(),c,c.darker().darker()}));g.fill(p);g.setColor(shape==3||shape==7?new Color(230,206,153):c.darker());g.setStroke(new BasicStroke(2.5f));g.draw(p);
        Shape old=g.getClip();g.clip(p);g.setStroke(new BasicStroke(.65f));for(int i=0;i<45;i++){g.setColor(new Color(255,220,170,12));g.draw(new QuadCurve2D.Double(i*4-20,0,i*4+18,80,i*4-12,150));}g.setPaint(new GradientPaint(0,20,new Color(255,255,255,65),0,65,new Color(255,255,255,0)));g.fillRect(0,10,150,70);g.setClip(old);
        boolean single=shape==0||shape==1||shape==9;boolean gold=shape==7||gear.name().contains("Gold")||gear.name().contains("Black");Color metal=gold?new Color(222,180,86):new Color(204,211,218);if(single){g.setColor(new Color(236,227,202));g.fill(new RoundRectangle2D.Double(57,48,78,65,25,25));}else if(shape==7){g.setColor(new Color(35,22,19));g.setFont(new Font("Serif",Font.ITALIC,28));g.drawString("ƒ",54,48);g.drawString("ƒ",54,128);}
        g.setPaint(new GradientPaint(115,60,new Color(209,166,102),280,100,new Color(123,75,39)));g.fillRect(117,62,167,34);g.setPaint(new GradientPaint(0,62,new Color(65,42,31),0,96,new Color(31,22,20)));g.fillRect(121,64,163,30);for(int i=0;i<23;i++){int x=284-(int)(163*(1-Math.pow(2,-(24-i)/12.0))/(1-Math.pow(2,-2)));g.setColor(metal);g.drawLine(x,64,x,94);if(i==2||i==4||i==6||i==8||i==11||i==14||i==16||i==18||i==20){g.setColor(new Color(224,220,206));g.fillOval(x+3,77,5,5);}}
        Path2D head=new Path2D.Double();head.moveTo(282,63);if(single){head.curveTo(300,60,303,48,327,53);head.curveTo(345,55,345,80,330,87);head.lineTo(282,95);}else{head.lineTo(295,52);head.lineTo(333,47);head.lineTo(340,61);head.lineTo(340,98);head.lineTo(295,107);head.lineTo(282,95);}head.closePath();g.setColor(single?new Color(196,148,91):c.darker());g.fill(head);g.setColor(metal);g.draw(head);for(int i=0;i<6;i++){int x=single?291+i*7:300+(i%3)*13;int y=single?54:i<3?49:101;g.fillRoundRect(x-3,y-5,8,10,4,4);}
        for(int j=0;j<(single&&shape==0?3:2);j++){int x=82+j*(single?15:27);g.setColor(single?new Color(240,236,218):new Color(20,23,27));g.fillRoundRect(x,59,single?10:19,40,4,4);if(!single){g.setColor(metal);g.fillRoundRect(x+2,61,15,36,3,3);}g.setColor(single?Color.GRAY:Color.DARK_GRAY);for(int i=0;i<6;i++)g.fillOval(x+4,65+i*5,3,3);}
        g.setColor(metal);g.fillRoundRect(60,60,12,39,3,3);if(!single)g.fillRoundRect(43,62,9,35,3,3);for(int i=0;i<6;i++){g.setColor(new Color(230,232,220,200));g.setStroke(new BasicStroke(.45f+i*.12f));g.drawLine(single?61:44,66+i*5,282,66+i*5);int tx=single?291+i*7:300+(i%3)*13;g.drawLine(282,66+i*5,tx,single?59:i<3?54:99);}
        for(int i=0;i<(shape==3?4:3);i++){int x=55+i%2*19,y=107+i/2*15;g.setColor(new Color(25,23,23));g.fillOval(x,y,12,12);g.setColor(metal);g.drawOval(x+1,y+1,10,10);g.drawLine(x+6,y+2,x+6,y+5);}g.dispose();}
}
