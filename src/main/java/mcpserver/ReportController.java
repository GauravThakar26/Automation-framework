
package mcpserver;

import org.springframework.core.io.FileSystemResource;
import org.springframework.core.io.Resource;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import utils.ExtentReportManager;

import java.io.File;
import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/reports")
public class ReportController {

    // Check latest report
    @GetMapping("/check")
    public Map<String, Object> checkReport() {

        Map<String, Object> response = new HashMap<>();

        String reportPath =
                ExtentReportManager.getReportFilePath();

        if (reportPath == null) {
            response.put("exists", false);
            response.put("message", "No report generated yet");
            return response;
        }

        File reportFile = new File(reportPath);

        response.put("exists", reportFile.exists());
        response.put("filePath", reportFile.getAbsolutePath());
        response.put("fileName", reportFile.getName());

        return response;
    }

    // Open latest Extent Report
    @GetMapping(value = "/latest",
            produces = MediaType.TEXT_HTML_VALUE)
    public ResponseEntity<Resource> getLatestReport() {

        String reportPath =
                ExtentReportManager.getReportFilePath();

        if (reportPath == null) {
            return ResponseEntity.notFound().build();
        }

        File reportFile = new File(reportPath);

        if (!reportFile.exists() || !reportFile.isFile()) {
            return ResponseEntity.notFound().build();
        }

        Resource resource = new FileSystemResource(reportFile);

        return ResponseEntity.ok()
                .contentType(MediaType.TEXT_HTML)
                .header(
                        "Content-Disposition",
                        "inline; filename=\"" +
                                reportFile.getName() + "\""
                )
                .body(resource);
    }
}
