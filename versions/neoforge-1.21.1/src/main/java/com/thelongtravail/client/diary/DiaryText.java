package com.thelongtravail.client.diary;

import net.minecraft.network.chat.Style;
import net.minecraft.util.FormattedCharSequence;
import net.minecraft.util.FormattedCharSink;

import java.util.ArrayList;
import java.util.List;

public final class DiaryText {
    public interface Unmarked extends FormattedCharSequence {}

    public static FormattedCharSequence lazyUnmarked(FormattedCharSequence text) {
        return (Unmarked)
                sink ->
                        text.accept(
                                (index, style, codePoint) ->
                                        sink.accept(index, style.withInsertion(null), codePoint));
    }

    public static FormattedCharSequence forDraw(FormattedCharSequence text, boolean repeated) {
        return repeated ? prepare(text) : lazyUnmarked(text);
    }

    public static FormattedCharSequence prepare(FormattedCharSequence text) {
        var glyphs = new ArrayList<Glyph>();
        text.accept(
                new FormattedCharSink() {
                    private Style previous, clean;

                    public boolean accept(int index, Style style, int codePoint) {
                        if (style != previous) {
                            previous = style;
                            clean = style.withInsertion(null);
                        }
                        glyphs.add(new Glyph(index, clean, codePoint));
                        return true;
                    }
                });
        return new Prepared(glyphs.toArray(Glyph[]::new));
    }

    public static List<FormattedCharSequence> coloringRuns(FormattedCharSequence text) {
        if (text instanceof Unmarked
                || text.accept(
                        (index, style, codePoint) ->
                                !DiaryFontEffects.isColoring(style.getInsertion())))
            return List.of();

        var runs = new ArrayList<FormattedCharSequence>();
        text.accept(
                new FormattedCharSink() {
                    private ArrayList<Glyph> run;
                    private int previousMaterial;
                    private boolean previousFlavor;

                    public boolean accept(int index, Style style, int codePoint) {
                        String marker = style.getInsertion();
                        int material = DiaryFontEffects.materialForStyle(style);
                        boolean flavor =
                                material == 1 && marker.contains("the_long_travail:prose:flavor:");
                        if (run == null
                                || material != previousMaterial
                                || flavor != previousFlavor) {
                            run = new ArrayList<>();
                            var glyphs = run;
                            runs.add(sink -> acceptGlyphs(glyphs, sink));
                            previousMaterial = material;
                            previousFlavor = flavor;
                        }
                        run.add(new Glyph(index, style, codePoint));
                        return true;
                    }
                });
        return runs;
    }

    private static boolean acceptGlyphs(List<Glyph> glyphs, FormattedCharSink sink) {
        for (Glyph glyph : glyphs)
            if (!sink.accept(glyph.index(), glyph.style(), glyph.codePoint())) return false;
        return true;
    }

    private record Glyph(int index, Style style, int codePoint) {}

    private record Prepared(Glyph[] glyphs) implements Unmarked {
        public boolean accept(FormattedCharSink sink) {
            for (Glyph glyph : glyphs)
                if (!sink.accept(glyph.index(), glyph.style(), glyph.codePoint())) return false;
            return true;
        }
    }

    private DiaryText() {}
}
