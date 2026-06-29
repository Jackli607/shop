package com.nancy.pojo;

public class Menu {
    private Integer id;
    private String text;
    private String url;
    private String icon;
    private Integer parentId;
    private Integer button;
    private String perms;

    public Integer getId() { return id; }
    public void setId(Integer id) { this.id = id; }
    public String getText() { return text; }
    public void setText(String text) { this.text = text == null ? null : text.trim(); }
    public String getUrl() { return url; }
    public void setUrl(String url) { this.url = url == null ? null : url.trim(); }
    public String getIcon() { return icon; }
    public void setIcon(String icon) { this.icon = icon == null ? null : icon.trim(); }
    public Integer getParentId() { return parentId; }
    public void setParentId(Integer parentId) { this.parentId = parentId; }
    public Integer getButton() { return button; }
    public void setButton(Integer button) { this.button = button; }
    public String getPerms() { return perms; }
    public void setPerms(String perms) { this.perms = perms == null ? null : perms.trim(); }
}
