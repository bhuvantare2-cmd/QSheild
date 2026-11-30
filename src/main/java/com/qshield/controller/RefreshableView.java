package com.qshield.controller;

/**
 * Implemented by section controllers that refresh their UI state from SQLite
 * whenever the user navigates to them.
 */
public interface RefreshableView {

    /**
     * Called automatically when the view becomes active in the main shell.
     */
    void onViewActivated();
}
