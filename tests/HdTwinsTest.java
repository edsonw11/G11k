package com.g11k.corrida.game;

import com.g11k.corrida.testkit.Check;
import java.awt.image.BufferedImage;
import java.io.File;
import java.io.IOException;
import javax.imageio.ImageIO;

/** The 32 bit rule: every sprite has a twin exactly 2x its size (name_hd.png) and the font has its 4x atlas (font_x4.png). */
public class HdTwinsTest {
    public static void main(String[] args) throws IOException {
        Check c = new Check("HdTwinsTest");
        File dir = new File("android/app/src/main/res/drawable-nodpi");
        File[] files = dir.listFiles();
        c.ok(files != null && files.length > 0, "the sprite folder is found");
        int sprites = 0;
        if (files != null) {
            java.util.Arrays.sort(files);
            for (File f : files) {
                String n = f.getName();
                if (!n.endsWith(".png") || n.endsWith("_hd.png") || n.equals("font_x4.png")) continue;
                sprites++;
                File twin = new File(dir, n.replace(".png", "_hd.png"));
                boolean ok = twin.isFile();
                if (ok) {
                    BufferedImage a = ImageIO.read(f), b = ImageIO.read(twin);
                    ok = b.getWidth() == a.getWidth() * 2 && b.getHeight() == a.getHeight() * 2;
                }
                c.ok(ok, "sprite " + n + " has a 2x twin");
            }
            BufferedImage font = ImageIO.read(new File(dir, "font.png")), x4 = ImageIO.read(new File(dir, "font_x4.png"));
            c.ok(x4.getWidth() == font.getWidth() * 4 && x4.getHeight() == font.getHeight() * 4, "font_x4.png is the font at 4x");
        }
        c.ok(sprites > 100, "the sprites were counted: " + sprites);
        c.finish();
    }
}
