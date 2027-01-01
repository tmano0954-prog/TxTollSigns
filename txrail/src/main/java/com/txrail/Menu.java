package com.txrail;

import java.util.List;

/** Something with a settings menu: option buttons and text boxes. */
public interface Menu {

    String title();

    void options(List<Option> list);

    String[] textLabels();

    String[] texts();

    /** A copy for the menu to change. */
    Menu editCopy();

    /** Keep the changes made to the copy. */
    void done(Menu edited);
}
