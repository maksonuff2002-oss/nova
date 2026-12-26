package dev.nova.module;

public enum Category {
    VISUALS("Visuals"), HUD("HUD"), WORLD("World"), MISC("Misc");

    public final String title;

    Category(String title) { this.title = title; }
}
