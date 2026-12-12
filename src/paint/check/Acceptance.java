package paint.check;
/** Run with assertions enabled using build.ps1 -Test. */
public final class Acceptance {
    public static void main(String[] args)throws Exception{
        if(!Acceptance.class.desiredAssertionStatus())throw new IllegalStateException("请使用 -ea 启动验收");
        DrawingCheck.main(args);HistoryCheck.main(args);FileCheck.main(new String[0]);
        paint.ui.CanvasCheck.main(args);paint.ui.SessionCheck.main(args);
        paint.ui.MenuCheck.main(args);
        System.out.println("All project checks passed.");
    }
}
