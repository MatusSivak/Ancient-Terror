package sk.sivak.eldritchhorror.core.service;

import com.badlogic.gdx.Gdx;
import com.badlogic.gdx.Preferences;
import com.badlogic.gdx.utils.Base64Coder;

import java.util.LinkedList;
import java.util.List;

class DiscoveredRepositoryTemplate<E extends Enum<E>, I extends HasManyValues<E>> {
    private final Preferences preferences;
    private final I isEnum;
    private String keyName;
    private List<E> discovered;

    DiscoveredRepositoryTemplate(I isEnum) {
        this.isEnum = isEnum;
        preferences = Gdx.app.getPreferences("AncientTerror.xml");
    }

    private String getKeyName() {
        return keyName;
    }

    void setKeyName(String keyName) {
        this.keyName = keyName;
    }

    private static final String V2_PREFIX = "V2:";

    void saveData(List<E> discovered) {
        this.discovered = new LinkedList<>(discovered);
        StringBuilder sb = new StringBuilder(V2_PREFIX);
        for (int i = 0; i < discovered.size(); i++) {
            if (i > 0) {
                sb.append(',');
            }
            sb.append(discovered.get(i).name());
        }
        preferences.putString(getKeyName(), sb.toString());
        preferences.flush();
    }

    private List<E> loadData() {
        List<E> loaded = new LinkedList<>();
        String stored = preferences.getString(getKeyName());
        if (stored == null || stored.isEmpty()) {
            this.discovered = loaded;
            return loaded;
        }
        E[] values = isEnum.values();
        if (stored.startsWith(V2_PREFIX)) {
            String payload = stored.substring(V2_PREFIX.length());
            if (!payload.isEmpty()) {
                for (String token : payload.split(",")) {
                    if (token.isEmpty()) {
                        continue;
                    }
                    for (E value : values) {
                        if (value.name().equals(token)) {
                            loaded.add(value);
                            break;
                        }
                    }
                }
            }
            this.discovered = loaded;
            return loaded;
        }
        for (byte raw : Base64Coder.decode(stored)) {
            int index = raw & 0xFF;
            if (index < values.length) {
                loaded.add(values[index]);
            }
        }
        this.discovered = loaded;
        return loaded;
    }

    List<E> getDiscovered() {
        if (discovered == null) {
            loadData();
        }
        return new LinkedList<>(discovered);
    }
}
