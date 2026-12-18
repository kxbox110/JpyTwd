import java.awt.*;
import java.awt.geom.Ellipse2D;
import java.awt.geom.RoundRectangle2D;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

public class MakeIcon {
    public static void main(String[] a) throws Exception {
        String out = a[0];
        int[][] sizes = {{48, 0}, {72, 0}, {96, 0}, {144, 0}, {192, 0}};
        String[] dirs = {"mipmap-mdpi", "mipmap-hdpi", "mipmap-xhdpi", "mipmap-xxhdpi", "mipmap-xxxhdpi"};
        for (int i = 0; i < sizes.length; i++) {
            int s = sizes[i][0];
            BufferedImage img = new BufferedImage(s, s, BufferedImage.TYPE_INT_ARGB);
            Graphics2D g = img.createGraphics();
            g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
            g.setRenderingHint(RenderingHints.KEY_STROKE_CONTROL, RenderingHints.VALUE_STROKE_PURE);
            g.setPaint(new GradientPaint(0, 0, new Color(0x2563EB), s, s, new Color(0x0F766E)));
            g.fill(new RoundRectangle2D.Float(0, 0, s, s, s * 0.22f, s * 0.22f));
            // 上半部：日本國旗（比例 3:2）
            float fw = s * 0.60f, fh = fw * 2f / 3f;
            drawJapanFlag(g, (s - fw) / 2f, s * 0.27f - fh / 2f, fw, fh);
            // 下半部：NT$
            g.setColor(Color.WHITE);
            g.setFont(new Font("Dialog", Font.BOLD, (int) (s * 0.30)));
            drawCentered(g, "NT$", s, (int) (s * 0.82));
            g.setStroke(new BasicStroke(s * 0.025f));
            g.drawLine((int) (s * 0.2), (int) (s * 0.52), (int) (s * 0.8), (int) (s * 0.52));
            g.dispose();
            File d = new File(out, dirs[i]);
            d.mkdirs();
            ImageIO.write(img, "png", new File(d, "ic_launcher.png"));
        }
    }

    static void drawCentered(Graphics2D g, String t, int w, int baseline) {
        FontMetrics fm = g.getFontMetrics();
        g.drawString(t, (w - fm.stringWidth(t)) / 2, baseline);
    }

    /** 日本國旗：白底、紅色圓形置中（直徑為旗高的 3/5）。與 App 內 FlagView 畫法相同。 */
    static void drawJapanFlag(Graphics2D g0, float x, float y, float w, float h) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        float rad = h * 0.14f;
        g.setColor(Color.WHITE);
        g.fill(new RoundRectangle2D.Float(0, 0, w, h, rad * 2, rad * 2));
        float r = h * 0.3f;
        g.setColor(new Color(0xBC002D));
        g.fill(new Ellipse2D.Float(w / 2f - r, h / 2f - r, 2 * r, 2 * r));
        g.dispose();
    }
}
