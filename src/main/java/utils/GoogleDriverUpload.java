package utils;

import com.google.api.client.googleapis.javanet.GoogleNetHttpTransport;
import com.google.api.client.json.gson.GsonFactory;
import com.google.api.client.json.JsonFactory;

import com.google.api.client.auth.oauth2.Credential;
import com.google.api.client.googleapis.auth.oauth2.GoogleClientSecrets;
import com.google.api.client.extensions.java6.auth.oauth2.AuthorizationCodeInstalledApp;
import com.google.api.client.extensions.jetty.auth.oauth2.LocalServerReceiver;
import com.google.api.client.googleapis.auth.oauth2.GoogleAuthorizationCodeFlow;

import com.google.api.client.util.store.FileDataStoreFactory;

import com.google.api.services.drive.Drive;
import com.google.api.services.drive.DriveScopes;

import com.google.api.services.drive.model.File;
import com.google.api.client.http.FileContent;
import com.google.api.services.drive.model.Permission;

import java.io.InputStream;
import java.io.InputStreamReader;
import java.nio.file.Paths;
import java.security.GeneralSecurityException;
import java.util.Collections;
import java.util.List;

/**
 * Works with:
 *  - google-oauth-client-jetty:1.34.1
 *  - google-api-services-drive:v3-rev20230815-2.0.0
 *  - google-http-client-gson:1.43.3
 */
public class GoogleDriverUpload
{

    private static final String APPLICATION_NAME = "AppiumAutomation";
    private static final JsonFactory JSON_FACTORY = GsonFactory.getDefaultInstance();

    // Where OAuth tokens are cached locally after first run
    private static final java.io.File TOKENS_DIR = new java.io.File("tokens");

    // Your Drive folder ID (from the sharing URL)
    private static final String FOLDER_ID = "1LndZAQXOu2H0hiTWgMG0IN3lxC0_LC48";

    private static Credential getCredentials() throws Exception
    {
        // Load client secrets from resources
        InputStream in = GoogleDriverUpload.class.getResourceAsStream("/credentials.json");
        if (in == null)
        {
            throw new IllegalStateException("credentials.json not found in resources!");
        }
        GoogleClientSecrets clientSecrets = GoogleClientSecrets.load(JSON_FACTORY, new InputStreamReader(in));

        // Request only Drive file scope (create/upload files you own)
        List<String> scopes = Collections.singletonList(DriveScopes.DRIVE_FILE);

        GoogleAuthorizationCodeFlow flow = new GoogleAuthorizationCodeFlow.Builder(GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, clientSecrets, scopes).setDataStoreFactory(new FileDataStoreFactory(TOKENS_DIR))
                .setAccessType("offline").build();

        // Opens a local browser the first time to authorize; tokens then cached in /tokens
        LocalServerReceiver receiver = new LocalServerReceiver.Builder().setPort(8888).build();
        return new AuthorizationCodeInstalledApp(flow, receiver).authorize("user");
    }

    private static Drive getDriveService() throws GeneralSecurityException, Exception
    {
        return new Drive.Builder(GoogleNetHttpTransport.newTrustedTransport(), JSON_FACTORY, getCredentials())
                .setApplicationName(APPLICATION_NAME).build();
    }

    /**
     * Uploads a PNG (or any file) to the specified Drive folder and makes it link-viewable.
     * @param localPath path to the local file (e.g., screenshot.png)
     * @return webViewLink (view in Drive) or webContentLink (force download) if available
     */
    public static String uploadScreenshot(String localPath)
    {
        try
        {
            Drive drive = getDriveService();

            String fileName = Paths.get(localPath).getFileName().toString();

            // Metadata: set name and parent folder
            File meta = new File();
            meta.setName(fileName);
            meta.setParents(Collections.singletonList(FOLDER_ID));

            // Guess content type (PNG for screenshots)
            String mime = "image/png";
            java.io.File file = new java.io.File(localPath);
            FileContent mediaContent = new FileContent(mime, file);

            File uploaded = drive.files() .create(meta, mediaContent) .setFields("id, name, webViewLink, webContentLink").execute();

            // Make it readable to anyone with the link (optional; comment if not desired)
            Permission anyone = new Permission().setType("anyone").setRole("reader");
            drive.permissions().create(uploaded.getId(), anyone).execute();

            // Prefer webViewLink (opens in Drive)
            String link = uploaded.getWebViewLink();
            if (link == null || link.isEmpty())
            {
                link = uploaded.getWebContentLink(); // direct download link fallback
            }

            System.out.println("✅ Uploaded: " + uploaded.getName() + " → " + link);
            return link;

        } catch (Exception e)
        {
            e.printStackTrace();
            return "Upload failed: " + e.getMessage();
        }
    }
}
