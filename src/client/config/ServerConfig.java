package client.config;

import java.io.*;
import java.util.HashMap;
import java.util.Map;
import java.util.Properties;

/**
 * Configuration manager for connecting to different server instances.
 * Supports loading/saving server profiles from a config file.
 */
public class ServerConfig {
    private static final String CONFIG_DIR = "./config";
    private static final String CONFIG_FILE = CONFIG_DIR + "/server-config.properties";
    private static final String PROFILES_FILE = CONFIG_DIR + "/server-profiles.properties";

    private String activeProfile;
    private Map<String, ServerProfile> profiles;
    private Properties configProps;

    public ServerConfig() {
        this.profiles = new HashMap<>();
        this.configProps = new Properties();
        createConfigDirectoryIfNeeded();
        loadConfig();
    }

    /**
     * Create the config directory if it doesn't exist
     */
    private void createConfigDirectoryIfNeeded() {
        File configDir = new File(CONFIG_DIR);
        if (!configDir.exists()) {
            configDir.mkdirs();
        }
    }

    /**
     * Load configuration from files
     */
    private void loadConfig() {
        // Load main config
        File configFile = new File(CONFIG_FILE);
        if (configFile.exists()) {
            try (FileInputStream fis = new FileInputStream(configFile)) {
                configProps.load(fis);
                this.activeProfile = configProps.getProperty("active.profile", "default");
            } catch (IOException e) {
                System.err.println("Failed to load config file: " + e.getMessage());
                this.activeProfile = "default";
            }
        } else {
            this.activeProfile = "default";
            saveDefaultConfig();
        }

        // Load server profiles
        File profilesFile = new File(PROFILES_FILE);
        if (profilesFile.exists()) {
            try (FileInputStream fis = new FileInputStream(profilesFile)) {
                Properties profileProps = new Properties();
                profileProps.load(fis);

                // Parse profiles
                for (String key : profileProps.stringPropertyNames()) {
                    if (key.contains(".")) {
                        String[] parts = key.split("\\.");
                        String profileName = parts[0];
                        String profileAttr = parts[1];

                        ServerProfile profile = profiles.computeIfAbsent(profileName, k -> new ServerProfile(profileName));

                        if ("ip".equals(profileAttr)) {
                            profile.setIp(profileProps.getProperty(key));
                        } else if ("port".equals(profileAttr)) {
                            profile.setPort(Integer.parseInt(profileProps.getProperty(key)));
                        } else if ("description".equals(profileAttr)) {
                            profile.setDescription(profileProps.getProperty(key));
                        }
                    }
                }
            } catch (IOException e) {
                System.err.println("Failed to load profiles file: " + e.getMessage());
            }
        } else {
            createDefaultProfiles();
        }
    }

    /**
     * Save the default configuration
     */
    private void saveDefaultConfig() {
        try (FileOutputStream fos = new FileOutputStream(CONFIG_FILE)) {
            configProps.setProperty("active.profile", "default");
            configProps.store(fos, "Health Center Client Configuration");
        } catch (IOException e) {
            System.err.println("Failed to save default config: " + e.getMessage());
        }
    }

    /**
     * Create default server profiles
     */
    private void createDefaultProfiles() {
        profiles.put("localhost", new ServerProfile("localhost", "127.0.0.1", 6767, "Local testing on same machine"));
        profiles.put("default", new ServerProfile("default", "192.168.1.101", 6767, "Network connection to server (WiFi)"));
        profiles.put("ethernet", new ServerProfile("ethernet", "192.168.1.101", 6767, "Network connection to server (Ethernet)"));
        profiles.put("auto", new ServerProfile("auto", "AUTO", 6767, "Auto-detect local IP address"));

        saveProfiles();
    }

    /**
     * Save profiles to file
     */
    public void saveProfiles() {
        try (FileOutputStream fos = new FileOutputStream(PROFILES_FILE)) {
            Properties profileProps = new Properties();

            for (ServerProfile profile : profiles.values()) {
                profileProps.setProperty(profile.getName() + ".ip", profile.getIp());
                profileProps.setProperty(profile.getName() + ".port", String.valueOf(profile.getPort()));
                profileProps.setProperty(profile.getName() + ".description", profile.getDescription());
            }

            profileProps.store(fos, "Server Profiles for Health Center Client");
        } catch (IOException e) {
            System.err.println("Failed to save profiles: " + e.getMessage());
        }
    }

    /**
     * Get the active server profile
     */
    public ServerProfile getActiveProfile() {
        return profiles.getOrDefault(activeProfile, profiles.get("default"));
    }

    /**
     * Set the active profile
     */
    public void setActiveProfile(String profileName) {
        if (profiles.containsKey(profileName)) {
            this.activeProfile = profileName;
            configProps.setProperty("active.profile", profileName);
            saveDefaultConfig();
        } else {
            System.err.println("Profile not found: " + profileName);
        }
    }

    /**
     * Get a specific profile
     */
    public ServerProfile getProfile(String profileName) {
        return profiles.get(profileName);
    }

    /**
     * Get all available profiles
     */
    public Map<String, ServerProfile> getAllProfiles() {
        return new HashMap<>(profiles);
    }

    /**
     * Add or update a profile
     */
    public void addProfile(String name, String ip, int port, String description) {
        profiles.put(name, new ServerProfile(name, ip, port, description));
        saveProfiles();
    }

    /**
     * List all profiles
     */
    public void listProfiles() {
        System.out.println("\n========== Available Server Profiles ==========");
        for (ServerProfile profile : profiles.values()) {
            String marker = profile.getName().equals(activeProfile) ? " [ACTIVE]" : "";
            System.out.println(marker + " - " + profile.getName() + ": " + profile.getIp() + ":" + profile.getPort());
            System.out.println("   " + profile.getDescription());
        }
        System.out.println("===============================================\n");
    }

    /**
     * Inner class representing a server profile
     */
    public static class ServerProfile {
        private String name;
        private String ip;
        private int port;
        private String description;
        private String resolvedIp; // Cache for resolved IP

        public ServerProfile(String name) {
            this.name = name;
        }

        public ServerProfile(String name, String ip, int port, String description) {
            this.name = name;
            this.ip = ip;
            this.port = port;
            this.description = description;
        }

        // Getters and Setters
        public String getName() { return name; }

        /**
         * Get the IP address, auto-detecting if marked as "AUTO"
         */
        public String getIp() {
            if ("AUTO".equals(ip)) {
                // Cache the resolved IP to avoid repeated detection
                if (resolvedIp == null) {
                    resolvedIp = NetworkDetector.getLocalIPAddress();
                    System.out.println("Auto-detected IP for profile '" + name + "': " + resolvedIp);
                }
                return resolvedIp;
            }
            return ip;
        }

        public void setIp(String ip) {
            this.ip = ip;
            this.resolvedIp = null; // Clear cache when IP is updated
        }

        public int getPort() { return port; }
        public void setPort(int port) { this.port = port; }
        public String getDescription() { return description; }
        public void setDescription(String description) { this.description = description; }

        @Override
        public String toString() {
            return name + " (" + getIp() + ":" + port + ")";
        }
    }
}

