import java.awt.Color;
import java.awt.Font;
import java.awt.Graphics2D;
import java.awt.image.BufferedImage;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.TreeSet;
import javax.imageio.ImageIO;

/**
 * Hosted framebuffer inspection. Retain the two original resolutions, mark missing
 * pairs and attach source receipts. A comparison never grants visual acceptance.
 */
class FrameReview {
    static final Path ROOT = Path.of("build/atm-review");
    static final Path REPORT = ROOT.resolve("report");

    public static void main(String[] args) throws IOException {
        var files = new TreeSet<String>();
        for (var group : new String[] {"native", "desktop"}) {
            try (var stream = Files.list(ROOT.resolve(group))) {
                stream.map(path -> path.getFileName().toString())
                        .filter(name -> name.endsWith(".png")).forEach(files::add);
            }
        }
        var notes = new StringBuilder("frame,observation\n");
        var sheet = new Sheet();
        int count = 0;
        for (var file : files) {
            Path left = ROOT.resolve("native").resolve(file);
            Path right = ROOT.resolve("desktop").resolve(file);
            var label = file.substring(0, file.length() - 4);
            if (!Files.isRegularFile(left) || !Files.isRegularFile(right)) {
                notes.append(label).append(Files.isRegularFile(left) ? ",original only\n" : ",desktop only\n");
                continue;
            }
            var a = ImageIO.read(left.toFile());
            var b = ImageIO.read(right.toFile());
            if (a == null || b == null || a.getWidth() != b.getWidth() || a.getHeight() != b.getHeight())
                throw new IOException("Incomparable captures for " + label);
            var observation = "paired";
            if (label.startsWith("energy-") && !label.startsWith("energy-control-")
                    && a.getWidth() == 1280 && a.getHeight() == 900) {
                observation = compareMachine(label, a, b);
            }
            notes.append(label).append(',').append(observation).append('\n');
            sheet.add(label + "    " + observation, a, b, label.startsWith("energy-"));
            count++;
        }
        if (count == 0) throw new IOException("No corresponding frames");
        sheet.flush();
        Files.writeString(REPORT.resolve("frames.csv"), notes.toString());
        System.out.println("Paired " + count + " frames out of " + files.size() + " unique names");
    }

    // Upstream EP 3.0.13 uses a 176-wide frame and an 84-high player region.
    // At scale 2 compare the middle 162 pixels of the original artwork (excluding
    // bevel, header, side controls and player area) under a rigid translation.
    // Report differences, including animation or hover, without assuming a cause.
    static String compareMachine(String label, BufferedImage a, BufferedImage b) {
        int height = switch (label) {
            case "energy-auto_crafter" -> 206;
            case "energy-advanced_auto_crafter" -> 224;
            case "energy-elite_auto_crafter" -> 242;
            case "energy-assembling_machine" -> 170;
            default -> 166;
        };
        int w = 324, h = (height - 112) * 2, x = 478, top = 450 - height + 32;
        int best = w * h + 1, dx = 0, dy = 0;
        var art = a.getRGB(x, top, w, h, null, 0, w);
        var screen = b.getRGB(0, 0, b.getWidth(), b.getHeight(), null, 0, b.getWidth());
        for (int y = 40; y <= 450; y += 2) {
            for (int offset = -24; offset <= 24; offset += 2) {
                int diff = 0;
                for (int j = 0; j < h && diff < best; j++) {
                    int pos = (y + j) * b.getWidth() + x + offset;
                    for (int i = 0; i < w; i++)
                        if (screen[pos + i] != art[j * w + i]) diff++;
                }
                if (diff < best) {
                    best = diff;
                    dx = offset;
                    dy = y - top;
                }
            }
        }
        return best + " of " + (w * h) + " body pixels differ at shift (" + dx + " " + dy + ")";
    }

    static final class Sheet {
        BufferedImage page;
        Graphics2D canvas;
        int used, number;

        void add(String text, BufferedImage a, BufferedImage b, boolean machine) throws IOException {
            // Contact sheets only focus the machine area. The source jobs retain
            // the full HUD, player inventory and any remote tooltips.
            boolean focus = machine && a.getWidth() == 1280 && a.getHeight() == 900;
            int x = focus ? 380 : 0;
            int y = focus ? 100 : 0;
            int w = a.getWidth() - x * 2;
            int h = focus ? 470 : a.getHeight();
            int row = h + 30;
            if (page != null && (page.getWidth() != w * 2 || used + row > page.getHeight())) flush();
            if (page == null) {
                page = new BufferedImage(w * 2, row * Math.max(1, 2600 / row), BufferedImage.TYPE_INT_RGB);
                canvas = page.createGraphics();
                canvas.setFont(new Font(Font.MONOSPACED, Font.PLAIN, 15));
                canvas.setColor(Color.WHITE);
            }
            canvas.drawString("Original  |  SIU    " + text, 10, used + 21);
            canvas.drawImage(a.getSubimage(x, y, w, h), 0, used + 30, null);
            canvas.drawImage(b.getSubimage(x, y, w, h), w, used + 30, null);
            used += row;
        }

        void flush() throws IOException {
            if (page == null) return;
            canvas.dispose();
            ImageIO.write(page.getSubimage(0, 0, page.getWidth(), used), "png",
                    REPORT.resolve("pairs-%03d.png".formatted(++number)).toFile());
            page = null;
            used = 0;
        }
    }
}
