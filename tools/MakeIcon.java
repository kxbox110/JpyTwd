import java.awt.*;
import java.awt.geom.Arc2D;
import java.awt.geom.Ellipse2D;
import java.awt.geom.Rectangle2D;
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
            // 上半部：韓國國旗（比例 3:2）
            float fw = s * 0.60f, fh = fw * 2f / 3f;
            drawKoreaFlag(g, (s - fw) / 2f, s * 0.27f - fh / 2f, fw, fh);
            // 下半部：NT$（不變）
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

    /** 韓國國旗：白底、太極(紅上藍下，轉向左上)、四角的卦。與 App 內 FlagView 畫法相同。 */
    static void drawKoreaFlag(Graphics2D g0, float x, float y, float w, float h) {
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(x, y);
        float rad = h * 0.14f;
        RoundRectangle2D.Float shape = new RoundRectangle2D.Float(0, 0, w, h, rad * 2, rad * 2);
        g.setColor(Color.WHITE);
        g.fill(shape);
        g.clip(shape);

        float cx = w / 2f, cy = h / 2f, r = h / 4f;
        Graphics2D t = (Graphics2D) g.create();
        t.rotate(Math.toRadians(-56.3), cx, cy);
        t.setColor(new Color(0xCD2E3A));
        t.fill(new Arc2D.Float(cx - r, cy - r, 2 * r, 2 * r, 0, 180, Arc2D.PIE));
        t.setColor(new Color(0x0047A0));
        t.fill(new Arc2D.Float(cx - r, cy - r, 2 * r, 2 * r, 180, 180, Arc2D.PIE));
        t.setColor(new Color(0xCD2E3A));
        t.fill(new Ellipse2D.Float(cx - r, cy - r / 2f, r, r));
        t.setColor(new Color(0x0047A0));
        t.fill(new Ellipse2D.Float(cx, cy - r / 2f, r, r));
        t.dispose();

        float u = h / 2f;
        g.setColor(Color.BLACK);
        trigram(g, cx, cy, -w, -h, u, new boolean[]{false, false, false}); // 乾
        trigram(g, cx, cy, w, -h, u, new boolean[]{true, false, true});    // 坎
        trigram(g, cx, cy, -w, h, u, new boolean[]{false, true, false});   // 離
        trigram(g, cx, cy, w, h, u, new boolean[]{true, true, true});      // 坤
        g.dispose();
    }

    static void trigram(Graphics2D g0, float cx, float cy, float dx, float dy, float u, boolean[] broken) {
        float len = 0.6f * u, th = 0.1f * u, gap = 0.055f * u, dist = 1.1f * u;
        double norm = Math.sqrt(dx * dx + dy * dy);
        float ux = (float) (dx / norm), uy = (float) (dy / norm);
        Graphics2D g = (Graphics2D) g0.create();
        g.translate(cx + ux * dist, cy + uy * dist);
        g.rotate(Math.atan2(-ux, uy));
        float mid = len * 0.22f;
        for (int k = 0; k < 3; k++) {
            float yy = (k - 1) * (th + gap);
            if (broken[k]) {
                g.fill(new Rectangle2D.Float(-len / 2f, yy - th / 2f, len / 2f - mid / 2f, th));
                g.fill(new Rectangle2D.Float(mid / 2f, yy - th / 2f, len / 2f - mid / 2f, th));
            } else {
                g.fill(new Rectangle2D.Float(-len / 2f, yy - th / 2f, len, th));
            }
        }
        g.dispose();
    }
}
