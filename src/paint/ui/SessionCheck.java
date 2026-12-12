package paint.ui;
import java.io.*;
import java.nio.file.*;
import javax.swing.*;
import paint.model.*;
import paint.command.History.*;
public class SessionCheck {
    public static void main(String[] args)throws Exception{
        Path dir=Files.createTempDirectory("session-");
        SwingUtilities.invokeAndWait(()->{
            EditorMediator e=new EditorMediator();e.frame.setVisible(true);
            class Probe extends FileActions{
                int answer;Path target;IOException failure;
                Probe(){super(e);}int ask(){return answer;}Path choose(boolean output,String ext){return target;}
                void report(IOException error){failure=error;}
            }
            try{var f=new Probe();e.canvas.history.execute(new SetBackgroundCommand(e.canvas.doc,Background.white()));
                f.answer=JOptionPane.CANCEL_OPTION;assert !f.canLeave();
                f.answer=JOptionPane.NO_OPTION;assert f.canLeave()&&e.canvas.history.dirty();
                f.answer=JOptionPane.YES_OPTION;assert !f.canLeave();
                f.target=dir.resolve("missing/x.brushdoc");assert !f.canLeave()&&e.canvas.history.dirty();
                f.target=dir.resolve("saved.brushdoc");assert f.canLeave()&&!e.canvas.history.dirty();
                var prev=e.canvas.doc;assert !f.open(dir.resolve("absent")) && e.canvas.doc==prev;
                assert f.open(f.target)&&e.canvas.doc!=prev && !e.canvas.history.canUndo();
            }finally{e.frame.dispose();}
        });
        System.out.println("session save/discard/cancel, failed save/open and successful reset passed");
    }
}
