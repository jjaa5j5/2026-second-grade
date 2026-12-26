package GentleProtocol.frontend.day;

import GentleProtocol.backend.service.DayStory;
import GentleProtocol.backend.service.MannerScore;

public class PrologueScreen extends BaseDayScreen {

    public PrologueScreen(String playerName, Runnable onComplete) {
        super(
            "PROLOGUE",
            null,
            new DayStory(
                0,
                new MannerScore.Category[0],
                new int[0],
                new int[0]
            ),
            playerName,
            null,
            onComplete
        );
        setDaySkipEnabled(false);
    }
}