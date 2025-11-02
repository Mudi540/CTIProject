package models;

public class Task {
    private long id;
    private String title;
    private String assignee;
    private int status;

    public Task(long id, String title, String assignee, int status) {
        this.id = id;
        this.title = title;
        this.assignee = assignee;
        this.status = status;
    }

    public long getId() { return id; }
    public String getTitle() { return title; }
    public String getAssignee() { return assignee; }
    public int getStatus() { return status; }
}
