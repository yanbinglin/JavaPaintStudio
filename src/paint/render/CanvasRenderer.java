package paint.render;
import java.awt.*;
import paint.model.*;
public final class CanvasRenderer {
    public static void draw(Graphics2D target,DrawingDocument doc){
        Graphics2D g=(Graphics2D)target.create();
        try{g.clipRect(0,0,doc.width,doc.height);g.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_INTERPOLATION,RenderingHints.VALUE_INTERPOLATION_BILINEAR);
            doc.background().draw(g,doc.width,doc.height);for(Figure f:doc.figures())f.draw(g);
        }finally{g.dispose();}
    }
}
