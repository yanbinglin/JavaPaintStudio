package paint.io;
import paint.model.*;
import paint.model.Figure.*;
import java.io.*;
import java.nio.file.*;
import java.util.*;
import java.util.zip.*;
import javax.imageio.ImageIO;
import javax.xml.parsers.*;
import javax.xml.stream.*;
import org.w3c.dom.*;
public final class ProjectCodec {
    static final String XML="document.xml",BG="assets/background.png";
    public static final class XmlFigureWriter implements Visitor {
        final XMLStreamWriter w;final Map<Style,Integer> styles;
        XmlFigureWriter(XMLStreamWriter w,Map<Style,Integer> styles){this.w=w;this.styles=styles;}
        void figure(String type,Figure f){
            try{w.writeStartElement("figure");attr(w,"type",type);attr(w,"style",styles.get(f.style));attr(w,"seed",f.seed);
                for(Pt p:f.points){w.writeEmptyElement("p");attr(w,"x",p.x());attr(w,"y",p.y());}w.writeEndElement();
            }catch(XMLStreamException e){throw new IllegalStateException(e);}
        }
        public void visit(Line f){figure("line",f);}public void visit(Rect f){figure("rect",f);}
        public void visit(Oval f){figure("oval",f);}public void visit(Free f){figure("free",f);}
    }
    static void attr(XMLStreamWriter w,String key,Object value)throws XMLStreamException{w.writeAttribute(key,value.toString());}
    public void write(Path file,DrawingDocument d)throws IOException{
        try(var zip=new ZipOutputStream(Files.newOutputStream(file))){
            zip.putNextEntry(new ZipEntry(XML));var w=XMLOutputFactory.newFactory().createXMLStreamWriter(zip,"UTF-8");
            w.writeStartDocument("UTF-8","1.0");w.writeStartElement("drawing");attr(w,"version",1);
            attr(w,"width",d.width);attr(w,"height",d.height);attr(w,"background",d.background().rgb());
            attr(w,"image",d.background().image()!=null);attr(w,"layout",d.background().layout() instanceof Background.StretchLayout?"stretch":"contain");
            Map<Style,Integer> styles=new LinkedHashMap<>();for(Figure f:d.figures())styles.computeIfAbsent(f.style,k->styles.size());
            for(var entry:styles.entrySet()){Style s=entry.getKey();w.writeEmptyElement("style");attr(w,"id",entry.getValue());
                attr(w,"brush",s.brush());attr(w,"rgb",s.rgb());attr(w,"width",s.width());attr(w,"translucent",s.translucent());}
            var visitor=new XmlFigureWriter(w,styles);for(Figure f:d.figures())f.accept(visitor);
            w.writeEndElement();w.writeEndDocument();w.flush();zip.closeEntry();
            if(d.background().image()!=null){zip.putNextEntry(new ZipEntry(BG));if(!ImageIO.write(d.background().image(),"png",zip))throw new IOException("背景编码失败");zip.closeEntry();}
        }catch(XMLStreamException|IllegalStateException ex){throw new IOException("工程写出失败",ex);}
    }
    static int integer(Element e,String name){return Integer.parseInt(e.getAttribute(name));}
    static boolean bool(Element e,String name)throws IOException{
        return switch(e.getAttribute(name)){case "true"->true;case "false"->false;default->throw new IOException("无效布尔字段 "+name);};
    }
    public DrawingDocument read(Path file)throws IOException{
        try(var zip=new ZipFile(file.toFile())){
            var entry=zip.getEntry(XML);if(entry==null)throw new IOException("缺少 document.xml");
            var factory=DocumentBuilderFactory.newInstance();factory.setFeature("http://apache.org/xml/features/disallow-doctype-decl",true);
            Document xml;try(var in=zip.getInputStream(entry)){xml=factory.newDocumentBuilder().parse(in);}
            Element root=xml.getDocumentElement();
            if(!root.getTagName().equals("drawing")||!"1".equals(root.getAttribute("version")))throw new IOException("不支持的工程版本");
            int width=integer(root,"width"),height=integer(root,"height");
            if(width<=0||height<=0||(long)width*height>32000000)throw new IOException("无效画布尺寸");
            var d=new DrawingDocument(width,height);var imageEntry=zip.getEntry(BG);java.awt.image.BufferedImage image=null;
            if(bool(root,"image")){
                if(imageEntry==null)throw new IOException("缺少背景资源");
                try(var in=zip.getInputStream(imageEntry)){image=ImageIO.read(in);}if(image==null)throw new IOException("无效背景图片");
            }
            Background.Layout layout=switch(root.getAttribute("layout")){
                case "contain"->new Background.ContainLayout();case "stretch"->new Background.StretchLayout();default->throw new IOException("未知背景布局");};
            d.background(new Background(integer(root,"background"),image,layout));
            Map<Integer,Style> styles=new HashMap<>();var pool=new Style.StylePool();
            for(Node node=root.getFirstChild();node!=null;node=node.getNextSibling()){
                if(!(node instanceof Element e))continue;
                if(e.getTagName().equals("style")){
                    Style s=new Style(e.getAttribute("brush"),integer(e,"rgb"),integer(e,"width"),bool(e,"translucent"));
                    if(styles.put(integer(e,"id"),pool.intern(s))!=null)throw new IOException("重复样式编号");continue;
                }
                if(!e.getTagName().equals("figure"))throw new IOException("未知工程元素");
                var points=new ArrayList<Pt>();
                for(Node child=e.getFirstChild();child!=null;child=child.getNextSibling())if(child instanceof Element p){
                    if(!p.getTagName().equals("p"))throw new IOException("未知坐标元素");points.add(new Pt(integer(p,"x"),integer(p,"y")));
                }
                String type=e.getAttribute("type");if(!type.equals("free")&&points.size()!=2)throw new IOException("几何端点数量错误");
                Style style=styles.get(integer(e,"style"));if(style==null)throw new IOException("缺少画笔样式");
                long seed=Long.parseLong(e.getAttribute("seed"));
                d.add(switch(type){case "line"->new Line(points,style,seed);case "rect"->new Rect(points,style,seed);
                    case "oval"->new Oval(points,style,seed);case "free"->new Free(points,style,seed);default->throw new IOException("未知图元");});
            }
            return d;
        }catch(IOException e){throw e;}catch(Exception e){throw new IOException("工程数据无效："+e.getMessage(),e);}
    }
}
