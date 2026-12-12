package paint.ui;
import javax.swing.*;
import java.nio.file.Path;
public final class Main {
    public static void main(String[] args){
        SwingUtilities.invokeLater(()->{
            EditorMediator editor=new EditorMediator();
            if(args.length==1)editor.files.open(Path.of(args[0]));
            editor.frame.setVisible(true);
        });
    }
}
