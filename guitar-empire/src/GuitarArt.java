import javax.swing.*;
import java.awt.*;
import java.awt.geom.*;

/** Original vector guitar illustrations, drawn at any display resolution. */
public class GuitarArt extends JComponent {
    private final Gear gear;
    GuitarArt(Gear gear){this.gear=gear;setPreferredSize(new Dimension(240,125));setMinimumSize(new Dimension(150,90));}
    @Override protected void paintComponent(Graphics graphics){
        Graphics2D g=(Graphics2D)graphics.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
        double scale=Math.min(getWidth()/300.0,getHeight()/150.0);g.translate((getWidth()-300*scale)/2,(getHeight()-150*scale)/2);g.scale(scale,scale);
        g.setPaint(new GradientPaint(0,0,new Color(38,46,61),300,150,new Color(17,20,29)));g.fillRoundRect(0,0,300,150,22,22);
        g.translate(6,8);g.rotate(-.15,145,75);
        Path2D body=new Path2D.Double();
        switch(gear.shape()){
            case 2 -> {body.moveTo(15,8);body.lineTo(112,58);body.lineTo(139,65);body.lineTo(139,84);body.lineTo(112,91);body.lineTo(15,135);body.lineTo(47,75);body.closePath();}
            case 1 -> {body.moveTo(90,32);body.curveTo(135,15,142,34,126,61);body.lineTo(136,82);body.curveTo(151,123,69,138,32,111);body.curveTo(2,88,11,37,44,28);body.curveTo(64,19,76,35,90,32);body.closePath();}
            case 3 -> {body.moveTo(104,50);body.curveTo(120,15,148,46,129,66);body.lineTo(135,84);body.curveTo(151,119,85,141,43,122);body.curveTo(0,103,2,44,39,29);body.curveTo(72,12,99,23,104,50);body.closePath();}
            default -> {body.moveTo(87,48);body.curveTo(107,6,138,13,123,46);body.lineTo(116,61);body.lineTo(138,71);body.curveTo(146,95,122,124,87,120);body.curveTo(59,132,21,116,20,83);body.curveTo(8,49,37,22,61,32);body.curveTo(77,34,75,62,87,48);body.closePath();}
        }
        Color c=new Color(gear.color());g.setPaint(new GradientPaint(20,25,c.brighter(),125,125,c.darker()));g.fill(body);g.setColor(c.brighter());g.setStroke(new BasicStroke(2));g.draw(body);
        g.setColor(new Color(135,91,57));g.fillRoundRect(101,64,145,22,5,5);g.setColor(new Color(65,42,34));g.fillRect(106,65,137,20);
        for(int i=0;i<15;i++){int x=109+i*9;g.setColor(new Color(191,190,183));g.drawLine(x,65,x,84);if(i==2||i==4||i==6||i==8||i==11){g.setColor(Color.WHITE);g.fillOval(x-4,73,3,3);}}
        g.setColor(c.brighter());g.fillRoundRect(241,58,43,31,9,9);g.setColor(new Color(225,225,225));for(int i=0;i<6;i++)g.fillOval(243+i*6,54,5,8);
        g.setColor(new Color(31,32,36));g.fillRoundRect(60,60,45,30,10,10);g.setColor(new Color(220,219,205));g.fillRoundRect(65,62,10,26,3,3);g.fillRoundRect(86,62,10,26,3,3);g.fillRect(49,60,9,30);
        for(int i=0;i<6;i++){g.setColor(new Color(240,236,221,180));g.setStroke(new BasicStroke(.5f+i*.12f));g.drawLine(53,68+i*3,274,68+i*3);}
        g.setColor(new Color(225,220,204));g.fillOval(64,100,8,8);g.fillOval(80,105,8,8);g.dispose();
    }
}
