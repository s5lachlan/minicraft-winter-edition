package minicraft.core.io;

import org.lwjgl.openal.AL;
import org.lwjgl.openal.ALC;
import org.lwjgl.openal.ALCCapabilities;

import javax.sound.sampled.AudioFormat;
import javax.sound.sampled.AudioInputStream;
import javax.sound.sampled.AudioSystem;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.IntBuffer;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.Map;
import java.util.Set;

import static org.lwjgl.openal.AL10.*;
import static org.lwjgl.openal.ALC10.*;
import static org.lwjgl.system.MemoryUtil.*;

import static org.lwjgl.stb.STBVorbis.*;
import static org.lwjgl.system.libc.LibCStdlib.free;
import org.lwjgl.system.MemoryStack;
import java.nio.ShortBuffer;
import java.io.IOException;

public class Sound {
	private static long device;
	private static long context;

	// Buffers are basically storing IDs to the audio data in OpenAL
	private static final Map<String, Integer> sfxBuffers = new HashMap<>();
	private static final Map<String, Integer> musicBuffers = new HashMap<>();

	// Sources are IDs to the AudioSources currently playing
	private static final Set<Integer> sfxSources = new HashSet<>();

	// ID of the current music playing, which should be only 1 music at all times.
	// Allows me to keep track of the music easier. I believe only 1 music should play at a time.
	private static int music;

	public static void init() {
		// Create OpenAL device
		device = alcOpenDevice((ByteBuffer) null);
		if (device == NULL) {
			throw new IllegalStateException("Could not open OpenAL Device");
		}

		// Create OpenAL context
		context = alcCreateContext(device, (IntBuffer) null);

		if (context == NULL) {
			alcCloseDevice(device);
			throw new IllegalStateException("Could not create OpenAL context");
		}

		// Make context current.
		if (!alcMakeContextCurrent(context)) {
			alcDestroyContext(context);
			alcCloseDevice(device);
			throw new IllegalStateException(
				"Could not make OpenAL context current"
			);
		}

		// Create OpenAL capabilities.
		ALCCapabilities alcCapabilities = ALC.createCapabilities(device);
		AL.createCapabilities(alcCapabilities);

		System.out.println("[Sound] OpenAL initialised!");
	}

	// Plays a sound
	public static int play(String key) {
		if (!(boolean) Settings.get("sound")) return 0;

		if (sfxBuffers.get(key) == null) {
			System.out.println("Could not play sound: " + key );
			return 0;
		}

		int buffer = sfxBuffers.get(key);

		// Each playback gets its own source.
		int source = alGenSources();

		alSourcei(source, AL_BUFFER, buffer);

		alSourcePlay(source);
		sfxSources.add(source);

		return source;
	}

	// Plays music
	public static void playMusic(String key, boolean loop) {

		if (musicBuffers.get(key) == null) {
			System.out.println("Could not play music: " + key );
			return;
		}

		int buffer = musicBuffers.get(key);

		// Stop music if it's already playing
		stopMusic();

		music = alGenSources();

		alSourcei(music, AL_BUFFER, buffer);
		if (loop) alSourcei(music, AL_LOOPING, AL_TRUE);

		alSourcePlay(music);

		// Pause music if sound is disabled and then when sound is re-enabled it'll simply unpause.
		if (!(boolean) Settings.get("sound")) alSourcePause(music);
	}

	public static void stopMusic() {
		// Stop music if already playing
		if (alIsSource(music)) {
			int state = alGetSourcei(
				music,
				AL_SOURCE_STATE
			);

			if (state == AL_PLAYING || state == AL_PAUSED) {
				alSourceStop(music);
				alDeleteSources(music);
			}
		}
	}

	public static void pauseMusic() {
		if (alIsSource(music)) {
			int state = alGetSourcei(
				music,
				AL_SOURCE_STATE
			);

			if (state == AL_PLAYING) {
				alSourcePause(music);
			}
		}
	}

	public static void unpauseMusic() {
		if (!(boolean) Settings.get("sound")) return;

		if (alIsSource(music)) {
			int state = alGetSourcei(
				music,
				AL_SOURCE_STATE
			);

			if (state == AL_PAUSED) {
				alSourcePlay(music);
			}
		}
	}

	public static void stopSounds() {
		// Delete all active sources.
		for (int source : sfxSources) {
			if (alIsSource(source)) {
				alSourceStop(source);
				alDeleteSources(source);
			}
		}

		sfxSources.clear();
	}

	public static void tick() {
		Iterator<Integer> sfx = sfxSources.iterator();
		while (sfx.hasNext()) {
			int source = sfx.next();

			int state = alGetSourcei(
				source,
				AL_SOURCE_STATE
			);

			if (state == AL_STOPPED) {
				alDeleteSources(source);
				sfx.remove();
			}
		}
	}

	// For OGG files
	public static void loadMusic(String key, InputStream in, String pack) {
		try(MemoryStack stack = MemoryStack.stackPush()){
			//Stack allocate audio properties because they're small bits of data.
			IntBuffer channels = stack.mallocInt(1);
			IntBuffer sampleRate = stack.mallocInt(1);

			//STBVorbis can't read Java Resources, so we have to read the file to it.
			byte[] resourceContents = new byte[in.available()];
			in.read(resourceContents);

			ByteBuffer resourceBuffer = memAlloc(resourceContents.length); //We allocate this buffer on the heap because the audio file itself could be bigger than the 64k stack.
			resourceBuffer.put(resourceContents);
			resourceBuffer.flip();

			//STBVorbis is here to decode the .ogg file.
			ShortBuffer rawAudio = stb_vorbis_decode_memory(resourceBuffer, channels, sampleRate);

			//We don't need the vorbis file in memory anymore, as we have the raw audio data now, so let's clean up as we go.
			memFree(resourceBuffer);

			//I think this code speaks for itself.
			int format = -1;
			int numOfChannels = channels.get(0);
			if(numOfChannels == 1)
				format = AL_FORMAT_MONO16;
			else if(numOfChannels == 2)
				format = AL_FORMAT_STEREO16;

			//Now we'll put the audio data into an OpenAL Buffer.
			int alBuffer = alGenBuffers();
			alBufferData(alBuffer, format, rawAudio, sampleRate.get(0));

			//Now that OpenAL has the data, we don't need it anymore. Bye-bye.
			free(rawAudio);

			// Store ID in buffers
			musicBuffers.put(key,alBuffer);
		}
		catch(IOException e) {
			e.printStackTrace();
		}
	}

	// For WAV files
	public static void loadSound(String key, InputStream in, String pack) {
		try {
			AudioInputStream ain = AudioSystem.getAudioInputStream(in);
			AudioFormat sourceFormat = ain.getFormat();

			int channels = sourceFormat.getChannels();
			if (channels != 1 && channels != 2) {
				throw new IllegalArgumentException(
					"Only mono and stereo WAV files supported"
				);
			}

			// Convert WAV to 16-bit signed PCM.
			AudioFormat targetFormat = new AudioFormat(
				AudioFormat.Encoding.PCM_SIGNED,
				sourceFormat.getSampleRate(),
				16,
				channels,
				channels * 2,
				sourceFormat.getSampleRate(),
				false
			);

			try (AudioInputStream pcm = AudioSystem.getAudioInputStream(targetFormat, ain)) {
				byte[] audioBytes = new byte[pcm.available()];
				// Read into audioBytes
				pcm.read(audioBytes);
				ByteBuffer audioData = memAlloc(audioBytes.length);

				try {
					audioData.put(audioBytes);
					audioData.flip();

					int buffer = alGenBuffers();
					int format = channels == 1 ? AL_FORMAT_MONO16 : AL_FORMAT_STEREO16;

					alBufferData(
						buffer,
						format,
						audioData,
						(int) targetFormat.getSampleRate()
					);
					// Store ID in buffers
					sfxBuffers.put(key,buffer);
				} finally { memFree(audioData); }
			} catch (Exception e) {
				throw new RuntimeException(
					"Could not load WAV: " + key, e
				);
			}

		} catch (Exception e) {
			throw new RuntimeException(e);
		}
	}

	public static void resetSounds() {
		// Delete sound effect sources
		stopSounds();

		// Delete loaded sfx buffers.
		for (int buffer : sfxBuffers.values()) {
			alDeleteBuffers(buffer);
		}

		sfxBuffers.clear();

		// Delete music source
		stopMusic();

		// Delete music buffers
		for (int buffer : musicBuffers.values()) {
			alDeleteBuffers(buffer);
		}

		musicBuffers.clear();
	}

	public static void cleanup() {
		resetSounds();

		// Destroy OpenAL.
		alcMakeContextCurrent(NULL);
		alcDestroyContext(context);
		alcCloseDevice(device);

		System.out.println("[Sound] OpenAL de-initialized successfully!");
	}
}
