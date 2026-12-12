package paint.ui;
import java.awt.*;
import java.awt.event.*;
import javax.swing.*;
import javax.imageio.ImageIO;
import paint.model.*;
import paint.command.History.*;
import java.io.*;
public class EditorMediator {
    public final JFrame frame=new JFrame("画笔工作室");
    public final CanvasView canvas=new CanvasView();
    public final JMenuBar menus=new JMenuBar();
    final JLabel status=new JLabel();
    final Action undo=action("撤销",()->canvas.history.undo()),redo=action("重做",()->canvas.history.redo());
    final ToolBar toolbar; FileActions files;
    static Action action(String title,Runnable work){return new AbstractAction(title){public void actionPerformed(ActionEvent e){work.run();}};}
    JMenuItem item(JMenu menu,String label,String key,Runnable work){
        JMenuItem i=menu.add(action(label,work));if(key!=null)i.setAccelerator(KeyStroke.getKeyStroke(key));return i;
    }
    public EditorMediator(){
        toolbar=new ToolBar((tool,style)->{canvas.controller.cancel();canvas.controller.tool=tool;canvas.controller.style=style;canvas.repaint();refresh();});
        JMenu edit=new JMenu("编辑"),bg=new JMenu("背景");menus.add(edit);menus.add(bg);
        undo.putValue(Action.ACCELERATOR_KEY,KeyStroke.getKeyStroke("control Z"));
        redo.putValue(Action.ACCELERATOR_KEY,KeyStroke.getKeyStroke("control Y"));
        edit.add(undo);edit.add(redo);toolbar.addSeparator();toolbar.add(undo);toolbar.add(redo);
        item(edit,"清空图元",null,()->{if(!canvas.doc.figures().isEmpty())canvas.history.execute(new ClearFiguresCommand(canvas.doc));});
        item(bg,"纯色背景",null,()->{Color c=JColorChooser.showDialog(frame,"背景颜色",new Color(canvas.doc.background().rgb()));
            if(c!=null)setBackground(new Background(c.getRGB(),null,canvas.doc.background().layout()));});
        item(bg,"载入图片",null,()->{
            JFileChooser chooser=new JFileChooser();if(chooser.showOpenDialog(frame)!=JFileChooser.APPROVE_OPTION)return;
            try{var image=ImageIO.read(chooser.getSelectedFile());if(image==null)throw new IOException("无法识别图片");
                setBackground(new Background(canvas.doc.background().rgb(),image,canvas.doc.background().layout()));
            }catch(IOException e){error(e);}
        });
        item(bg,"等比居中",null,()->layout(new Background.ContainLayout()));item(bg,"拉伸铺满",null,()->layout(new Background.StretchLayout()));
        canvas.history.subscribe(this::refresh);
        frame.setJMenuBar(menus);frame.add(toolbar,BorderLayout.NORTH);frame.add(new JScrollPane(canvas));frame.add(status,BorderLayout.SOUTH);
        frame.setDefaultCloseOperation(JFrame.DISPOSE_ON_CLOSE);frame.setSize(1040,760);frame.setLocationByPlatform(true);files=new FileActions(this);refresh();
    }
    void setBackground(Background bg){canvas.history.execute(new SetBackgroundCommand(canvas.doc,bg));}
    void layout(Background.Layout l){Background b=canvas.doc.background();setBackground(new Background(b.rgb(),b.image(),l));}
    void error(Exception e){JOptionPane.showMessageDialog(frame,e.getMessage(),"操作失败",JOptionPane.ERROR_MESSAGE);}
    void refresh(){
        undo.setEnabled(canvas.history.canUndo());redo.setEnabled(canvas.history.canRedo());
        status.setText("  "+(toolbar==null?"手写":toolbar.tools.getSelectedItem())+"    "+canvas.controller.style.brush()+"    "+canvas.controller.style.width()+" px    图元 "+canvas.doc.figures().size());
        var stats=new FigureStatsVisitor();canvas.doc.figures().forEach(f->f.accept(stats));status.setText(status.getText()+"    "+stats);frame.setTitle((canvas.history.dirty()?"* ":"")+(files==null||files.current==null?"新画布":files.current.getFileName())+" · 画笔工作室");
    }
}
