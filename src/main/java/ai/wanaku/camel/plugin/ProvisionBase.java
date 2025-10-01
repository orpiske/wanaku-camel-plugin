package ai.wanaku.camel.plugin;

import ai.wanaku.capabilities.sdk.runtime.provisioners.FileProvisionerLoader;
import ai.wanaku.capabilities.sdk.util.ProvisioningHelper;
import ai.wanaku.core.config.provider.api.ConfigProvisioner;
import ai.wanaku.core.config.provider.api.ProvisionedConfig;
import ai.wanaku.core.exchange.PropertySchema;
import ai.wanaku.core.exchange.ProvisionReply;
import ai.wanaku.core.exchange.ProvisionRequest;
import ai.wanaku.core.exchange.ProvisionerGrpc;
import io.grpc.stub.StreamObserver;
import java.util.Map;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

public class ProvisionBase extends ProvisionerGrpc.ProvisionerImplBase {
    private static final Logger LOG = LoggerFactory.getLogger(ProvisionBase.class);

    private final String name;

    public ProvisionBase(String name) {
        this.name = name;
    }

    @Override
    public void provision(ProvisionRequest request, StreamObserver<ProvisionReply> responseObserver) {
        LOG.info("Received a provision request");
        ConfigProvisioner provisioner = FileProvisionerLoader.newConfigProvisioner(request, name);
        final ProvisionedConfig provision = ProvisioningHelper.provision(request, provisioner);

        responseObserver.onNext(ProvisionReply.newBuilder()
                .putAllProperties(properties())
                        .setConfigurationUri(provision.configurationsUri().toString())
                        .setSecretUri(provision.secretsUri().toString())
                .build());
        responseObserver.onCompleted();
    }

    public Map<String, PropertySchema> properties() {
        return Map.of();
    }
}
