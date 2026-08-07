package com.example.localdocs;

@kotlin.Metadata(mv = {1, 9, 0}, k = 2, xi = 48, d1 = {"\u0000F\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\t\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0004\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010\u000b\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\u001a-\u0010\u0000\u001a\u00020\u00012\u0006\u0010\u0002\u001a\u00020\u00032\b\u0010\u0004\u001a\u0004\u0018\u00010\u00052\f\u0010\u0006\u001a\b\u0012\u0004\u0012\u00020\u00010\u0007H\u0007\u00a2\u0006\u0002\u0010\b\u001a\b\u0010\t\u001a\u00020\u0001H\u0003\u001a8\u0010\n\u001a\u00020\u00012\u0006\u0010\u000b\u001a\u00020\f2\u0006\u0010\r\u001a\u00020\u000e2\u0006\u0010\u000f\u001a\u00020\u00102\b\b\u0002\u0010\u0011\u001a\u00020\u00102\f\u0010\u0012\u001a\b\u0012\u0004\u0012\u00020\u00010\u0007H\u0003\u001a\u0010\u0010\u0013\u001a\u00020\u00142\u0006\u0010\u0015\u001a\u00020\u000eH\u0002\u001a\u0015\u0010\u0016\u001a\u00020\u00172\u0006\u0010\u0018\u001a\u00020\u0019H\u0002\u00a2\u0006\u0002\u0010\u001a\u00a8\u0006\u001b"}, d2 = {"ComposeDocumentScreen", "", "viewModel", "Lcom/example/localdocs/FileViewModel;", "editId", "", "onDone", "Lkotlin/Function0;", "(Lcom/example/localdocs/FileViewModel;Ljava/lang/Long;Lkotlin/jvm/functions/Function0;)V", "ToolbarDivider", "ToolbarToggleButton", "icon", "Landroidx/compose/ui/graphics/vector/ImageVector;", "contentDescription", "", "active", "", "enabled", "onClick", "buildPreviewAnnotatedString", "Landroidx/compose/ui/text/AnnotatedString;", "markdown", "textAlignFor", "Landroidx/compose/ui/text/style/TextAlign;", "alignment", "Lcom/example/localdocs/data/LineAlignment;", "(Lcom/example/localdocs/data/LineAlignment;)I", "app_debug"})
public final class ComposeDocumentScreenKt {
    
    @kotlin.OptIn(markerClass = {androidx.compose.material3.ExperimentalMaterial3Api.class})
    @androidx.compose.runtime.Composable()
    public static final void ComposeDocumentScreen(@org.jetbrains.annotations.NotNull()
    com.example.localdocs.FileViewModel viewModel, @org.jetbrains.annotations.Nullable()
    java.lang.Long editId, @org.jetbrains.annotations.NotNull()
    kotlin.jvm.functions.Function0<kotlin.Unit> onDone) {
    }
    
    /**
     * A small icon button that visually lights up when [active] is true, for toolbar toggle state.
     */
    @androidx.compose.runtime.Composable()
    private static final void ToolbarToggleButton(androidx.compose.ui.graphics.vector.ImageVector icon, java.lang.String contentDescription, boolean active, boolean enabled, kotlin.jvm.functions.Function0<kotlin.Unit> onClick) {
    }
    
    /**
     * A thin vertical separator between toolbar button groups.
     */
    @androidx.compose.runtime.Composable()
    private static final void ToolbarDivider() {
    }
    
    private static final int textAlignFor(com.example.localdocs.data.LineAlignment alignment) {
        return 0;
    }
    
    /**
     * Renders the lightweight markdown into a styled AnnotatedString for the preview.
     */
    private static final androidx.compose.ui.text.AnnotatedString buildPreviewAnnotatedString(java.lang.String markdown) {
        return null;
    }
}