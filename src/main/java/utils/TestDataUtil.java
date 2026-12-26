package utils;

import java.nio.file.Files;
import java.nio.file.Path;
import java.nio.file.Paths;

public final class TestDataUtil {
	private static final String DOCUMENT_NAME =
			"Service Provider Agreement SA.docx";

	private TestDataUtil() {
	}

	public static String getDocumentPath() {
		String testDataDirectory =
				System.getProperty("test.data.dir", "TestData");
		Path documentPath = Paths.get(testDataDirectory, DOCUMENT_NAME);

		if (!Files.isRegularFile(documentPath)) {
			throw new IllegalStateException(
					"Missing test document: " + documentPath.toAbsolutePath());
		}

		return documentPath.toAbsolutePath().normalize().toString();
	}
}
