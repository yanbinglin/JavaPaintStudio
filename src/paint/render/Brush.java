package paint.render;
import java.awt.*;
import java.awt.geom.*;
import java.util.Random;
import paint.model.Style;
public interface Brush {
    void paint(Graphics2D g,Shape path,Style s,long seed);
    static Brush of(Style s){
        Brush brush=switch(s.brush()){
            case "毛笔" -> new InkBrush();
            case "蜡笔" -> new CrayonBrush();
            default -> new PencilBrush();
        };
        return s.translucent()?new TranslucentBrush(brush):brush;
    }
    class PencilBrush implements Brush {
        public void paint(Graphics2D g,Shape path,Style s,long seed){
            g.setColor(new Color(s.rgb(),true));g.setStroke(new BasicStroke(s.width(),1,1));g.draw(path);
        }
    }
    interface Dab {void at(double x,double y,double progress,double angle);}
    static void sample(Shape shape,double spacing,Dab dab){
        // Flatten once, then stamp at regular distances along the whole path.
        var pts=new java.util.ArrayList<Point2D.Double>();double[] coords=new double[6];double total=0;
        for(PathIterator it=shape.getPathIterator(null,0.45);!it.isDone();it.next()){
            int type=it.currentSegment(coords);
            Point2D.Double p=type==PathIterator.SEG_CLOSE?pts.get(0):new Point2D.Double(coords[0],coords[1]);
            if(!pts.isEmpty())total+=pts.get(pts.size()-1).distance(p);pts.add(p);
        }
        if(pts.isEmpty())return;
        double walked=0,next=0;
        for(int i=1;i<pts.size();i++){
            var a=pts.get(i-1);var b=pts.get(i);double length=a.distance(b);
            if(length==0)continue;
            while(next<=walked+length){
                double t=(next-walked)/length;
                dab.at(a.x+(b.x-a.x)*t,a.y+(b.y-a.y)*t,next/total,Math.atan2(b.y-a.y,b.x-a.x));next+=spacing;
            }
            walked+=length;
        }
        if(total==0)dab.at(pts.get(0).x,pts.get(0).y,0,0);
    }
    class InkBrush implements Brush {
        public void paint(Graphics2D g,Shape path,Style s,long seed){
            g.setColor(new Color(s.rgb(),true));
            sample(path,0.65,(x,y,t,angle)->{
                double w=Math.max(1,s.width()*(0.36+0.72*Math.sin(Math.PI*t))*(0.85+0.15*Math.cos(angle)));
                g.fill(new Ellipse2D.Double(x-w/2,y-w/2,w,w));
            });
        }
    }
    class CrayonBrush implements Brush {
        public void paint(Graphics2D g,Shape path,Style s,long seed){
            Random random=new Random(seed);g.setColor(new Color(s.rgb(),true));
            sample(path,1,(x,y,t,angle)->{
                for(int n=0;n<=s.width()/2;n++){
                    double theta=random.nextDouble()*2*Math.PI,r=Math.sqrt(random.nextDouble())*s.width()/2;
                    g.fill(new Rectangle2D.Double(x+r*Math.cos(theta),y+r*Math.sin(theta),1.15,1.15));
                }
            });
        }
    }
    record TranslucentBrush(Brush inner) implements Brush {
        public void paint(Graphics2D g,Shape path,Style s,long seed){
            // Composite each finished stroke once so overlapping dabs keep even opacity.
            Rectangle r=path.getBounds();r.grow(s.width()+2,s.width()+2);
            Rectangle clip=g.getClipBounds();if(clip!=null)r=r.intersection(clip);
            if(r.isEmpty())return;
            var layer=new java.awt.image.BufferedImage(r.width,r.height,java.awt.image.BufferedImage.TYPE_INT_ARGB);
            Graphics2D local=layer.createGraphics();
            try{local.setRenderingHints(g.getRenderingHints());local.translate(-r.x,-r.y);inner.paint(local,path,s,seed);}finally{local.dispose();}
            Graphics2D copy=(Graphics2D)g.create();
            try{copy.setComposite(AlphaComposite.SrcOver.derive(.48f));copy.drawImage(layer,r.x,r.y,null);}finally{copy.dispose();}
        }
    }
}
