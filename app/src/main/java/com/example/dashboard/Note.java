package com.example.dashboard;

public class Note {
    private String id;
    private String title;
    private String tag;
    private String body;

    public Note(String id, String title, String tag, String body) {
        this.id = id;
        this.title = title;
        this.tag = tag;
        this.body = body;
    }

    public String getId() { return id; }
    public String getTitle() { return title; }
    public String getTag() { return tag; }
    public String getBody() { return body; }
}


