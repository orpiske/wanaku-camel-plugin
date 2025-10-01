package ai.wanaku.camel.plugin;

import org.apache.camel.CamelContext;
import org.apache.camel.impl.DefaultCamelContext;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.AfterEach;

import static org.junit.jupiter.api.Assertions.assertNotNull;

/**
 * Unit test for WanakuContextServicePlugin.
 */
public class WanakuContextServicePluginTest {

    private CamelContext camelContext;
    private WanakuContextServicePlugin plugin;

    @BeforeEach
    public void setUp() {
        System.setProperty("wanaku-plugin.config.dir", "src/test/resources");
        camelContext = new DefaultCamelContext();
        plugin = new WanakuContextServicePlugin();
    }

    @AfterEach
    public void tearDown() throws Exception {
        if (camelContext != null) {
            camelContext.stop();
        }
    }

    @Test
    public void testPluginLoad() {
        assertNotNull(plugin);

        // Test that the plugin can be loaded without throwing exceptions
        plugin.load(camelContext);

        // Add more specific tests based on your plugin's functionality
    }
}