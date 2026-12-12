package paint.check;
import java.awt.*;
import java.awt.image.BufferedImage;
import java.nio.file.*;
import java.io.*;
import java.util.List;
import java.util.zip.*;
import javax.imageio.ImageIO;
import paint.model.*;
import paint.model.Figure.*;
import paint.io.ArtworkFiles;
public class FileCheck {
    static DrawingDocument sample(){
        var doc=new DrawingDocument(960,640);
        var map=new BufferedImage(840,440,BufferedImage.TYPE_INT_RGB);Graphics2D g=map.createGraphics();
        try{
            g.setColor(new Color(0xeaf0e8));g.fillRect(0,0,840,440);
            g.setColor(new Color(0xb9d6b6));g.fillOval(48,90,340,230);g.fillOval(550,20,220,160);
            g.setColor(new Color(0x96c4da));g.setStroke(new BasicStroke(38,1,1));
            g.drawPolyline(new int[]{120,260,355,540,650},new int[]{-5,110,285,370,450},5);
            g.setColor(new Color(0xfdf8e6));g.setStroke(new BasicStroke(18,1,1));g.drawLine(30,340,810,130);
            g.setColor(new Color(0x334e50));g.setFont(new Font("Dialog",Font.BOLD,23));g.drawString("河岸观察记录",32,44);
            g.setFont(new Font("Dialog",0,16));g.drawString("观测点 A",360,234);g.drawString("上游",210,80);
        }finally{g.dispose();}
        doc.background(new Background(0xfff9f7f1,map,new Background.ContainLayout()));
        doc.add(new Oval(List.of(new Pt(350,298),new Pt(517,370)),new Style("铅笔",0xff9f4234,5,false),18));
        doc.add(new Free(List.of(new Pt(534,310),new Pt(561,302),new Pt(552,330),new Pt(588,292)),new Style("毛笔",0xff273a56,12,false),20));
        doc.add(new Line(List.of(new Pt(202,470),new Pt(350,367)),new Style("蜡笔",0xffbc6336,13,false),21));
        doc.add(new Rect(List.of(new Pt(184,454),new Pt(230,489)),new Style("铅笔",0xff34776a,6,true),22));return doc;
    }
    public static void main(String[] args)throws Exception{
        Path tmp=Files.createTempDirectory("paint-verification-"), source=tmp.resolve("example.brushdoc");
        var files=new ArtworkFiles();var original=sample();files.save(source,original);
        Path moved=Files.move(source,tmp.resolve("移动的工程.brushdoc"));var loaded=files.open(moved);
        assert loaded.width==original.width && loaded.height==original.height && loaded.figures().size()==4;
        for(int i=0;i<4;i++){Figure a=original.figures().get(i),b=loaded.figures().get(i);
            assert a.getClass()==b.getClass() && a.seed==b.seed && a.style.equals(b.style)&&a.points.equals(b.points);}
        for(String fmt:new String[]{"png","jpg","bmp"}){
            Path path=tmp.resolve("image."+fmt);files.export(path,fmt,loaded);BufferedImage img=ImageIO.read(path.toFile());
            assert img.getWidth()==960&&img.getHeight()==640;
        }
        Path first=tmp.resolve("first.png");files.export(first,"png",original);
        assert java.util.Arrays.equals(Files.readAllBytes(first),Files.readAllBytes(tmp.resolve("image.png")));
        Path invalid=tmp.resolve("bad.brushdoc");Files.writeString(invalid,"bad data");reject(files,invalid);
        try(var z=new ZipOutputStream(Files.newOutputStream(invalid))){z.putNextEntry(new ZipEntry("document.xml"));z.write("<drawing version='9'/>".getBytes());z.closeEntry();}
        reject(files,invalid);
        loaded.add(original.figures().get(0));files.save(moved,loaded);assert files.open(moved).figures().size()==5;
        if(args.length>0){
            Path samples=Path.of(args[0],"examples");Files.createDirectories(samples);files.save(samples.resolve("河岸标注.brushdoc"),original);
            for(String fmt:new String[]{"jpg","bmp","png"})files.export(samples.resolve("河岸标注."+fmt),fmt,original);
        }
        System.out.println("T06-T08 moved project, all figures, roundtrip pixels, codecs, invalid files passed");
    }
    static void reject(ArtworkFiles files,Path p)throws Exception{
        try{files.open(p);throw new AssertionError("unexpected successful open");}catch(IOException expected){assert !expected.getMessage().isBlank();}
    }
}
