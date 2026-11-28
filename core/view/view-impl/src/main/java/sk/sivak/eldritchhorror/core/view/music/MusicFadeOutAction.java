package sk.sivak.eldritchhorror.core.view.music;

import com.badlogic.gdx.audio.Music;
import com.badlogic.gdx.math.Interpolation;
import com.badlogic.gdx.scenes.scene2d.actions.TemporalAction;

public class MusicFadeOutAction extends TemporalAction {

    private final Music music;

    public MusicFadeOutAction(Music music, float duration) {
        super(duration);
        this.music = music;
    }

    @Override
    protected void update(float v) {
        NewMusicBox.getInstance().setTrackVolume(music, 1 - v);

    }

    @Override
    protected void end() {
        NewMusicBox.getInstance().pauseTrack(music);
        super.end();
    }
}
