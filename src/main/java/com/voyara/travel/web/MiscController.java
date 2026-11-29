package com.voyara.travel.web;

import org.springframework.beans.factory.annotation.Value;
import org.springframework.http.HttpStatus;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RestController;
import org.springframework.web.server.ResponseStatusException;

import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;

/**
 * Utility endpoints: health probe, sitemap.xml and the downloadable source
 * archive (development convenience - remove before a public production deploy).
 */
@RestController
public class MiscController {

    @Value("${voyara.source-zip-path:travel-agency-springboot-src.zip}")
    private String sourceZipPath;

    @GetMapping(value = "/health", produces = MediaType.APPLICATION_JSON_VALUE)
    public ResponseEntity<String> health() {
        return ResponseEntity.ok("{\"status\":\"UP\",\"date\":\"" + LocalDate.now() + "\"}");
    }

    @GetMapping(value = "/sitemap.xml", produces = "application/xml;charset=UTF-8")
    public String sitemap() {
        StringBuilder sb = new StringBuilder();
        sb.append("<?xml version=\"1.0\" encoding=\"UTF-8\"?>\n");
        sb.append("<urlset xmlns=\"http://www.sitemaps.org/schemas/sitemap/0.9\">\n");
        sb.append(url("/"));
        sb.append(url("/destinations"));
        sb.append(url("/packages"));
        sb.append(url("/blog"));
        sb.append(url("/about"));
        sb.append(url("/contact"));
        sb.append(url("/custom-trip"));
        sb.append(url("/faqs"));
        sb.append("</urlset>");
        return sb.toString();
    }

    private static String url(String path) {
        return "  <url><loc>" + path + "</loc><changefreq>weekly</changefreq></url>\n";
    }

    @GetMapping(value = "/source-download", produces = MediaType.APPLICATION_OCTET_STREAM_VALUE)
    public ResponseEntity<byte[]> sourceDownload() {
        Path zip = Path.of(sourceZipPath).toAbsolutePath();
        if (!Files.exists(zip)) {
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Source archive not found on this server.");
        }
        try {
            byte[] bytes = Files.readAllBytes(zip);
            return ResponseEntity.ok()
                    .header("Content-Disposition", "attachment; filename=\"voyara-travel-agency-source.zip\"")
                    .body(bytes);
        } catch (Exception e) {
            throw new ResponseStatusException(HttpStatus.INTERNAL_SERVER_ERROR, "Could not read archive.");
        }
    }
}
