package paint.tool;
import paint.model.*;
import paint.model.Figure.*;
import java.util.List;
public abstract class DrawingTool {
    public abstract Figure createFigure(List<Pt> p,Style s,long seed,boolean shift);
    protected List<Pt> ends(List<Pt> p){return List.of(p.get(0),p.get(p.size()-1));}
    public static final class LineTool extends DrawingTool {
        public Figure createFigure(List<Pt> p,Style s,long n,boolean shift){return new Line(ends(p),s,n);}
    }
    public static final class RectTool extends DrawingTool {
        public Figure createFigure(List<Pt> p,Style s,long n,boolean shift){return new Rect(ends(p),s,n);}
    }
    public static final class EllipseTool extends DrawingTool {
        public Figure createFigure(List<Pt> p,Style s,long n,boolean shift){
            List<Pt> e=ends(p);
            if(shift){Pt a=e.get(0),b=e.get(1);int dx=b.x()-a.x(),dy=b.y()-a.y(),d=Math.max(Math.abs(dx),Math.abs(dy));
                e=List.of(a,new Pt(a.x()+(dx<0?-d:d),a.y()+(dy<0?-d:d)));}
            return new Oval(e,s,n);
        }
    }
    public static final class FreehandTool extends DrawingTool {
        public Figure createFigure(List<Pt> p,Style s,long n,boolean shift){return new Free(p,s,n);}
    }
}
