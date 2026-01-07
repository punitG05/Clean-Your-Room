package game.ui;

import com.google.gson.Gson;
import com.google.gson.JsonObject;
import com.google.gson.JsonElement;
import java.io.FileReader;
import java.io.IOException;

/**
 * Loads UI settings from the config JSON file.
 * Falls back to loading as a resource if file paths don't work.
 * 
 * @author ethan
 */
public class UIConfig {
    private static UIConfig instance;
    private JsonObject config;
    
    private UIConfig() {
        loadConfig();
    }
    
    public static UIConfig getInstance() {
        if (instance == null) {
            instance = new UIConfig();
        }
        return instance;
    }
    
    private void loadConfig() {
        try {
            Gson gson = new Gson();
            // Try multiple possible paths (relative to current working directory)
            String[] paths = {
                "data/ui_config.json",
                "group17/data/ui_config.json",
                "../data/ui_config.json",
                new java.io.File(".").getAbsolutePath() + "/data/ui_config.json"
            };
            
            FileReader reader = null;
            String usedPath = null;
            for (String path : paths) {
                try {
                    java.io.File file = new java.io.File(path);
                    if (file.exists() && file.isFile()) {
                        reader = new FileReader(file);
                        usedPath = file.getAbsolutePath();
                        break;
                    }
                } catch (Exception e) {
                    // Try next path
                }
            }
            
            if (reader == null) {
                // Try as resource
                java.io.InputStream is = UIConfig.class.getClassLoader().getResourceAsStream("data/ui_config.json");
                if (is != null) {
                    java.io.InputStreamReader isr = new java.io.InputStreamReader(is);
                    config = gson.fromJson(isr, JsonObject.class);
                    isr.close();
                    return;
                }
                throw new IOException("Could not find ui_config.json in any expected location");
            }
            
            config = gson.fromJson(reader, JsonObject.class);
            reader.close();
        } catch (IOException e) {
            config = null;
        }
    }
    
}

