package paint.ui;
import javax.swing.*;
import javax.swing.filechooser.FileNameExtensionFilter;
import java.awt.event.*;
import java.io.IOException;
import java.nio.file.*;
import paint.io.ArtworkFiles;
import paint.model.DrawingDocument;
public class FileActions {
    final EditorMediator editor;
    final ArtworkFiles service=new ArtworkFiles();
    Path current;
    public FileActions(EditorMediator editor){
        this.editor=editor;JMenu file=new JMenu("文件");editor.menus.add(file,0);
        editor.item(file,"新建","control N",()->{if(canLeave())install(new DrawingDocument(960,640),null);});
        editor.item(file,"打开工程…","control O",()->{
            Path p=choose(false,"brushdoc");if(p!=null&&canLeave())open(p);
        });
        editor.item(file,"保存工程","control S",()->save(false));
        editor.item(file,"工程另存为…","control shift S",()->save(true));
        JMenu export=new JMenu("导出图像");file.add(export);
        for(String fmt:new String[]{"jpg","bmp","png"})editor.item(export,fmt.toUpperCase()+"…",null,()->{
            Path p=choose(true,fmt);if(p!=null)try{service.export(p,fmt,editor.canvas.doc);}catch(IOException e){report(e);}
        });
        editor.frame.setDefaultCloseOperation(JFrame.DO_NOTHING_ON_CLOSE);
        editor.frame.addWindowListener(new WindowAdapter(){public void windowClosing(WindowEvent e){if(canLeave())editor.frame.dispose();}});
    }
    void report(IOException e){editor.error(e);}
    void install(DrawingDocument doc,Path path){current=path;editor.canvas.bind(doc);editor.refresh();}
    boolean open(Path path){
        try{DrawingDocument next=service.open(path);install(next,path);return true;}catch(IOException e){report(e);return false;}
    }
    int ask(){return JOptionPane.showConfirmDialog(editor.frame,"当前工程有修改，是否保存？","未保存的工程",JOptionPane.YES_NO_CANCEL_OPTION);}
    boolean canLeave(){if(!editor.canvas.history.dirty())return true;return switch(ask()){
        case JOptionPane.YES_OPTION->save(false);case JOptionPane.NO_OPTION->true;default->false;};}
    boolean save(boolean as){
        Path path=(as||current==null)?choose(true,"brushdoc"):current;
        if(path==null)return false;
        try{service.save(path,editor.canvas.doc);current=path;editor.canvas.history.markSaved();return true;}catch(IOException e){report(e);return false;}
    }
    Path choose(boolean output,String ext){
        JFileChooser fc=new JFileChooser();fc.setFileFilter(new FileNameExtensionFilter(ext.toUpperCase()+" 文件",ext));
        int result=output?fc.showSaveDialog(editor.frame):fc.showOpenDialog(editor.frame);
        if(result!=JFileChooser.APPROVE_OPTION)return null;
        Path p=fc.getSelectedFile().toPath();
        if(output&&!p.getFileName().toString().toLowerCase(java.util.Locale.ROOT).endsWith("."+ext))p=p.resolveSibling(p.getFileName()+"."+ext);
        if(output&&Files.exists(p)&&JOptionPane.showConfirmDialog(editor.frame,"已有同名文件，是否替换？","确认覆盖",JOptionPane.YES_NO_OPTION)!=JOptionPane.YES_OPTION)return null;
        return p;
    }
}
