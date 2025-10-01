package ai.wanaku.camel.plugin;

import java.io.File;
import java.io.FileInputStream;
import java.io.IOException;
import java.nio.file.Paths;
import java.util.Properties;

public class WanakuPluginConfiguration {

    private static final String PROPERTIES_FILE = "wanaku-camel-plugin.properties";
    private final Properties properties;

    public WanakuPluginConfiguration() {
        this.properties = new Properties();
        loadProperties();
    }

    private void loadProperties() {
        File file = Paths.get("", PROPERTIES_FILE).toAbsolutePath().toFile();
        if (!file.exists()) {
            final String configDir = System.getProperty("wanaku-plugin.config.dir");
            file = Paths.get(configDir, PROPERTIES_FILE).toAbsolutePath().toFile();
            if (!file.exists()) {
                throw new RuntimeException("Unable to find " + PROPERTIES_FILE + " in current working directory: " + file.getAbsolutePath());
            }
        }

        try (FileInputStream input = new FileInputStream(file)) {
            properties.load(input);
        } catch (IOException e) {
            throw new RuntimeException("Failed to load properties from " + file.getAbsolutePath(), e);
        }
    }

    public String getRegistrationUrl() {
        return properties.getProperty("registration.url");
    }

    public int getGrpcPort() {
        return Integer.parseInt(properties.getProperty("grpc.port", "9190"));
    }

    public String getRegistrationAnnounceAddress() {
        return properties.getProperty("registration.announce.address", "auto");
    }

    public String getName() {
        return properties.getProperty("name");
    }

    public int getRetries() {
        return Integer.parseInt(properties.getProperty("retries", "3"));
    }

    public int getRetryWaitSeconds() {
        return Integer.parseInt(properties.getProperty("retry.wait.seconds", "1"));
    }

    public long getInitialDelay() {
        return Long.parseLong(properties.getProperty("initial.delay", "0"));
    }

    public long getPeriod() {
        return Long.parseLong(properties.getProperty("period", "5"));
    }

    public String getRoutesPath() {
        return properties.getProperty("routes.path");
    }

    public String getTokenEndpoint() {
        return properties.getProperty("token.endpoint");
    }

    public String getClientId() {
        return properties.getProperty("client.id");
    }

    public String getClientSecret() {
        return properties.getProperty("client.secret");
    }



}
