package paint.model;
import java.util.concurrent.ConcurrentHashMap;
public record Style(String brush, int rgb, int width, boolean translucent) {
    public Style {
        if (!java.util.Set.of("铅笔","毛笔","蜡笔").contains(brush) || width < 1 || width > 64)
            throw new IllegalArgumentException("无效笔形或宽度");
    }
    public static final class StylePool {
        private final ConcurrentHashMap<Style,Style> values = new ConcurrentHashMap<>();
        public Style intern(Style value) { return values.computeIfAbsent(value, key -> key); }
    }
}
