package com.example.localdocs.data;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u00002\n\u0000\n\u0002\u0010\u000e\n\u0002\b\u0004\n\u0002\u0010\u000b\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010 \n\u0002\u0018\u0002\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\b\n\u0002\b\u0003\u001a\u000e\u0010\u0003\u001a\u00020\u00012\u0006\u0010\u0004\u001a\u00020\u0001\u001a\u0016\u0010\u0005\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00012\u0006\u0010\b\u001a\u00020\u0001\u001a\u000e\u0010\t\u001a\u00020\u00062\u0006\u0010\u0004\u001a\u00020\u0001\u001a\u0016\u0010\n\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00012\u0006\u0010\b\u001a\u00020\u0001\u001a\u000e\u0010\u000b\u001a\u00020\f2\u0006\u0010\u0004\u001a\u00020\u0001\u001a\u0014\u0010\r\u001a\b\u0012\u0004\u0012\u00020\u000f0\u000e2\u0006\u0010\u0004\u001a\u00020\u0001\u001a\u0016\u0010\u0010\u001a\u00020\u00062\u0006\u0010\u0007\u001a\u00020\u00012\u0006\u0010\b\u001a\u00020\u0001\u001a\u000e\u0010\u0011\u001a\u00020\u00012\u0006\u0010\u0004\u001a\u00020\u0001\u001a\u0016\u0010\u0012\u001a\u00020\u00132\u0006\u0010\u0004\u001a\u00020\u00012\u0006\u0010\u0014\u001a\u00020\u0015\u001a\u0016\u0010\u0016\u001a\u00020\u00012\u0006\u0010\u0004\u001a\u00020\u00012\u0006\u0010\u0017\u001a\u00020\f\"\u000e\u0010\u0000\u001a\u00020\u0001X\u0082T\u00a2\u0006\u0002\n\u0000\"\u000e\u0010\u0002\u001a\u00020\u0001X\u0082T\u00a2\u0006\u0002\n\u0000\u00a8\u0006\u0018"}, d2 = {"ALIGN_CENTER_MARKER", "", "ALIGN_RIGHT_MARKER", "bulletLineContent", "line", "endsWithExactMarker", "", "text", "marker", "isBulletLine", "isExactlyWrapped", "lineAlignment", "Lcom/example/localdocs/data/LineAlignment;", "parseLineToWords", "", "Lcom/example/localdocs/data/StyledWord;", "startsWithExactMarker", "stripAlignmentMarker", "styleStateBeforeIndex", "Lcom/example/localdocs/data/StyleState;", "index", "", "withAlignmentMarker", "alignment", "app_debug"})
public final class MarkdownLiteKt {
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ALIGN_CENTER_MARKER = "[c]";
    @org.jetbrains.annotations.NotNull()
    private static final java.lang.String ALIGN_RIGHT_MARKER = "[r]";
    
    public static final boolean isBulletLine(@org.jetbrains.annotations.NotNull()
    java.lang.String line) {
        return false;
    }
    
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String bulletLineContent(@org.jetbrains.annotations.NotNull()
    java.lang.String line) {
        return null;
    }
    
    /**
     * Reads the alignment marker (if any) at the start of [line].
     */
    @org.jetbrains.annotations.NotNull()
    public static final com.example.localdocs.data.LineAlignment lineAlignment(@org.jetbrains.annotations.NotNull()
    java.lang.String line) {
        return null;
    }
    
    /**
     * Returns [line] with any leading alignment marker removed.
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String stripAlignmentMarker(@org.jetbrains.annotations.NotNull()
    java.lang.String line) {
        return null;
    }
    
    /**
     * Returns [line] re-marked with [alignment] (replacing any marker it already had).
     */
    @org.jetbrains.annotations.NotNull()
    public static final java.lang.String withAlignmentMarker(@org.jetbrains.annotations.NotNull()
    java.lang.String line, @org.jetbrains.annotations.NotNull()
    com.example.localdocs.data.LineAlignment alignment) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public static final java.util.List<com.example.localdocs.data.StyledWord> parseLineToWords(@org.jetbrains.annotations.NotNull()
    java.lang.String line) {
        return null;
    }
    
    /**
     * Replays the exact same toggle rules as [parseLineToWords], but only up to
     * [index] within [line], to report which inline styles would apply to text
     * typed right there. Lets the toolbar reflect the true state at the cursor
     * even with nothing selected, instead of always showing "off".
     */
    @org.jetbrains.annotations.NotNull()
    public static final com.example.localdocs.data.StyleState styleStateBeforeIndex(@org.jetbrains.annotations.NotNull()
    java.lang.String line, int index) {
        return null;
    }
    
    /**
     * Precise marker-boundary checks for the inline style markers ("**", "*",
     * "_"). A naive `text.startsWith("*")` would also match text wrapped in
     * "**" — since "*" is a literal prefix of "**" — which used to make the
     * Bold/Italic buttons cross-trigger on each other's markup. These treat
     * "*" and "**" as distinct so each marker only ever matches its own kind.
     */
    public static final boolean startsWithExactMarker(@org.jetbrains.annotations.NotNull()
    java.lang.String text, @org.jetbrains.annotations.NotNull()
    java.lang.String marker) {
        return false;
    }
    
    public static final boolean endsWithExactMarker(@org.jetbrains.annotations.NotNull()
    java.lang.String text, @org.jetbrains.annotations.NotNull()
    java.lang.String marker) {
        return false;
    }
    
    /**
     * Whether [text] is wrapped in exactly one pair of [marker], front and back, with no cross-match.
     */
    public static final boolean isExactlyWrapped(@org.jetbrains.annotations.NotNull()
    java.lang.String text, @org.jetbrains.annotations.NotNull()
    java.lang.String marker) {
        return false;
    }
}