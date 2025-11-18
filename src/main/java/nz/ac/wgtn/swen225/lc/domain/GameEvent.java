package nz.ac.wgtn.swen225.lc.domain;

/**
 * Public class for triggering any game events that may need to occur.
 * Unless a runnable is attached, nothing will happen when the event is run.
 * Allow specific events to trigger code from other packages without needing to know about them.
 */

public abstract class GameEvent {
  private Runnable event = () ->{};
  public final void attach(Runnable event) { this.event = event; }
  public final void onChange(){ event.run(); }
}

class UnlockDoorEvent extends GameEvent{}
class ItemPickup extends GameEvent{}
