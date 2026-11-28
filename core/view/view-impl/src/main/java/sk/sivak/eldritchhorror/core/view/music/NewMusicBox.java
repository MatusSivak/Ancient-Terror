package sk.sivak.eldritchhorror.core.view.music;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.scenes.scene2d.Action;
import com.badlogic.gdx.scenes.scene2d.Stage;
import com.badlogic.gdx.scenes.scene2d.actions.Actions;
import sk.sivak.eldritchhorror.core.view.game.InfoStage;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;

import java.util.HashMap;
import java.util.Map;
import java.util.Stack;

public class NewMusicBox {

    public static final String TRACK_HORROR_GAME_INTRO = "music/horror_game_intro.mp3";
    public static final String PREPARE_BOARD_OR_TYPEWRITER = "music/prepare_board.mp3";
    public static final String TRACK_CITY_OF_DREAD = "music/City_of_Dread.mp3";
    public static final String TRACK_COMBAT = "music/combat.mp3";
    private static final float FADE_IN_DURATION = 3;
    private static final float FADE_OUT_DURATION = 1.5f;

    private static NewMusicBox instance;
    private float volume;
    private float duckMultiplier = 1f;
    private Action ongoingDuckFadeAction;
    private final Map<Music, Float> trackVolumes = new HashMap<>();

    private Stack<String> musicInfoStack;
    private FastForwardAction<?> ongoingFadeAction;
    private Music fadingOutMusic;
    private Music fadingInMusic;

    private final Map<String, Music> preloadedMusicMap;

    public NewMusicBox() {
        preloadedMusicMap = new HashMap<>();
        musicInfoStack = new Stack<>();

        Preferences preferences = Gdx.app.getPreferences("AncientTerror.xml");
        volume = Math.max(0f, Math.min(1f, preferences.getFloat("music_volume",
                preferences.getBoolean("music_disabled", false) ? 0f : 1f)));

    }

    public static NewMusicBox getInstance() {
        if (instance == null) {
            instance = new NewMusicBox();
        }
        return instance;
    }

    public void setEnabled(boolean enabled) {
        setVolume(enabled ? 1f : 0f);
    }

    public float getVolume() {
        return volume;
    }

    public void setVolume(float volume) {
        this.volume = Math.max(0f, Math.min(1f, volume));
        applyTrackVolumes();
        Preferences preferences = Gdx.app.getPreferences("AncientTerror.xml");
        preferences.putFloat("music_volume", this.volume);
        preferences.putBoolean("music_disabled", this.volume == 0f);
        preferences.flush();
    }

    /** Temporarily scales active music without changing the saved user volume (e.g. during voice narration). */
    public void setDuckMultiplier(float multiplier) {
        cancelOngoingDuckFade();
        this.duckMultiplier = Math.max(0f, Math.min(1f, multiplier));
        applyTrackVolumes();
    }

    /** Smoothly ramps the duck multiplier on InfoStage (falls back to immediate update if no stage is active). */
    public void fadeDuckMultiplier(float targetMultiplier, float durationSeconds) {
        float clampedTarget = Math.max(0f, Math.min(1f, targetMultiplier));
        if (durationSeconds <= 0f || Math.abs(clampedTarget - duckMultiplier) < 0.001f) {
            setDuckMultiplier(clampedTarget);
            return;
        }
        Stage stage = null;
        try {
            stage = InfoStage.getStageSafe();
        } catch (RuntimeException ignored) {
            // Headless / test environment without InfoStage.
        }
        if (stage == null) {
            setDuckMultiplier(clampedTarget);
            return;
        }
        cancelOngoingDuckFade();
        ongoingDuckFadeAction = createDuckFadeAction(clampedTarget, durationSeconds);
        stage.getRoot().addAction(ongoingDuckFadeAction);
    }

    Action createDuckFadeAction(float targetMultiplier, float durationSeconds) {
        final float start = this.duckMultiplier;
        final float targetValue = Math.max(0f, Math.min(1f, targetMultiplier));
        final float duration = Math.max(0.001f, durationSeconds);
        return new Action() {
            private float elapsed;

            @Override
            public boolean act(float delta) {
                elapsed += Math.max(0f, delta);
                float t = Math.min(1f, elapsed / duration);
                duckMultiplier = start + (targetValue - start) * t;
                applyTrackVolumes();
                if (t >= 1f) {
                    if (ongoingDuckFadeAction == this) {
                        ongoingDuckFadeAction = null;
                    }
                    return true;
                }
                return false;
            }
        };
    }

    private void cancelOngoingDuckFade() {
        if (ongoingDuckFadeAction != null) {
            if (ongoingDuckFadeAction.getActor() != null) {
                ongoingDuckFadeAction.getActor().removeAction(ongoingDuckFadeAction);
            }
            ongoingDuckFadeAction = null;
        }
    }

    public float getDuckMultiplier() {
        return duckMultiplier;
    }

    private void applyTrackVolumes() {
        float effective = this.volume * this.duckMultiplier;
        for (Map.Entry<Music, Float> track : trackVolumes.entrySet()) {
            track.getKey().setVolume(track.getValue() * effective);
        }
    }

    void setTrackVolume(Music music, float fadeVolume) {
        trackVolumes.put(music, fadeVolume);
        music.setVolume(fadeVolume * volume * duckMultiplier);
    }

    void pauseTrack(Music music) {
        if (music == null) {
            return;
        }
        setTrackVolume(music, 0f);
        music.pause();
    }

    void resumeTrack(Music music) {
        if (music == null) {
            return;
        }
        music.play();
    }

    public void changeMusic(String newTrack) {
        if (!musicInfoStack.isEmpty() && musicInfoStack.peek().equals(newTrack)) {
            return;
        }

        resetOngoingFadeAction();
        Music newMusic = findMusic(newTrack);
        resumeTrack(newMusic);
        fadingInMusic = newMusic;
        if (!musicInfoStack.isEmpty()) {
            Music previousMusic = findMusic(musicInfoStack.peek());
            fadingOutMusic = previousMusic != newMusic ? previousMusic : null;
            ongoingFadeAction = new FastForwardAction<>(Actions.parallel(
                    new MusicFadeOutAction(previousMusic, FADE_OUT_DURATION),
                    new MusicFadeInAction(newMusic, FADE_IN_DURATION)
            ));
            InfoStage.addActionToInfoStage(ongoingFadeAction);
        } else {
            fadingOutMusic = null;
            ongoingFadeAction = new FastForwardAction<>(
                    new MusicFadeInAction(newMusic, FADE_IN_DURATION));
            InfoStage.addActionToInfoStage(ongoingFadeAction);
        }

        musicInfoStack.push(newTrack);

        cleanUp();
    }

    private void resetOngoingFadeAction() {
        if (ongoingFadeAction == null) {
            return;
        }
        if (ongoingFadeAction.getActor() != null) {
            ongoingFadeAction.getActor().removeAction(ongoingFadeAction);
        }
        InfoStage.getFastForwardButton().unregisterAction(ongoingFadeAction);
        ongoingFadeAction.reset();
        Music activeMusic = !musicInfoStack.isEmpty() ? findMusic(musicInfoStack.peek()) : fadingInMusic;
        if (fadingOutMusic != null && fadingOutMusic != activeMusic) {
            pauseTrack(fadingOutMusic);
        }
        if (activeMusic != null) {
            resumeTrack(activeMusic);
            setTrackVolume(activeMusic, 1f);
        }
        fadingOutMusic = null;
        fadingInMusic = null;
        ongoingFadeAction = null;
    }

    private void cleanUp() {
        if (musicInfoStack.size() > 10) {
            for (int i = 0; i < 5; i++) {
                musicInfoStack.remove(0);
            }
        }
    }

    private Music findMusic(String trackName) {
        if (preloadedMusicMap.get(trackName) != null) {
            return preloadedMusicMap.get(trackName);
        }

        Music newMusic = Gdx.audio.newMusic(Gdx.files.internal(trackName));
        preloadedMusicMap.put(trackName, newMusic);
        setTrackVolume(newMusic, 0f);
        newMusic.setLooping(true);

        return preloadedMusicMap.get(trackName);
    }

    public void backToPreviousTrack() {
        if (musicInfoStack.size() < 2) {
            changeMusic(TRACK_HORROR_GAME_INTRO);
            return;
        }
        String newTrack = musicInfoStack.get(musicInfoStack.size() - 2);

        changeMusic(newTrack);

        musicInfoStack.remove(musicInfoStack.size()-2);
        musicInfoStack.remove(musicInfoStack.size()-2);
    }

    public void reset() {
        cancelOngoingDuckFade();
        duckMultiplier = 1f;
        resetOngoingFadeAction();
        for (Music music : preloadedMusicMap.values()) {
            pauseTrack(music);
        }
        musicInfoStack.clear();
        changeMusic(TRACK_HORROR_GAME_INTRO);
    }

    public boolean isEnabled() {
        return volume > 0f;
    }
}
