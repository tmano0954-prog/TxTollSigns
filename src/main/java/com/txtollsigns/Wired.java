package com.txtollsigns;

/** A block that can be plugged into a control box or solar panel with the wire connector. */
public interface Wired {

    /** Position of what this is plugged into, or null. */
    int[] getLink();

    void setLink(int[] link);
}
