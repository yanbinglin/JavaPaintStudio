package paint.model;
import java.util.*;
public final class DrawingDocument {
    public final int width,height;
    private Background background=Background.white();
    private final List<Figure> figures=new ArrayList<>();
    private final List<Runnable> listeners=new ArrayList<>();
    public DrawingDocument(int width,int height){this.width=width;this.height=height;}
    public Background background(){return background;}
    public List<Figure> figures(){return Collections.unmodifiableList(figures);}
    public void subscribe(Runnable r){listeners.add(r);}
    public void unsubscribe(Runnable r){listeners.remove(r);}
    private void changed(){List.copyOf(listeners).forEach(Runnable::run);}
    public void add(Figure f){figures.add(f);changed();}
    public void removeLast(){figures.remove(figures.size()-1);changed();}
    public void background(Background bg){background=bg;changed();}
    public void clear(){figures.clear();changed();}
    public static final class FiguresMemento {
        private final List<Figure> saved;
        private FiguresMemento(List<Figure> f){saved=List.copyOf(f);}
    }
    public FiguresMemento snapshot(){return new FiguresMemento(figures);}
    public void restore(FiguresMemento m){figures.clear();figures.addAll(m.saved);changed();}
}
