package nz.ac.wgtn.swen225.lc.recorder;

import java.util.List;
import nz.ac.wgtn.swen225.lc.persistency.*;

public record RecorderData(List<Event> events,SaveData data) {}