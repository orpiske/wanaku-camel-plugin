package ai.wanaku.camel.plugin;

import ai.wanaku.api.discovery.RegistrationManager;
import ai.wanaku.api.types.providers.ServiceTarget;
import ai.wanaku.api.types.providers.ServiceType;
import ai.wanaku.capabilities.sdk.common.ServicesHelper;
import ai.wanaku.capabilities.sdk.discovery.DiscoveryServiceHttpClient;
import ai.wanaku.capabilities.sdk.discovery.ZeroDepRegistrationManager;
import ai.wanaku.capabilities.sdk.discovery.config.DefaultRegistrationConfig;
import ai.wanaku.capabilities.sdk.discovery.config.DefaultServiceConfig;
import ai.wanaku.capabilities.sdk.discovery.config.TokenEndpoint;
import ai.wanaku.capabilities.sdk.discovery.deserializer.JacksonDeserializer;
import ai.wanaku.capabilities.sdk.discovery.serializer.JacksonSerializer;
import ai.wanaku.capabilities.sdk.discovery.util.DiscoveryHelper;
import io.grpc.Grpc;
import io.grpc.InsecureServerCredentials;
import io.grpc.Server;
import io.grpc.ServerBuilder;
import java.io.IOException;
import java.util.concurrent.CountDownLatch;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import org.apache.camel.CamelContext;
import org.apache.camel.spi.ContextServicePlugin;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Sample Camel Context Service Plugin.
 * This plugin is automatically loaded when Camel context starts.
 */
public class WanakuContextServicePlugin implements ContextServicePlugin {
    private static final Logger LOG = LoggerFactory.getLogger(WanakuContextServicePlugin.class);

    private final WanakuPluginConfiguration config = new  WanakuPluginConfiguration();
    private final CountDownLatch countDownLatch = new CountDownLatch(1);
    private ExecutorService executor = Executors.newCachedThreadPool();
    private CamelContext camelContext;

    @Override
    public void load(CamelContext camelContext) {
        LOG.info("WanakuContextServicePlugin loaded for context: {}", camelContext.getName());

        // Write your logic here
        // Example: Register custom components, configure context, add lifecycle listeners, etc.
        this.camelContext = camelContext;


        runInBackground();
        try {
            countDownLatch.await();
        } catch (InterruptedException e) {
            throw new RuntimeException(e);
        }

        LOG.info("WanakuContextServicePlugin loaded successfully for context: {}", camelContext.getName());
    }

    public RegistrationManager newRegistrationManager() {
        String address = DiscoveryHelper.resolveRegistrationAddress(config.getRegistrationAnnounceAddress());
        final ServiceTarget serviceTarget = ServiceTarget.newEmptyTarget(config.getName(), address, config.getGrpcPort(), ServiceType.TOOL_INVOKER);

        final DefaultServiceConfig serviceConfig = DefaultServiceConfig.Builder.newBuilder()
                .baseUrl(config.getRegistrationUrl())
                .serializer(new JacksonSerializer())
                .clientId(config.getClientId())
                .tokenEndpoint(TokenEndpoint.fromBaseUrl(config.getTokenEndpoint()))
                .secret(config.getClientSecret())
                .build();

        DiscoveryServiceHttpClient discoveryServiceHttpClient = new DiscoveryServiceHttpClient(serviceConfig);

        final DefaultRegistrationConfig registrationConfig = DefaultRegistrationConfig.Builder.newBuilder()
                .initialDelay(config.getInitialDelay())
                .period(config.getPeriod())
                .dataDir(ServicesHelper.getCanonicalServiceHome(config.getName()))
                .maxRetries(config.getRetries())
                .waitSeconds(config.getRetryWaitSeconds())
                .build();

        ZeroDepRegistrationManager
                registrationManager = new ZeroDepRegistrationManager(discoveryServiceHttpClient, serviceTarget, registrationConfig, new JacksonDeserializer());
        registrationManager.start();

        return registrationManager;
    }

    private void initWanakuService() {
        LOG.info("Creating a new registration manager");
        RegistrationManager registry = newRegistrationManager();
        try {

            LOG.info("Creating the gRPC bridge");
            final ServerBuilder<?> serverBuilder = Grpc.newServerBuilderForPort(config.getGrpcPort(), InsecureServerCredentials.create());
            final Server server = serverBuilder
                    .addService(new CamelTool(camelContext))
                    .addService(new ProvisionBase(config.getName()))
                    .build();

            LOG.info("Releasing the latch");
            countDownLatch.countDown();

            LOG.info("Starting the gRPC bridge");
            server.start();

            LOG.info("Waiting for the gRPC bridge to terminate");
            server.awaitTermination();
            LOG.info("Finishing up after gRPC bridge termination");
        } catch (InterruptedException e) {
            LOG.warn("Interrupted while waiting for gRPC bridge", e);
            throw new RuntimeException(e);
        } catch (IOException e) {
            LOG.warn("I/O error while running the gRPC bridge", e);
            throw new RuntimeException(e);
        } finally {
            LOG.info("De-registering the gRPC bridge");
            registry.deregister();
        }
    }

    private void runInBackground() {
        executor.submit(this::initWanakuService);
    }
}