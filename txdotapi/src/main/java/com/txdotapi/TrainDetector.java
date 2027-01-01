package com.txdotapi;

/** A tile entity that knows when a train is at a railroad crossing. Signals and signs may link to one. */
public interface TrainDetector {

    boolean trainApproaching();
}
