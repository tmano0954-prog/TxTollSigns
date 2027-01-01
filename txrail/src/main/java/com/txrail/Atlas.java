package com.txrail;

/** Where the crossing surfaces sit on the parts texture. Written by models.py. */
final class Atlas {

    /** { left, top, right, bottom } of the rubber, concrete and plank surfaces. */
    static final float[][] SURFACES = {
        { 0.501953F, 0.500977F, 0.998047F, 0.749023F },
        { 0.001953F, 0.500977F, 0.498047F, 0.749023F },
        { 0.001953F, 0.750977F, 0.498047F, 0.999023F },
    };
}
