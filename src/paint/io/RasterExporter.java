package paint.io;
import java.awt.image.BufferedImage;
import java.io.*;
import java.nio.file.Path;
import javax.imageio.ImageIO;
import paint.render.CanvasRenderer;
import paint.model.DrawingDocument;
public abstract class RasterExporter {
    protected abstract String format();
    protected int type(){return BufferedImage.TYPE_INT_RGB;}
    public final void write(Path target,DrawingDocument doc)throws IOException{
        var image=new BufferedImage(doc.width,doc.height,type());var g=image.createGraphics();
        try{CanvasRenderer.draw(g,doc);}finally{g.dispose();}
        if(!ImageIO.write(image,format(),target.toFile()))throw new IOException("没有可用的图像编码器");
    }
    public static class JpegExporter extends RasterExporter{protected String format(){return "jpg";}}
    public static class BmpExporter extends RasterExporter{protected String format(){return "bmp";}}
    public static class PngExporter extends RasterExporter{
        protected String format(){return "png";}protected int type(){return BufferedImage.TYPE_INT_ARGB;}
    }
}
