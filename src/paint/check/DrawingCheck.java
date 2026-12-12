package paint.check;
import paint.model.*;
import paint.model.Figure.*;
import paint.tool.*;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.util.*;
public class DrawingCheck {
    public static int[] pixels(Figure f){
        BufferedImage img=new BufferedImage(160,160,2);Graphics2D g=img.createGraphics();
        g.setClip(0,0,160,160);f.draw(g);g.dispose();return img.getRGB(0,0,160,160,null,0,160);
    }
    public static void main(String[] args){
        var registry=new ToolRegistry();var points=java.util.List.of(new Pt(80,60),new Pt(50,40));
        var pool=new Style.StylePool();var s=pool.intern(new Style("铅笔",-16777216,10,false));
        assert pool.intern(new Style("铅笔",-16777216,10,false))==s;
        var oval=registry.get("椭圆").createFigure(points,s,1,true);
        assert oval.path().getBounds().equals(new Rectangle(50,30,30,30));
        assert registry.get("矩形").createFigure(points,s,2,false).path().getBounds().equals(new Rectangle(50,40,30,20));
        var hashes=new HashSet<Integer>();
        for(String brush:new String[]{"铅笔","毛笔","蜡笔"}){
            var style=new Style(brush,s.rgb(),10,false);
            var figure=registry.get("矩形").createFigure(points,style,42,false);
            int[] image=pixels(figure);assert Arrays.equals(image,pixels(figure));hashes.add(Arrays.hashCode(image));
            var faded=registry.get("矩形").createFigure(points,new Style(brush,s.rgb(),10,true),42,false);
            assert !Arrays.equals(image,pixels(faded));
            var dot=new Free(java.util.List.of(new Pt(50,50)),style,42);
            assert Arrays.stream(pixels(dot)).anyMatch(x->x!=0);
        }
        assert hashes.size()==3;
        System.out.println("T01-T03 geometry, dots, styles, texture, opacity passed");
    }
}
