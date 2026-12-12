package paint.command;
import paint.model.*;
import java.util.*;
public final class History {
    public interface EditCommand{void execute();void undo();}
    public record AddFigureCommand(DrawingDocument doc,Figure figure) implements EditCommand{
        public void execute(){doc.add(figure);}public void undo(){doc.removeLast();}
    }
    public static final class SetBackgroundCommand implements EditCommand{
        private final DrawingDocument doc;private final Background before,after;
        public SetBackgroundCommand(DrawingDocument doc,Background after){this.doc=doc;this.after=after;before=doc.background();}
        public void execute(){doc.background(after);}public void undo(){doc.background(before);}
    }
    public static final class ClearFiguresCommand implements EditCommand{
        private final DrawingDocument doc;private final DrawingDocument.FiguresMemento snapshot;
        public ClearFiguresCommand(DrawingDocument doc){this.doc=doc;snapshot=doc.snapshot();}
        public void execute(){doc.clear();}public void undo(){doc.restore(snapshot);}
    }
    private record Entry(EditCommand command,long before,long after){}
    private final Deque<Entry> undo=new ArrayDeque<>(),redo=new ArrayDeque<>();
    private long sequence,current,saved;
    private final List<Runnable> observers=new ArrayList<>();
    public void subscribe(Runnable r){observers.add(r);}
    private void changed(){observers.forEach(Runnable::run);}
    public void execute(EditCommand c){
        c.execute();undo.push(new Entry(c,current,++sequence));current=sequence;redo.clear();changed();
    }
    public boolean canUndo(){return !undo.isEmpty();}public boolean canRedo(){return !redo.isEmpty();}
    public void undo(){if(canUndo()){Entry e=undo.peek();e.command.undo();redo.push(undo.pop());current=e.before;changed();}}
    public void redo(){if(canRedo()){Entry e=redo.peek();e.command.execute();undo.push(redo.pop());current=e.after;changed();}}
    public boolean dirty(){return current!=saved;}
    public void markSaved(){saved=current;changed();}
    public void reset(){undo.clear();redo.clear();current=++sequence;markSaved();}
}
