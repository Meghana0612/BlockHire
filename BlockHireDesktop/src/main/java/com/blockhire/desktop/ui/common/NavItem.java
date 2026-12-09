package com.blockhire.desktop.ui.common;

/**
 * The 2-arg constructor is unchanged from earlier phases, so every
 * existing NavItem list (StudentDashboardView, CompanyDashboardView,
 * AdminDashboardView) compiles and runs exactly as before. The new
 * 3-arg constructor is purely additive for screens that want an
 * explicit icon glyph instead of Sidebar's label-based auto-lookup.
 */
public class NavItem {
    private final String icon;
    private final String label;
    private final Runnable action;

    public NavItem(String label, Runnable action) {
        this(null, label, action);
    }

    public NavItem(String icon, String label, Runnable action) {
        this.icon = icon;
        this.label = label;
        this.action = action;
    }

    public String getIcon() {
        return icon;
    }

    public String getLabel() {
        return label;
    }

    public Runnable getAction() {
        return action;
    }
}