package paint.model;
import java.awt.*;
import java.awt.image.BufferedImage;
public record Background(int rgb, BufferedImage image, Layout layout){
    public interface Layout{Rectangle fit(int w,int h,int iw,int ih);}
    public static final class ContainLayout implements Layout {
        public Rectangle fit(int w,int h,int iw,int ih){
            double scale=Math.min((double)w/iw,(double)h/ih);
            int x=(int)Math.round(iw*scale),y=(int)Math.round(ih*scale);
            return new Rectangle((w-x)/2,(h-y)/2,x,y);
        }
    }
    public static final class StretchLayout implements Layout {
        public Rectangle fit(int w,int h,int iw,int ih){return new Rectangle(0,0,w,h);}
    }
    public static Background white(){return new Background(Color.WHITE.getRGB(),null,new ContainLayout());}
    public void draw(Graphics2D g,int w,int h){
        g.setColor(new Color(rgb));g.fillRect(0,0,w,h);
        if(image!=null){Rectangle r=layout.fit(w,h,image.getWidth(),image.getHeight());g.drawImage(image,r.x,r.y,r.width,r.height,null);}
    }
}
