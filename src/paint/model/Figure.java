package paint.model;
import java.awt.Shape;
import java.awt.geom.*;
import java.util.List;
import paint.render.Brush;
public abstract class Figure {
    public record Pt(int x, int y) {}
    public final List<Pt> points;
    public final Style style;
    public final long seed;
    private final Brush brush;
    protected Figure(List<Pt> points, Style style, long seed) {
        if (points.isEmpty()) throw new IllegalArgumentException("缺少坐标");
        this.points=List.copyOf(points); this.style=style; this.seed=seed;
        this.brush=Brush.of(style);
    }
    public abstract Shape path();
    public abstract void accept(Visitor v);
    public void draw(java.awt.Graphics2D g) { brush.paint(g,path(),style,seed); }
    public interface Visitor {
        void visit(Line f); void visit(Rect f); void visit(Oval f); void visit(Free f);
    }
    public static final class Line extends Figure {
        public Line(List<Pt> p,Style s,long seed){super(p,s,seed);}
        public Shape path(){Pt a=points.get(0), b=points.get(1);return new Line2D.Double(a.x,a.y,b.x,b.y);}
        public void accept(Visitor v){v.visit(this);}
    }
    public static final class Rect extends Figure {
        public Rect(List<Pt> p,Style s,long seed){super(p,s,seed);}
        public Shape path(){return bounds();}
        public void accept(Visitor v){v.visit(this);}
    }
    protected Rectangle2D bounds(){
        Pt a=points.get(0), b=points.get(1);
        return new Rectangle2D.Double(Math.min(a.x,b.x),Math.min(a.y,b.y),Math.abs((double)a.x-b.x),Math.abs((double)a.y-b.y));
    }
    public static final class Oval extends Figure {
        public Oval(List<Pt> p,Style s,long seed){super(p,s,seed);}
        public Shape path(){Rectangle2D r=bounds();return new Ellipse2D.Double(r.getX(),r.getY(),r.getWidth(),r.getHeight());}
        public void accept(Visitor v){v.visit(this);}
    }
    public static final class Free extends Figure {
        public Free(List<Pt> p,Style s,long seed){super(p,s,seed);}
        public Shape path(){
            Path2D path=new Path2D.Double(); Pt first=points.get(0);path.moveTo(first.x,first.y);
            for(Pt p:points)path.lineTo(p.x,p.y);
            if(points.size()==1)path.lineTo(first.x+0.01,first.y);
            return path;
        }
        public void accept(Visitor v){v.visit(this);}
    }
}
