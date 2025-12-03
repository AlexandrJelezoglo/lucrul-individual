package model;

public enum FileType {
    IMAGE("Images", new String[]{".png", ".jpg", ".jpeg", ".gif", ".bmp", ".webp"}),
    BINARY("Binaries", new String[]{".exe", ".dll", ".so", ".bin", ".dat"}),
    SOURCE("Source Code", new String[]{".java", ".py", ".c", ".cpp", ".js", ".html", ".css"}),
    DOCUMENT("Documents", new String[]{".pdf", ".doc", ".docx", ".txt", ".md"}),
    ARCHIVE("Archives", new String[]{".zip", ".tar", ".gz", ".rar", ".7z"}),
    OTHER("Other", new String[]{});

    private final String displayName;
    private final String[] extensions;

    FileType(String displayName, String[] extensions) {
        this.displayName = displayName;
        this.extensions = extensions;
    }

    public String getDisplayName() { return displayName; }
    public String[] getExtensions() { return extensions; }

    public static FileType fromFilename(String filename) {
        String lower = filename.toLowerCase();
        for (FileType type : values()) {
            for (String ext : type.extensions) {
                if (lower.endsWith(ext)) return type;
            }
        }
        return OTHER;
    }
}
