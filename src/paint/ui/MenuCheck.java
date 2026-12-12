package paint.ui;
import javax.swing.*;
import java.awt.*;
import java.awt.event.MouseEvent;
import java.nio.file.*;
import java.util.concurrent.atomic.AtomicReference;
import javax.imageio.ImageIO;
import paint.io.ArtworkFiles;
public class MenuCheck {
    // Drive production menu items. A timer supplies the path to the modal Swing file chooser.
    static JFileChooser chooser(Container parent){
        for(Component child:parent.getComponents()){
            if(child instanceof JFileChooser found)return found;
            if(child instanceof Container c){var found=chooser(c);if(found!=null)return found;}
        }return null;
    }
    static void select(JMenuItem item,Path path){
        Timer timer=new Timer(100,null);timer.addActionListener(e->{
            for(Window w:Window.getWindows())if(w instanceof JDialog d&&w.isShowing()){
                var fc=chooser(d);if(fc!=null){timer.stop();fc.setSelectedFile(path.toFile());fc.approveSelection();return;}
            }
        });
        timer.start();try{item.doClick();}finally{timer.stop();}
    }
    static JMenuItem named(JMenu menu,String label){
        for(int i=0;i<menu.getItemCount();i++){var item=menu.getItem(i);if(item!=null&&label.equals(item.getText()))return item;}
        throw new AssertionError(label);
    }
    public static void main(String[] args)throws Exception{
        Path sample=Path.of(args.length == 0 ? "." : args[0], "examples", "河岸标注.brushdoc").toAbsolutePath().normalize();
        if (!Files.isRegularFile(sample)) throw new NoSuchFileException(sample.toString());
        Path tmp=Files.createTempDirectory("paint-ui-");
        var failure=new AtomicReference<Exception>();
        SwingUtilities.invokeAndWait(()->{
            EditorMediator ed=new EditorMediator();ed.frame.setVisible(true);
            try{
                JMenu files=ed.menus.getMenu(0);
                select(named(files,"打开工程…"),sample);assert ed.canvas.doc.figures().size()==4;
                ed.toolbar.tools.setSelectedItem("直线");
                CanvasCheck.mouse(ed.canvas,MouseEvent.MOUSE_PRESSED,122,90);
                CanvasCheck.mouse(ed.canvas,MouseEvent.MOUSE_DRAGGED,200,120);
                CanvasCheck.mouse(ed.canvas,MouseEvent.MOUSE_RELEASED,200,120);
                assert ed.canvas.doc.figures().size()==5&&ed.undo.isEnabled();
                ed.undo.actionPerformed(null);assert ed.redo.isEnabled();ed.redo.actionPerformed(null);
                select(named(files,"工程另存为…"),tmp.resolve("续画.brushdoc"));assert !ed.canvas.history.dirty();
                var exports=(JMenu)named(files,"导出图像");
                for(String format:new String[]{"jpg","bmp","png"}){
                    var p=tmp.resolve("演示."+format);select(named(exports,format.toUpperCase()+"…"),p);
                    var img=ImageIO.read(p.toFile());assert img.getWidth()==960 && img.getHeight()==640;
                }
                assert new ArtworkFiles().open(tmp.resolve("续画.brushdoc")).figures().size()==5;
            }catch(Exception ex){failure.set(ex);}finally{ed.frame.dispose();}
        });
        if(failure.get()!=null)throw failure.get();System.out.println("production menus: open sample, draw, undo/redo, save as, export JPG/BMP/PNG passed");
    }
}
