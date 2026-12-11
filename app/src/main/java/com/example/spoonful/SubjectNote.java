package com.example.spoonful;

public class SubjectNote {
    private final int id;
    private final int subjectId;
    private final int userId;
    private final String title;
    private final String content;
    private final String link;
    private final long createdAt;
    private final boolean pinned;
    private final String attachmentUri;
    private final String attachmentName;

    public SubjectNote(int id, int subjectId, int userId, String title,
                       String content, String link, long createdAt, boolean pinned,
                       String attachmentUri, String attachmentName) {
        this.id = id;
        this.subjectId = subjectId;
        this.userId = userId;
        this.title = title;
        this.content = content;
        this.link = link;
        this.createdAt = createdAt;
        this.pinned = pinned;
        this.attachmentUri = attachmentUri;
        this.attachmentName = attachmentName;
    }

    public int getId() { return id; }
    public int getSubjectId() { return subjectId; }
    public int getUserId() { return userId; }
    public String getTitle() { return title; }
    public String getContent() { return content; }
    public String getLink() { return link; }
    public long getCreatedAt() { return createdAt; }
    public boolean isPinned() { return pinned; }
    public String getAttachmentUri() { return attachmentUri; }
    public String getAttachmentName() { return attachmentName; }
}
