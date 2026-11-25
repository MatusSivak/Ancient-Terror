package sk.sivak.eldritchhorror.core.view.map.gate;

import com.badlogic.gdx.graphics.OrthographicCamera;
import com.badlogic.gdx.math.Vector2;
import com.badlogic.gdx.scenes.scene2d.Actor;
import sk.sivak.eldritchhorror.core.view.assetmanager.CustomAssetManager;
import sk.sivak.eldritchhorror.core.view.utils.FastForwardAction;
import sk.sivak.eldritchhorror.core.view.utils.GameplaySounds;
import sk.sivak.eldritchhorror.core.view.utils.SoundPlayer;

final class GatePulseAudio {
    private GatePulseAudio() { }

    static void play(Actor gate) {
        if (FastForwardAction.isOn() || gate.getStage() == null
                || !(gate.getStage().getCamera() instanceof OrthographicCamera)) return;
        float opacity = 1f;
        for (Actor actor = gate; actor != null; actor = actor.getParent()) {
            if (!actor.isVisible()) return;
            opacity *= actor.getColor().a;
        }
        OrthographicCamera camera = (OrthographicCamera) gate.getStage().getCamera();
        Vector2 center = gate.localToStageCoordinates(new Vector2(gate.getWidth() / 2f, gate.getHeight() / 2f));
        float volume = volume(center.x - camera.position.x, center.y - camera.position.y,
                camera.position.z, camera.zoom) * opacity;
        if (volume < .01f) return;
        GameplaySounds.Cue cue = GameplaySounds.Cue.GATE_PULSE;
        // Every audible gate has its own pulse. Far-away wrapped map copies fall outside the radius.
        SoundPlayer.play(CustomAssetManager.getLoadedSound(cue.path), cue.volume * volume, 1f, 0f, false);
    }

    static float volume(float dx, float dy, float z, float zoom) {
        // Orthographic zoom is the effective camera height above the board; retain real Z as well.
        float height = Math.max(.05f, zoom) * 350f;
        float distance = (float) Math.sqrt(dx * dx + dy * dy + z * z + height * height);
        float attenuation = Math.max(0f, 1f - distance / 1200f);
        return attenuation * attenuation;
    }
}
