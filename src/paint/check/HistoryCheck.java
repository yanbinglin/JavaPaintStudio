package paint.check;
import paint.model.*;
import paint.command.History;
import java.awt.Rectangle;
public class HistoryCheck {
    public static void main(String[] args){
        var d=new DrawingDocument(100,100);var h=new History();var bg=new Background(-123,null,new Background.StretchLayout());
        assert new Background.ContainLayout().fit(100,100,100,50).equals(new Rectangle(0,25,100,50));
        assert bg.layout().fit(100,100,100,50).equals(new Rectangle(0,0,100,100));
        var s=new Style("铅笔",-1,4,false);
        var p=java.util.List.of(new Figure.Pt(0,0),new Figure.Pt(10,10));var a=new Figure.Line(p,s,1);var b=new Figure.Line(p,s,2);
        h.execute(new History.SetBackgroundCommand(d,bg));h.execute(new History.AddFigureCommand(d,a));
        h.execute(new History.AddFigureCommand(d,b));h.undo();h.markSaved();
        h.execute(new History.AddFigureCommand(d,b));assert !h.canRedo()&&h.dirty();
        h.execute(new History.ClearFiguresCommand(d));assert d.figures().isEmpty();
        h.undo();assert d.figures().equals(java.util.List.of(a,b))&&d.background()==bg;h.redo();h.undo();h.undo();
        assert !h.dirty();h.undo();h.undo();assert !h.canUndo() && d.background()!=bg;
        System.out.println("T04-T05 layout, undo branch, saved revision, memento passed");
    }
}
