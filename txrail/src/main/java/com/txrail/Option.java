package com.txrail;

/** One button in a settings menu: shows the current choice and steps to the next. */
public abstract class Option {

    public abstract String label();

    public abstract void next();

    static String onOff(boolean value) {
        return value ? "on" : "off";
    }
}
