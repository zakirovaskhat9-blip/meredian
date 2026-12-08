import java.awt.*;
import java.awt.geom.*;
import java.awt.image.BufferedImage;
import java.io.File;
import javax.imageio.ImageIO;

// Run from the project root: java tools/DrawPanel.java
class DrawPanel {
    public static void main(String[] args) throws Exception {
        int density = 4;
        BufferedImage image = new BufferedImage(384*density, 196*density, BufferedImage.TYPE_INT_ARGB);
        Graphics2D g = image.createGraphics();
        g.scale(density, density);
        g.setRenderingHint(RenderingHints.KEY_ANTIALIASING, RenderingHints.VALUE_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_TEXT_ANTIALIASING, RenderingHints.VALUE_TEXT_ANTIALIAS_ON);
        g.setRenderingHint(RenderingHints.KEY_FRACTIONALMETRICS, RenderingHints.VALUE_FRACTIONALMETRICS_ON);
        for (int i=6; i>0; i--) {
            g.setColor(new Color(0,0,0,7));
            g.fillRoundRect(9-i,10-i,366+2*i,176+2*i,26+i,26+i);
        }
        var card = new RoundRectangle2D.Float(8,6,368,180,22,22);
        g.setPaint(new GradientPaint(10,8,new Color(30,40,47,251),372,182,new Color(17,21,30,250)));
        g.fill(card);
        g.setColor(new Color(168,195,198,62));
        g.setStroke(new BasicStroke(.6f));
        g.draw(card);
        g.setColor(new Color(133,218,197));
        g.setStroke(new BasicStroke(1.1f));
        g.draw(new Ellipse2D.Float(180,46,24,24));
        g.draw(new Ellipse2D.Float(186,46,12,24));
        g.draw(new Line2D.Float(180,58,204,58));
        Font font = new Font("SansSerif",Font.PLAIN,26);
        center(g, font, "Meridian", 105, new Color(236,243,243));
        center(g, font.deriveFont(11f), "Studio", 123, new Color(143,194,184));

        g.dispose();
        String[] hints = {"Close","Закрыть","Cerrar","Fechar","Schließen","Fermer","Chiudi","Zamknij","Kapat","Закрити","Tutup","Đóng","关闭","關閉","閉じる","닫기","बंद करें","إغلاق"};
        BufferedImage atlas = new BufferedImage(1024,64*hints.length,BufferedImage.TYPE_INT_ARGB);
        Graphics2D text = atlas.createGraphics();
        text.scale(4,4);
        text.setRenderingHints(g.getRenderingHints());
        String[] families = {"Segoe UI","Microsoft YaHei","Yu Gothic","Malgun Gothic","Nirmala UI","SansSerif"};
        for (int row=0; row<hints.length; row++) {
            String hint = "Esc  ·  " + hints[row];
            Font face = null;
            for (String family : families) {
                Font candidate = new Font(family,Font.PLAIN,10);
                if (candidate.canDisplayUpTo(hint)<0) { face=candidate; break; }
            }
            if (face==null) throw new IllegalStateException("Missing glyphs for "+hint);
            text.setFont(face); text.setColor(new Color(169,182,193));
            float advance=(float)face.getStringBounds(hint,text.getFontRenderContext()).getWidth();
            text.drawString(hint,(256-advance)/2,16*row+12);
        }
        text.dispose();
        ImageIO.write(atlas,"png",new File("src/main/resources/assets/meridian/textures/gui/hints.png"));
        ImageIO.write(image,"png",new File("src/main/resources/assets/meridian/textures/gui/desk.png"));
    }

    private static void center(Graphics2D g, Font font, String text, float baseline, Color color) {
        g.setColor(color);
        g.setFont(font);
        float width = (float)font.getStringBounds(text,g.getFontRenderContext()).getWidth();
        g.drawString(text,(384-width)/2,baseline);
    }
}

