package paint.model;
public class FigureStatsVisitor implements Figure.Visitor {
    public int lines,rects,ovals,free;
    public void visit(Figure.Line f){lines++;}public void visit(Figure.Rect f){rects++;}
    public void visit(Figure.Oval f){ovals++;}public void visit(Figure.Free f){free++;}
    public String toString(){return "直线 "+lines+" · 矩形 "+rects+" · 椭圆 "+ovals+" · 手写 "+free;}
}
