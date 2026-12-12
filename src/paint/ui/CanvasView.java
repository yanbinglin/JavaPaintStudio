package paint.ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.*;
import paint.model.*;
import paint.render.CanvasRenderer;
import paint.tool.ToolController;
import paint.command.History;
public class CanvasView extends JPanel {
    public DrawingDocument doc;
    public final History history=new History();
    public final ToolController controller=new ToolController(f->history.execute(new History.AddFigureCommand(doc,f)));
    private final Runnable refresh=this::repaint;
    public void bind(DrawingDocument next){
        controller.cancel();if(doc!=null)doc.unsubscribe(refresh);doc=next;doc.subscribe(refresh);
        setPreferredSize(new Dimension(doc.width,doc.height));history.reset();revalidate();repaint();
    }
    public CanvasView(){
        bind(new DrawingDocument(960,640));setBackground(Color.WHITE);
        MouseAdapter listener=new MouseAdapter(){
            public void mousePressed(MouseEvent e){if(SwingUtilities.isLeftMouseButton(e))controller.press(ToolController.SwingPointerAdapter.from(e));repaint();}
            public void mouseDragged(MouseEvent e){controller.move(ToolController.SwingPointerAdapter.from(e));repaint();}
            public void mouseReleased(MouseEvent e){if(SwingUtilities.isLeftMouseButton(e))controller.release(ToolController.SwingPointerAdapter.from(e));repaint();}
        };
        addMouseListener(listener);addMouseMotionListener(listener);
        registerKeyboardAction(e->{controller.cancel();repaint();},KeyStroke.getKeyStroke("ESCAPE"),WHEN_IN_FOCUSED_WINDOW);
    }
    protected void paintComponent(Graphics g){
        super.paintComponent(g);CanvasRenderer.draw((Graphics2D)g,doc);
        if(controller.preview!=null){
            Graphics2D copy=(Graphics2D)g.create();try{copy.clipRect(0,0,doc.width,doc.height);
            copy.setRenderingHint(RenderingHints.KEY_ANTIALIASING,RenderingHints.VALUE_ANTIALIAS_ON);controller.preview.draw(copy);}finally{copy.dispose();}
        }
    }
}
