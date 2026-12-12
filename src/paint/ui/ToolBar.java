package paint.ui;
import javax.swing.*;
import java.awt.*;
import paint.model.Style;
import paint.tool.*;
public class ToolBar extends JToolBar {
    final JComboBox<String> tools,brushes;
    final JSpinner width=new JSpinner(new SpinnerNumberModel(4,1,64,1));
    final JCheckBox translucent=new JCheckBox("半透明");
    private Color color=new Color(0x24364b);
    public ToolBar(java.util.function.BiConsumer<DrawingTool,Style> changed){
        setFloatable(false);
        ToolRegistry registry=new ToolRegistry();
        tools=new JComboBox<>(registry.names());brushes=new JComboBox<>(new String[]{"铅笔","毛笔","蜡笔"});
        var pool=new Style.StylePool();
        JButton picker=new JButton("颜色");picker.setForeground(color);
        Runnable select=()->{
            DrawingTool tool=registry.get((String)tools.getSelectedItem());
            Style style=pool.intern(new Style((String)brushes.getSelectedItem(),color.getRGB(),(int)width.getValue(),translucent.isSelected()));
            changed.accept(tool,style);
        };
        tools.addActionListener(e->select.run());brushes.addActionListener(e->select.run());
        width.addChangeListener(e->select.run());translucent.addActionListener(e->select.run());
        picker.addActionListener(e->{Color picked=JColorChooser.showDialog(this,"选择画笔颜色",color);
            if(picked!=null){color=picked;picker.setForeground(color);select.run();}});
        add(new JLabel(" 工具 "));add(tools);add(new JLabel(" 笔形 "));add(brushes);add(picker);
        add(new JLabel(" 线宽 "));add(width);add(translucent);select.run();
    }
}
