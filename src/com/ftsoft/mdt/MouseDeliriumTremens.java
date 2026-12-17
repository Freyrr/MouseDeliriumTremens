package com.ftsoft.mdt;

import java.awt.AWTException;
import java.awt.GraphicsEnvironment;
import java.awt.MouseInfo;
import java.awt.Point;
import java.awt.PointerInfo;
import java.awt.Rectangle;
import java.awt.Robot;
import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.io.InputStream;
import java.net.URISyntaxException;
import java.time.LocalTime;
import java.util.logging.Level;
import java.util.logging.LogManager;
import java.util.logging.Logger;

public class MouseDeliriumTremens {
	private static final String LOGGING_FILE = "logging.properties";

	static {
		// Must run before the logger below is created, otherwise package levels in the file
		// (e.g. com.ftsoft.mdt.level=FINE) are not applied to it
		loadLoggingConfiguration();
	}

	private static final Logger LOGGER = Logger.getLogger(MouseDeliriumTremens.class.getName());
	private static final int DEFAULT_SLEEP_MILLIS = 180 * 1000;
	private static final int MIN_SLEEP_MILLIS = 1000;
	private static final int DEFAULT_START_HOUR = 8;
	private static final int DEFAULT_END_HOUR = 18;

	private static int sleepMillis;
	private static int startHour;
	private static int endHour;
	private static int moveDirection = 1;
	/** Pointer position at the end of the last round; null when unknown. */
	private static Point lastPosition;

	public static void main(String[] args) {
		initializeConfiguration();
		LOGGER.info("MouseDeliriumTremens started - Interval: " + (sleepMillis / 1000) + "s, Active hours: "
				+ startHour + ":00-" + endHour + ":59");

		if (GraphicsEnvironment.isHeadless()) {
			LOGGER.severe("No graphical desktop available: the mouse cannot be moved");
			System.exit(1);
		}

		Robot robot;
		try {
			robot = new Robot();
		} catch (AWTException | SecurityException e) {
			LOGGER.log(Level.SEVERE, "Failed to create Robot instance", e);
			System.exit(1);
			return;
		}
		addShutdownHook();

		while (true) {
			try {
				if (isWithinActiveHours(LocalTime.now().getHour())) {
					nudgeMouse(robot);
				} else {
					lastPosition = null;
					LOGGER.fine("Outside active time interval");
				}
			} catch (RuntimeException e) {
				// Never let a single failed iteration stop the program
				lastPosition = null;
				LOGGER.log(Level.WARNING, "Unexpected error, will retry at next interval", e);
			}
			try {
				Thread.sleep(sleepMillis);
			} catch (InterruptedException e) {
				LOGGER.info("Thread interrupted, shutting down");
				Thread.currentThread().interrupt();
				return;
			}
		}
	}

	private static void nudgeMouse(Robot robot) {
		PointerInfo pointerInfo = MouseInfo.getPointerInfo();
		if (pointerInfo == null) {
			// Happens e.g. while the workstation is locked or on a secure desktop
			lastPosition = null;
			LOGGER.fine("Pointer position not available, skipping");
			return;
		}
		Point point = pointerInfo.getLocation();

		if (lastPosition != null && !lastPosition.equals(point)) {
			// The user moved the mouse since the last check: they are active, leave the pointer alone.
			// Remember where it is now, so the next round moves it only if it has stayed still.
			lastPosition = point;
			LOGGER.fine("User activity detected, skipping");
			return;
		}

		Rectangle bounds = pointerInfo.getDevice().getDefaultConfiguration().getBounds();
		int newY = point.y + moveDirection;
		if (newY < bounds.y || newY >= bounds.y + bounds.height) {
			moveDirection = -moveDirection;
			newY = point.y + moveDirection;
		}

		robot.mouseMove(point.x, newY);
		moveDirection = -moveDirection;

		// Read the real position back: with display scaling it may differ from the requested one.
		// The short delay lets the system apply the move first.
		robot.delay(50);
		PointerInfo after = MouseInfo.getPointerInfo();
		lastPosition = after != null ? after.getLocation() : null;
		LOGGER.fine("Mouse moved at position: (" + point.x + ", " + newY + ")");
	}

	/**
	 * Loads logging.properties from the working directory or from the folder of the JAR/EXE, unless a
	 * configuration was already given with -Djava.util.logging.config.file.
	 */
	private static void loadLoggingConfiguration() {
		if (System.getProperty("java.util.logging.config.file") != null) {
			return;
		}
		File file = new File(LOGGING_FILE);
		if (!file.isFile()) {
			File appDir = getApplicationDirectory();
			file = appDir != null ? new File(appDir, LOGGING_FILE) : null;
		}
		if (file == null || !file.isFile()) {
			return;
		}
		try (InputStream in = new FileInputStream(file)) {
			LogManager.getLogManager().readConfiguration(in);
		} catch (IOException | RuntimeException e) {
			System.err.println("Cannot read " + file + ": " + e);
		}
	}

	private static File getApplicationDirectory() {
		try {
			File location = new File(
					MouseDeliriumTremens.class.getProtectionDomain().getCodeSource().getLocation().toURI());
			return location.isFile() ? location.getParentFile() : location;
		} catch (URISyntaxException | RuntimeException e) {
			return null;
		}
	}

	private static void initializeConfiguration() {
		sleepMillis = readIntProperty("mouse.sleep.millis", DEFAULT_SLEEP_MILLIS, MIN_SLEEP_MILLIS, Integer.MAX_VALUE);
		startHour = readIntProperty("mouse.start.hour", DEFAULT_START_HOUR, 0, 23);
		endHour = readIntProperty("mouse.end.hour", DEFAULT_END_HOUR, 0, 23);
	}

	static int readIntProperty(String name, int defaultValue, int min, int max) {
		String value = System.getProperty(name);
		if (value == null || value.trim().isEmpty()) {
			return defaultValue;
		}
		try {
			int parsed = Integer.parseInt(value.trim());
			if (parsed >= min && parsed <= max) {
				return parsed;
			}
			LOGGER.warning("Value of " + name + " out of range [" + min + "-" + max + "]: " + value
					+ ", using default " + defaultValue);
		} catch (NumberFormatException e) {
			LOGGER.warning("Invalid value for " + name + ": '" + value + "', using default " + defaultValue);
		}
		return defaultValue;
	}

	/**
	 * Both hours are inclusive. When startHour is greater than endHour the interval crosses midnight
	 * (e.g. 22-6 means from 22:00 to 6:59).
	 */
	static boolean isWithinActiveHours(int hour) {
		if (startHour <= endHour) {
			return hour >= startHour && hour <= endHour;
		}
		return hour >= startHour || hour <= endHour;
	}

	private static void addShutdownHook() {
		Runtime.getRuntime().addShutdownHook(new Thread(() -> LOGGER.info("MouseDeliriumTremens shutting down")));
	}
}
