package com.example.localdocs.data;

@kotlin.Metadata(mv = {1, 9, 0}, k = 1, xi = 48, d1 = {"\u0000Z\n\u0002\u0018\u0002\n\u0002\u0010\u0000\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0000\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0000\n\u0002\u0010\u0002\n\u0000\n\u0002\u0010\u000e\n\u0000\n\u0002\u0010 \n\u0002\u0010\t\n\u0002\b\u0003\n\u0002\u0018\u0002\n\u0002\b\u0005\n\u0002\u0018\u0002\n\u0002\u0018\u0002\n\u0002\b\u0002\n\u0002\u0018\u0002\n\u0002\b\f\u0018\u00002\u00020\u0001B\r\u0012\u0006\u0010\u0002\u001a\u00020\u0003\u00a2\u0006\u0002\u0010\u0004J$\u0010\u000f\u001a\u00020\u00102\u0006\u0010\u0011\u001a\u00020\u00122\f\u0010\u0013\u001a\b\u0012\u0004\u0012\u00020\u00150\u0014H\u0086@\u00a2\u0006\u0002\u0010\u0016J\u0016\u0010\u0017\u001a\u00020\u00102\u0006\u0010\u0018\u001a\u00020\u0019H\u0086@\u00a2\u0006\u0002\u0010\u001aJ\u0018\u0010\u001b\u001a\u0004\u0018\u00010\u00192\u0006\u0010\u001c\u001a\u00020\u0015H\u0086@\u00a2\u0006\u0002\u0010\u001dJ\u0012\u0010\u001e\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020 0\u00140\u001fJ\u0018\u0010!\u001a\u0004\u0018\u00010\u00192\u0006\u0010\"\u001a\u00020#H\u0086@\u00a2\u0006\u0002\u0010$J\u0012\u0010%\u001a\u0004\u0018\u00010\u00122\u0006\u0010\"\u001a\u00020#H\u0002J \u0010&\u001a\u00020\u00102\u0006\u0010\'\u001a\u00020\u00122\u0006\u0010(\u001a\u00020\u00122\u0006\u0010)\u001a\u00020\bH\u0002J(\u0010*\u001a\u00020\u00192\b\u0010+\u001a\u0004\u0018\u00010\u00152\u0006\u0010\'\u001a\u00020\u00122\u0006\u0010(\u001a\u00020\u0012H\u0086@\u00a2\u0006\u0002\u0010,J\u001a\u0010-\u001a\u000e\u0012\n\u0012\b\u0012\u0004\u0012\u00020\u00190\u00140\u001f2\u0006\u0010.\u001a\u00020\u0012R\u000e\u0010\u0002\u001a\u00020\u0003X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u000e\u0010\u0005\u001a\u00020\u0006X\u0082\u0004\u00a2\u0006\u0002\n\u0000R\u001b\u0010\u0007\u001a\u00020\b8BX\u0082\u0084\u0002\u00a2\u0006\f\n\u0004\b\u000b\u0010\f\u001a\u0004\b\t\u0010\nR\u000e\u0010\r\u001a\u00020\u000eX\u0082\u0004\u00a2\u0006\u0002\n\u0000\u00a8\u0006/"}, d2 = {"Lcom/example/localdocs/data/FileRepository;", "", "context", "Landroid/content/Context;", "(Landroid/content/Context;)V", "dao", "Lcom/example/localdocs/data/FileDao;", "documentsDir", "Ljava/io/File;", "getDocumentsDir", "()Ljava/io/File;", "documentsDir$delegate", "Lkotlin/Lazy;", "groupDao", "Lcom/example/localdocs/data/GroupDao;", "createGroup", "", "name", "", "fileIds", "", "", "(Ljava/lang/String;Ljava/util/List;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "deleteFile", "entity", "Lcom/example/localdocs/data/FileEntity;", "(Lcom/example/localdocs/data/FileEntity;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "getById", "id", "(JLkotlin/coroutines/Continuation;)Ljava/lang/Object;", "groups", "Lkotlinx/coroutines/flow/Flow;", "Lcom/example/localdocs/data/GroupEntity;", "importFile", "uri", "Landroid/net/Uri;", "(Landroid/net/Uri;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "queryDisplayName", "renderTextToPdf", "heading", "body", "destination", "saveTextDocument", "existingId", "(Ljava/lang/Long;Ljava/lang/String;Ljava/lang/String;Lkotlin/coroutines/Continuation;)Ljava/lang/Object;", "search", "query", "app_debug"})
public final class FileRepository {
    @org.jetbrains.annotations.NotNull()
    private final android.content.Context context = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.localdocs.data.FileDao dao = null;
    @org.jetbrains.annotations.NotNull()
    private final com.example.localdocs.data.GroupDao groupDao = null;
    @org.jetbrains.annotations.NotNull()
    private final kotlin.Lazy documentsDir$delegate = null;
    
    public FileRepository(@org.jetbrains.annotations.NotNull()
    android.content.Context context) {
        super();
    }
    
    private final java.io.File getDocumentsDir() {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.localdocs.data.FileEntity>> search(@org.jetbrains.annotations.NotNull()
    java.lang.String query) {
        return null;
    }
    
    @org.jetbrains.annotations.NotNull()
    public final kotlinx.coroutines.flow.Flow<java.util.List<com.example.localdocs.data.GroupEntity>> groups() {
        return null;
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object getById(long id, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.example.localdocs.data.FileEntity> $completion) {
        return null;
    }
    
    /**
     * Copies the content behind [uri] into the app's private storage and
     * records it in the database. Returns the new [FileEntity], or null if
     * the file type isn't supported (only .pdf and plain text are allowed).
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object importFile(@org.jetbrains.annotations.NotNull()
    android.net.Uri uri, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.example.localdocs.data.FileEntity> $completion) {
        return null;
    }
    
    /**
     * Renders [heading]/[body] (with lightweight **bold** / *italic* /
     * _underline_ / "- " bullet / "[c]"·"[r]" line-alignment markup) to a PDF.
     *
     * If [existingId] is null a new document is created. If it points at an
     * existing in-app-written document, that document's PDF is regenerated
     * in place (same database row, same list position) so "Write new
     * document" doubles as an editor for anything created that way.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object saveTextDocument(@org.jetbrains.annotations.Nullable()
    java.lang.Long existingId, @org.jetbrains.annotations.NotNull()
    java.lang.String heading, @org.jetbrains.annotations.NotNull()
    java.lang.String body, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super com.example.localdocs.data.FileEntity> $completion) {
        return null;
    }
    
    private final void renderTextToPdf(java.lang.String heading, java.lang.String body, java.io.File destination) {
    }
    
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object deleteFile(@org.jetbrains.annotations.NotNull()
    com.example.localdocs.data.FileEntity entity, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    /**
     * Creates a new group with [name] and assigns [fileIds] to it.
     */
    @org.jetbrains.annotations.Nullable()
    public final java.lang.Object createGroup(@org.jetbrains.annotations.NotNull()
    java.lang.String name, @org.jetbrains.annotations.NotNull()
    java.util.List<java.lang.Long> fileIds, @org.jetbrains.annotations.NotNull()
    kotlin.coroutines.Continuation<? super kotlin.Unit> $completion) {
        return null;
    }
    
    private final java.lang.String queryDisplayName(android.net.Uri uri) {
        return null;
    }
}