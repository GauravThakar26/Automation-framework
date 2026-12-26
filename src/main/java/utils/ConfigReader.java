package utils;

import java.io.IOException;
import java.io.InputStream;
import java.util.Properties;

public class ConfigReader {
	private static final String CONFIG_RESOURCE = "config.properties";

	public static Properties loadProperties() {
		Properties properties = new Properties();

		try (InputStream input = ConfigReader.class.getClassLoader()
				.getResourceAsStream(CONFIG_RESOURCE)) {
			if (input == null) {
				throw new IllegalStateException(
						"Missing test configuration: " + CONFIG_RESOURCE);
			}
			properties.load(input);
			return properties;
		} catch (IOException e) {
			throw new IllegalStateException(
					"Unable to load test configuration: " + CONFIG_RESOURCE, e);
		}
	}
}
