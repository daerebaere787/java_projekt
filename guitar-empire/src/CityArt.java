import javax.swing.*;
import java.awt.*;
import java.util.Random;
/** Stylised night map. The districts are represented in the job board below. */
final class CityArt extends JComponent {
    final World world;CityArt(World world){this.world=world;setPreferredSize(new Dimension(900,200));setMaximumSize(new Dimension(Integer.MAX_VALUE,220));}
    protected void paintComponent(Graphics gg){Graphics2D g=(Graphics2D)gg.create();g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);g.scale(getWidth()/900.,getHeight()/220.);g.setPaint(new GradientPaint(0,0,new Color(18,28,62),0,220,new Color(47,28,66)));g.fillRoundRect(0,0,900,220,20,20);Random r=new Random(80);for(int i=0;i<80;i++){g.setColor(new Color(180,198,230,100));g.fillOval(r.nextInt(900),r.nextInt(110),2,2);}g.setColor(new Color(242,178,100));g.fillOval(742,18,52,52);for(int x=0;x<900;x+=33){int h=25+r.nextInt(85);g.setColor(new Color(20,26,48));g.fillRect(x,130-h,30,h);for(int a=x+5;a<x+27;a+=8)for(int y=140-h;y<125;y+=11){g.setColor(r.nextBoolean()?new Color(237,181,83,160):new Color(64,159,200,85));g.fillRect(a,y,4,6);}}
        g.setColor(new Color(14,18,30));g.fillRect(0,130,900,90);g.setStroke(new BasicStroke(3));g.setColor(new Color(75,110,143));g.drawLine(30,174,870,174);String[] d={"ALTSTADT","CLUB","STUDIO","MEDIEN","INDUSTRIE","PARK","DOWNTOWN","FESTIVAL"};for(int i=0;i<d.length;i++){int x=55+i*113;g.setColor(i*5<=world.reputation?Game.GOLD:new Color(80,108,137));g.fillOval(x-6,168,12,12);g.setFont(new Font("SansSerif",Font.BOLD,11));g.drawString(d[i],x-g.getFontMetrics().stringWidth(d[i])/2,199);}
        g.setColor(new Color(9,15,28,175));g.fillRoundRect(18,15,370,75,10,10);g.setFont(new Font("SansSerif",Font.BOLD,30));g.setColor(Game.TEXT);g.drawString("BACKSTAGE CITY",31,48);g.setFont(new Font("SansSerif",Font.BOLD,13));g.setColor(Game.GOLD);g.drawString("TAG "+world.day+"  /  DEINE MUSIK. DEINE REGELN.",33,72);g.dispose();}
}
