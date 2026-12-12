package paint.tool;
import java.util.*;
public final class ToolRegistry {
    private final Map<String,DrawingTool> entries=new LinkedHashMap<>();
    public ToolRegistry(){
        entries.put("手写",new DrawingTool.FreehandTool());entries.put("直线",new DrawingTool.LineTool());
        entries.put("椭圆",new DrawingTool.EllipseTool());entries.put("矩形",new DrawingTool.RectTool());
    }
    public String[] names(){return entries.keySet().toArray(String[]::new);}
    public DrawingTool get(String name){return Objects.requireNonNull(entries.get(name));}
}
