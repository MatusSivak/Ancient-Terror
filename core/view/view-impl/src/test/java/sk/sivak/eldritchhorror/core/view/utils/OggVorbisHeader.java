package sk.sivak.eldritchhorror.core.view.utils;

import java.io.IOException;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.file.Files;
import java.nio.file.Path;

/** Minimal Ogg Vorbis container/header reader for verifying packaged SoundPool audio budgets. */
public final class OggVorbisHeader {
    public final int channels;
    public final int sampleRate;
    public final long totalSamples;

    private OggVorbisHeader(int channels, int sampleRate, long totalSamples) {
        this.channels = channels;
        this.sampleRate = sampleRate;
        this.totalSamples = totalSamples;
    }

    public long decodedPcm16Bytes() {
        return totalSamples * channels * 2L;
    }

    public static OggVorbisHeader read(Path path) throws IOException {
        byte[] data = Files.readAllBytes(path);
        if (data.length < 58
                || data[0] != 'O' || data[1] != 'g' || data[2] != 'g' || data[3] != 'S') {
            throw new IllegalArgumentException("Not an Ogg file: " + path);
        }
        int segmentCount = data[26] & 0xFF;
        int payload = 27 + segmentCount;
        if (payload + 16 > data.length
                || data[payload] != 1
                || data[payload + 1] != 'v' || data[payload + 2] != 'o' || data[payload + 3] != 'r'
                || data[payload + 4] != 'b' || data[payload + 5] != 'i' || data[payload + 6] != 's') {
            throw new IllegalArgumentException("Missing Vorbis identification header: " + path);
        }
        int channels = data[payload + 11] & 0xFF;
        ByteBuffer le = ByteBuffer.wrap(data).order(ByteOrder.LITTLE_ENDIAN);
        int sampleRate = le.getInt(payload + 12);

        long lastGranule = -1;
        for (int i = data.length - 14; i >= 0; i--) {
            if (data[i] == 'O' && data[i + 1] == 'g' && data[i + 2] == 'g' && data[i + 3] == 'S') {
                long granule = le.getLong(i + 6);
                if (granule >= 0) {
                    lastGranule = granule;
                    break;
                }
            }
        }
        if (lastGranule <= 0) {
            throw new IllegalArgumentException("Missing Ogg granule position: " + path);
        }
        return new OggVorbisHeader(channels, sampleRate, lastGranule);
    }
}
