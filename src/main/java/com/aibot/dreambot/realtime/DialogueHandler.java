package com.aibot.dreambot.realtime;

import com.aibot.dreambot.util.BotLogger;
import org.dreambot.api.methods.dialogues.Dialogues;

import java.util.Arrays;
import java.util.List;
import java.util.concurrent.ThreadLocalRandom;

/**
 * Handles DreamBot dialogue windows and chooses sensible beginner-friendly options.
 */
public class DialogueHandler {

    private static final BotLogger LOG = BotLogger.get(DialogueHandler.class);

    private static final List<String> POSITIVE_KEYWORDS = Arrays.asList(
            "yes", "sure", "okay", "ok", "alright", "let's", "sounds good", "continue"
    );

    private static final List<String> TUTORIAL_KEYWORDS = Arrays.asList(
            "i'm ready", "teach", "show me", "i do", "i will", "talk", "next"
    );

    /**
     * Returns true if a dialogue interaction was handled this tick.
     */
    public boolean handleDialogue() {
        if (!Dialogues.inDialogue()) {
            return false;
        }

        if (Dialogues.canContinue()) {
            LOG.debug("Continuing dialogue.");
            Dialogues.spaceToContinue();
            sleepBriefly();
            return true;
        }

        if (Dialogues.areOptionsAvailable()) {
            String[] options = Dialogues.getOptions();
            if (options == null || options.length == 0) {
                return false;
            }

            String chosen = chooseOption(options);
            LOG.debug("Selecting dialogue option: " + chosen);
            Dialogues.chooseOption(chosen);
            sleepBriefly();
            return true;
        }

        // Dialogue is processing or expecting input; let DreamBot handle naturally.
        return true;
    }

    private String chooseOption(String[] options) {
        // Try matching positive beginner-friendly responses.
        for (String option : options) {
            String lower = option.toLowerCase();
            if (POSITIVE_KEYWORDS.stream().anyMatch(lower::contains)
                    || TUTORIAL_KEYWORDS.stream().anyMatch(lower::contains)) {
                return option;
            }
        }
        // Fallback to first option for simple dialogues.
        return options[0];
    }

    private void sleepBriefly() {
        try {
            Thread.sleep(ThreadLocalRandom.current().nextInt(250, 450));
        } catch (InterruptedException ignored) {
            Thread.currentThread().interrupt();
        }
    }
}

