/* Darkroom - GPL-2.0-or-later. */
package org.darkroom.desktop;

import java.io.ByteArrayInputStream;
import java.nio.charset.StandardCharsets;
import java.util.Arrays;
import java.util.Random;
import org.darkroom.DevelopSettings;
import org.darkroom.FilmLook;
import org.darkroom.FilmStock;

final class FilmEngineTest {
    static void run() throws Exception {
        int[] widths = {1, 17, 127, 1025, 2049, 6016, 201};
        int[] heights = {19, 33, 65, 41, 21, 17, 37};
        long[] hashes = {6484660853418064887L, -1748242679484418344L, -8907659493763297730L,
            -5103854565332090245L, -5330072470742534220L, 5787945027380182196L, -1769724592643531954L};
        for (int scenario = 0; scenario < widths.length; scenario++) {
            int width = widths[scenario], height = heights[scenario];
            Random random = new Random(100 + scenario);
            int[] input = new int[width * height], output = new int[input.length];
            for (int i = 0; i < input.length; i++) input[i] = random.nextInt() | 0xff000000;
            FilmStock stock = new FilmStock("test", "Test", "");
            stock.grainSize = scenario % 4 + 1;
            stock.grainColor = scenario % 2 == 0 ? 0.65 : 0;
            stock.bw = scenario == 5;
            DevelopSettings settings = new DevelopSettings();
            settings.grain = scenario == 6 ? 0 : 80;
            settings.detail = scenario == 2 ? 30 : scenario == 3 ? 75 : 50;
            settings.halation = scenario == 4 ? 50 : 0;
            FilmLook look = new FilmLook(stock, settings, 73, width, height);
            if (settings.halation > 0) {
                int[] glow = new int[48];
                for (int i = 0; i < glow.length; i++) glow[i] = random.nextInt() | 0xff000000;
                look.setGlow(glow, 8, 6);
            }
            look.process(input, width, height, 0, height, output, 0);
            long hash = 1;
            for (int pixel : output) hash = hash * 31 + pixel;
            if (hash != hashes[scenario]) throw new AssertionError("camera engine regression: " + scenario);
        }
        String properties = "name=Custom\nmixRG=0.3\nsatShadow=-0.5\ngrainColor=0.6\n"
            + "grainFloor=0.3\nhalationRadius=0.04\nhalationR=0.7\n";
        FilmStock stock = FilmStock.read("custom.film",
            new ByteArrayInputStream(properties.getBytes(StandardCharsets.US_ASCII)), false);
        if (stock.mixRG != 0.3 || stock.satShadow != -0.5 || stock.grainColor != 0.6
                || stock.grainFloor != 0.3 || stock.halationRadius != 0.04 || stock.halationR != 0.7)
            throw new AssertionError("extended film parameters not parsed");
        int[] source = {0xff2060a0}, neutral = new int[1], mixed = new int[1];
        DevelopSettings settings = new DevelopSettings();
        settings.grain = 0; settings.halation = 0;
        new FilmLook(new FilmStock("base", "Base", ""), settings, 1, 1, 1).process(source, 1, 1, 0, 1, neutral, 0);
        new FilmLook(stock, settings, 1, 1, 1).process(source, 1, 1, 0, 1, mixed, 0);
        if (Arrays.equals(neutral, mixed)) throw new AssertionError("extended film parameters do not affect output");
    }
}
