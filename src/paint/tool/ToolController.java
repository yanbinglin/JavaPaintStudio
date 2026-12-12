package paint.tool;
import paint.model.*;
import paint.model.Figure.Pt;
import java.util.*;
import java.util.function.Consumer;
import java.awt.event.*;
public class ToolController {
    public record PointerInput(Pt point,boolean shift) {}
    public static class SwingPointerAdapter {
        public static PointerInput from(MouseEvent e){return new PointerInput(new Pt(e.getX(),e.getY()),e.isShiftDown());}
    }
    private interface GestureState {
        default void press(PointerInput p){} default void move(PointerInput p){} default void release(PointerInput p){}
    }
    private final class IdleState implements GestureState {
        public void press(PointerInput p){points.clear();points.add(p.point());seed=new Random().nextLong();state=new DraggingState();preview=make(p);}
    }
    private final class DraggingState implements GestureState {
        public void move(PointerInput p){
            if(!points.get(points.size()-1).equals(p.point()))points.add(p.point());
            preview=make(p);
        }
        public void release(PointerInput p){move(p);Figure result=preview;cancel();commit.accept(result);}
    }
    private final List<Pt> points=new ArrayList<>();
    private final Consumer<Figure> commit;
    private GestureState state=new IdleState();
    private long seed;
    public DrawingTool tool=new DrawingTool.LineTool();
    public Style style=new Style("铅笔",0xff212121,4,false);
    public Figure preview;
    public ToolController(Consumer<Figure> commit){this.commit=commit;}
    private Figure make(PointerInput p){return tool.createFigure(points,style,seed,p.shift());}
    public void press(PointerInput p){state.press(p);}
    public void move(PointerInput p){state.move(p);}
    public void release(PointerInput p){state.release(p);}
    public void cancel(){state=new IdleState();preview=null;points.clear();}
}
