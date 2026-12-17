package com.serilum.currentgamemusictrack.util;

import com.natamus.collective.functions.StringFunctions;
import com.serilum.currentgamemusictrack.config.ConfigHandler;
import com.serilum.currentgamemusictrack.data.Constants;
import com.serilum.currentgamemusictrack.data.VanillaTrackNames;
import com.serilum.currentgamemusictrack.data.Variables;
import net.minecraft.client.resources.sounds.Sound;
import net.minecraft.client.resources.sounds.SoundInstance;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.packs.resources.Resource;

import java.io.InputStream;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.util.Optional;

public class Util {
	public static String getMusicTitle(ResourceLocation musicResourceLocation) {
		if (musicResourceLocation == null) {
			return "";
		}

		String musicPath = musicResourceLocation.getPath();
		String[] mpspl = musicPath.split("/");

		String rawName = mpspl[mpspl.length-1];
		String name = rawName.replace("_", " ");

		return StringFunctions.capitalizeEveryWord(name);
	}

	public static String getTrackTitle(ResourceLocation musicResourceLocation) {
		String vanillaTrackName = getVanillaTrackName(musicResourceLocation);
		if (!vanillaTrackName.contains(" - ")) {
			return getMusicTitle(musicResourceLocation);
		}

		String[] artistAndTitle = vanillaTrackName.split(" - ", 2);
		return artistAndTitle[1];
	}

	public static String getTrackArtist(ResourceLocation musicResourceLocation) {
		String vanillaTrackName = getVanillaTrackName(musicResourceLocation);
		if (!vanillaTrackName.contains(" - ")) {
			return "";
		}

		String[] artistAndTitle = vanillaTrackName.split(" - ", 2);
		return artistAndTitle[0];
	}

	public static String getVanillaTrackName(ResourceLocation musicResourceLocation) {
		if (!musicResourceLocation.getNamespace().equals("minecraft")) {
			return "";
		}

		return VanillaTrackNames.trackNames.getOrDefault(musicResourceLocation.getPath(), "");
	}

	public static String getMusicGUIText() {
		String titleFormat = ConfigHandler.titleFormat;
		if (Variables.musicArtist.isEmpty()) {
			titleFormat = ConfigHandler.titleFormatWithoutArtist;
		}

		return titleFormat
			.replace("%title%", Variables.musicTitle)
			.replace("%artist%", Variables.musicArtist)
			.replace("%time%", getMusicTimePlayed())
			.replace("%length%", getMusicLength());
	}

	public static String getMusicTimePlayed() {
		int secondsPlayed = Variables.musicTicksPlayed / 20;
		if (Variables.musicLengthInSeconds > 0) {
			secondsPlayed = Math.min(secondsPlayed, Variables.musicLengthInSeconds);
		}

		return getMinutesAndSeconds(secondsPlayed);
	}

	public static String getMusicLength() {
		if (Variables.musicLengthInSeconds <= 0) {
			return "-:--";
		}

		return getMinutesAndSeconds(Variables.musicLengthInSeconds);
	}

	public static String getMinutesAndSeconds(int totalSeconds) {
		int minutes = totalSeconds / 60;
		int seconds = totalSeconds % 60;
		return minutes + ":" + String.format("%02d", seconds);
	}

	public static int getMusicLengthInSeconds(Sound musicSound) {
		Optional<Resource> optionalResource = Constants.mc.getResourceManager().getResource(musicSound.getPath());
		if (!optionalResource.isPresent()) {
			return 0;
		}

		try {
			InputStream musicStream = optionalResource.get().open();
			byte[] musicBytes = musicStream.readAllBytes();
			musicStream.close();

			return getOggLengthInSeconds(musicBytes);
		}
		catch (Exception ignored) { }

		return 0;
	}

	public static int getOggLengthInSeconds(byte[] oggBytes) {
		int identificationHeaderIndex = getFirstIndexOf(oggBytes, "\u0001vorbis");
		int lastPageIndex = getLastIndexOf(oggBytes, "OggS");
		if (identificationHeaderIndex < 0 || lastPageIndex < 0) {
			return 0;
		}

		ByteBuffer oggBuffer = ByteBuffer.wrap(oggBytes).order(ByteOrder.LITTLE_ENDIAN);
		int sampleRate = oggBuffer.getInt(identificationHeaderIndex + 12);
		long totalSamples = oggBuffer.getLong(lastPageIndex + 6);
		if (sampleRate <= 0) {
			return 0;
		}

		return (int)(totalSamples / sampleRate);
	}

	public static int getFirstIndexOf(byte[] bytes, String text) {
		byte[] textBytes = text.getBytes(StandardCharsets.ISO_8859_1);

		for (int index = 0; index <= bytes.length - textBytes.length; index++) {
			if (containsTextAt(bytes, textBytes, index)) {
				return index;
			}
		}

		return -1;
	}

	public static int getLastIndexOf(byte[] bytes, String text) {
		byte[] textBytes = text.getBytes(StandardCharsets.ISO_8859_1);

		for (int index = bytes.length - textBytes.length; index >= 0; index--) {
			if (containsTextAt(bytes, textBytes, index)) {
				return index;
			}
		}

		return -1;
	}

	public static boolean containsTextAt(byte[] bytes, byte[] textBytes, int index) {
		for (int offset = 0; offset < textBytes.length; offset++) {
			if (bytes[index + offset] != textBytes[offset]) {
				return false;
			}
		}

		return true;
	}

	public static void displaySongTitle(SoundInstance musicSoundInstance, Sound musicSound) {
		ResourceLocation musicResourceLocation = musicSound.getLocation();

		Variables.lastPlayedMusic = musicSoundInstance;
		Variables.lastMusicResourceLocation = musicResourceLocation;
		Variables.musicTitle = getTrackTitle(musicResourceLocation);
		Variables.musicArtist = getTrackArtist(musicResourceLocation);
		Variables.musicLengthInSeconds = getMusicLengthInSeconds(musicSound);
		Variables.musicTicksPlayed = 0;
		Variables.musicIsPlaying = true;

		Variables.guiTicksLeft = ConfigHandler.durationTitleShownInTicks;
		Variables.fadeIn = true;
	}

	public static void stopSongTitle() {
		Variables.lastMusicResourceLocation = null;
		Variables.musicIsPlaying = false;

		if (ConfigHandler.showTitleForWholeTrack) {
			Variables.guiTicksLeft = 0;
		}
	}

	public static boolean shouldKeepTitleOnScreen() {
		return ConfigHandler.showTitleForWholeTrack && Variables.musicIsPlaying;
	}
}
