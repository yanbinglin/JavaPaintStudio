package paint.ui;
import java.awt.*;
import java.awt.event.*;
import java.awt.image.BufferedImage;
import javax.swing.*;
public final class CanvasCheck {
    static void mouse(CanvasView c,int kind,int x,int y){
        c.dispatchEvent(new MouseEvent(c,kind,System.currentTimeMillis(),0,x,y,1,false,kind==MouseEvent.MOUSE_DRAGGED?0:1));
    }
    static int pixel(CanvasView c){
        BufferedImage image=new BufferedImage(960,640,BufferedImage.TYPE_INT_RGB);
        Graphics2D g=image.createGraphics();c.paint(g);g.dispose();return image.getRGB(70,70);
    }
    public static void main(String[] args)throws Exception{
        SwingUtilities.invokeAndWait(()->{
            JFrame f=new JFrame();CanvasView c=new CanvasView();f.add(c);f.pack();f.setVisible(true);
            try{
                mouse(c,501,30,30);mouse(c,506,110,110);mouse(c,502,110,110);
                assert pixel(c)!=Color.WHITE.getRGB();
                f.setVisible(false);f.setVisible(true);assert pixel(c)!=Color.WHITE.getRGB();
                mouse(c,501,20,20);c.controller.cancel();mouse(c,502,100,20);
                assert c.controller.preview==null;
            }finally{f.dispose();}
        });
        System.out.println("Swing canvas press/drag/release, redisplay and cancel passed");
    }
}
