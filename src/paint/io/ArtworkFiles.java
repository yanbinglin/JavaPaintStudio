package paint.io;
import java.io.*;
import java.nio.file.*;
import paint.model.DrawingDocument;
public final class ArtworkFiles {
    private final ProjectCodec codec=new ProjectCodec();
    public DrawingDocument open(Path path)throws IOException{return codec.read(path);}
    interface Writer{void write(Path temp)throws IOException;}
    static void replace(Path target,Writer writer)throws IOException{
        Path temp=Files.createTempFile(target.toAbsolutePath().getParent(),".brush-",".tmp");
        try{writer.write(temp);
            try{Files.move(temp,target,StandardCopyOption.ATOMIC_MOVE,StandardCopyOption.REPLACE_EXISTING);}
            catch(AtomicMoveNotSupportedException e){Files.move(temp,target,StandardCopyOption.REPLACE_EXISTING);}
        }finally{Files.deleteIfExists(temp);}
    }
    public void save(Path target,DrawingDocument d)throws IOException{replace(target,p->codec.write(p,d));}
    public void export(Path target,String format,DrawingDocument d)throws IOException{
        RasterExporter exporter=switch(format){case "jpg"->new RasterExporter.JpegExporter();case "bmp"->new RasterExporter.BmpExporter();
            case "png"->new RasterExporter.PngExporter();default->throw new IOException("未知导出格式");};
        replace(target,p->exporter.write(p,d));
    }
}
